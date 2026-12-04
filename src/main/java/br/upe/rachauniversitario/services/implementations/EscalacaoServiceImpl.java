package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.ResultadoEscalacaoDTO;
import br.upe.rachauniversitario.entities.Escalacao;
import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.TimeFantasy;
import br.upe.rachauniversitario.enums.Formacao;
import br.upe.rachauniversitario.enums.StatusJogador;
import br.upe.rachauniversitario.repositories.EscalacaoRepository;
import br.upe.rachauniversitario.services.AutorizacaoService;
import br.upe.rachauniversitario.services.EscalacaoService;
import br.upe.rachauniversitario.services.JogadorService;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import br.upe.rachauniversitario.services.TimeFantasyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EscalacaoServiceImpl implements EscalacaoService {
    private final EscalacaoRepository escalacaoRepository;
    private final JogadorService jogadorService;
    private final TimeFantasyService timeFantasyService;
    private final RodadaService rodadaService;
    private final RodadaJogadorService rodadaJogadorService;
    private final AutorizacaoService autorizacaoService;

    @Override
    @Transactional
    public EscalacaoResponseDTO criarEscalacao(EscalacaoRequestDTO dto) {
        if (dto.idTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O id do time é obrigatório.");
        }
        if (dto.formacao() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A formação é obrigatória.");
        }

        TimeFantasy time = timeFantasyService.buscarEntidade(dto.idTime());
        autorizacaoService.exigirDono(time.getUsuario().getIdUsuario());
        Rodada rodada = rodadaService.buscarRodadaAtualEntidade();

        if (escalacaoRepository.findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(dto.idTime()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Este time já possui uma escalação na rodada atual.");
        }

        Escalacao escalacao = new Escalacao();
        escalacao.setFormacao(dto.formacao());
        escalacao.setPontuacao(0f);
        escalacao.setConfirmada(false);
        escalacao.setTimeFantasy(time);
        escalacao.setRodada(rodada);

        return EscalacaoResponseDTO.fromEntity(escalacaoRepository.save(escalacao));
    }

    @Override
    @Transactional(readOnly = true)
    public EscalacaoResponseDTO buscarEscalacaoAtual(Integer idTime) {
        return EscalacaoResponseDTO.fromEntity(buscarEscalacaoAbertaDoTime(idTime));
    }

    /**
     * Adiciona UM jogador e debita o preço dele do orçamento do time.
     * A escalação fica confirmada quando todas as vagas estiverem preenchidas.
     */
    @Override
    @Transactional
    public EscalacaoResponseDTO escalarJogador(Integer idTime, Integer idJogador) {
        // Trava o time logo no início: chamadas simultâneas (duplo clique) ficam em fila
        TimeFantasy time = timeFantasyService.buscarEntidadeComLock(idTime);
        autorizacaoService.exigirDono(time.getUsuario().getIdUsuario());

        Escalacao escalacao = buscarEscalacaoAbertaDoTime(idTime);
        Jogador jogador = jogadorService.buscarEntidade(idJogador);
        Formacao formacao = escalacao.getFormacao();

        if (escalacao.getJogadores().size() >= formacao.totalJogadores()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A escalação já está completa.");
        }
        if (jogador.getStatus() == StatusJogador.INDISPONIVEL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este jogador está indisponível.");
        }
        boolean jaEscalado = escalacao.getJogadores().stream()
                .anyMatch(j -> j.getIdJogador().equals(idJogador));
        if (jaEscalado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este jogador já está escalado.");
        }
        long escaladosNaPosicao = escalacao.getJogadores().stream()
                .filter(j -> j.getPosicao() == jogador.getPosicao())
                .count();
        if (escaladosNaPosicao >= formacao.vagas(jogador.getPosicao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não há mais vagas para a posição " + jogador.getPosicao() + " nesta formação.");
        }

        BigDecimal preco = rodadaJogadorService.valorNaRodada(escalacao.getRodada(), idJogador);
        timeFantasyService.debitarOrcamento(idTime, preco); // 409 se não couber

        escalacao.getJogadores().add(jogador);
        escalacao.setConfirmada(escalacao.getJogadores().size() == formacao.totalJogadores());
        return EscalacaoResponseDTO.fromEntity(escalacaoRepository.save(escalacao));
    }

    /**
     * Remove um jogador e devolve ao orçamento o preço que ele custou nesta rodada.
     */
    @Override
    @Transactional
    public EscalacaoResponseDTO removerJogador(Integer idTime, Integer idJogador) {
        TimeFantasy time = timeFantasyService.buscarEntidadeComLock(idTime);
        autorizacaoService.exigirDono(time.getUsuario().getIdUsuario());

        Escalacao escalacao = buscarEscalacaoAbertaDoTime(idTime);
        Jogador jogador = escalacao.getJogadores().stream()
                .filter(j -> j.getIdJogador().equals(idJogador))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Este jogador não está na escalação."));

        BigDecimal preco = rodadaJogadorService.valorNaRodada(escalacao.getRodada(), idJogador);
        escalacao.getJogadores().remove(jogador);
        escalacao.setConfirmada(false);

        timeFantasyService.creditarOrcamento(idTime, preco);
        return EscalacaoResponseDTO.fromEntity(escalacaoRepository.save(escalacao));
    }

    /**
     * Pontuação da escalação = soma dos pontos dos jogadores escalados (sem punição se incompleta).
     * Devolução = soma do que cada jogador custou na rodada.
     */
    @Override
    @Transactional
    public List<ResultadoEscalacaoDTO> apurarEscalacoes(Rodada rodada, Map<Integer, BigDecimal> pontosPorJogador) {
        List<Escalacao> escalacoes = escalacaoRepository.findByRodada_IdRodada(rodada.getIdRodada());
        List<ResultadoEscalacaoDTO> resultados = new ArrayList<>();

        for (Escalacao e : escalacoes) {
            BigDecimal pontuacao = BigDecimal.ZERO;
            BigDecimal devolucao = BigDecimal.ZERO;
            for (Jogador j : e.getJogadores()) {
                pontuacao = pontuacao.add(pontosPorJogador.getOrDefault(j.getIdJogador(), BigDecimal.ZERO));
                devolucao = devolucao.add(rodadaJogadorService.valorNaRodada(rodada, j.getIdJogador()));
            }
            pontuacao = pontuacao.setScale(2, RoundingMode.HALF_UP);
            devolucao = devolucao.setScale(2, RoundingMode.HALF_UP);

            e.setPontuacao(pontuacao.floatValue());
            resultados.add(new ResultadoEscalacaoDTO(e.getTimeFantasy().getIdTime(), pontuacao, devolucao));
        }
        escalacaoRepository.saveAll(escalacoes);
        return resultados;
    }

    private Escalacao buscarEscalacaoAbertaDoTime(Integer idTime) {
        return escalacaoRepository.findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(idTime)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Este time ainda não iniciou a escalação da rodada atual."));
    }
}
