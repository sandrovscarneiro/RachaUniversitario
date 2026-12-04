package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;
import br.upe.rachauniversitario.entities.Escalacao;
import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.TimeFantasy;
import br.upe.rachauniversitario.enums.Formacao;
import br.upe.rachauniversitario.enums.StatusJogador;
import br.upe.rachauniversitario.repositories.EscalacaoRepository;
import br.upe.rachauniversitario.services.EscalacaoService;
import br.upe.rachauniversitario.services.JogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import br.upe.rachauniversitario.services.TimeFantasyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class EscalacaoServiceImpl implements EscalacaoService {
    private final EscalacaoRepository escalacaoRepository;
    private final JogadorService jogadorService;
    private final TimeFantasyService timeFantasyService;
    private final RodadaService rodadaService;

    /**
     * Cria a escalação (vazia) do time para a rodada aberta.
     * Os jogadores são adicionados depois, um a um, em escalarJogador.
     */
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
     * Adiciona UM jogador à escalação. A escalação só fica confirmada
     * quando todas as vagas da formação estiverem preenchidas.
     */
    @Override
    @Transactional
    public EscalacaoResponseDTO escalarJogador(Integer idTime, Integer idJogador) {
        Escalacao escalacao = buscarEscalacaoAbertaDoTime(idTime);
        Jogador jogador = jogadorService.buscarEntidade(idJogador);
        Formacao formacao = escalacao.getFormacao();

        if (escalacao.getJogadores().size() >= formacao.totalJogadores()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A escalação já está completa.");
        }

        if (jogador.getStatus() == StatusJogador.INDISPONIVEL) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Este jogador está indisponível.");
        }

        boolean jaEscalado = escalacao.getJogadores().stream()
                .anyMatch(j -> j.getIdJogador().equals(idJogador));
        if (jaEscalado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Este jogador já está escalado.");
        }

        long escaladosNaPosicao = escalacao.getJogadores().stream()
                .filter(j -> j.getPosicao() == jogador.getPosicao())
                .count();
        if (escaladosNaPosicao >= formacao.vagas(jogador.getPosicao())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não há mais vagas para a posição " + jogador.getPosicao() + " nesta formação.");
        }

        escalacao.getJogadores().add(jogador);
        escalacao.setConfirmada(escalacao.getJogadores().size() == formacao.totalJogadores());

        return EscalacaoResponseDTO.fromEntity(escalacaoRepository.save(escalacao));
    }

    /**
     * Remove um jogador da escalação (a rodada ainda está aberta, então pode editar).
     * Ao remover, a escalação deixa de estar completa/confirmada.
     */
    @Override
    @Transactional
    public EscalacaoResponseDTO removerJogador(Integer idTime, Integer idJogador) {
        Escalacao escalacao = buscarEscalacaoAbertaDoTime(idTime);

        boolean removido = escalacao.getJogadores()
                .removeIf(j -> j.getIdJogador().equals(idJogador));
        if (!removido) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Este jogador não está na escalação.");
        }

        escalacao.setConfirmada(false);
        return EscalacaoResponseDTO.fromEntity(escalacaoRepository.save(escalacao));
    }

    private Escalacao buscarEscalacaoAbertaDoTime(Integer idTime) {
        return escalacaoRepository.findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(idTime)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Este time ainda não iniciou a escalação da rodada atual."));
    }
}
