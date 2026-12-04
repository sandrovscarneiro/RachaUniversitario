package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs.RodadaJogadorResponseDTO;
import br.upe.rachauniversitario.calculos.CalculadoraDePontos;
import br.upe.rachauniversitario.calculos.CalculadoraDeValor;
import br.upe.rachauniversitario.entities.Estatistica;
import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.RodadaJogador;
import br.upe.rachauniversitario.repositories.RodadaJogadorRepository;
import br.upe.rachauniversitario.services.CartaService;
import br.upe.rachauniversitario.services.JogadorService;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RodadaJogadorServiceImpl implements RodadaJogadorService {

    private final RodadaJogadorRepository rodadaJogadorRepository;
    private final JogadorService jogadorService;
    private final CartaService cartaService;

    @Override
    public List<RodadaJogadorResponseDTO> listarPorRodada(Integer idRodada) {
        return rodadaJogadorRepository.findByRodada_IdRodada(idRodada).stream()
                .map(RodadaJogadorResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Gera o preço de todos os jogadores para uma rodada recém-aberta.
     * - Jogou na anterior (tem estatística): valorização pelos pontos.
     * - Existia na anterior sem estatística (não jogou): mantém o preço anterior.
     * - Sem histórico (primeira rodada ou jogador novo): preço pelo overall da carta.
     */
    @Override
    @Transactional
    public void gerarRodada(Rodada rodada, Rodada anterior) {
        List<RodadaJogador> novos = new ArrayList<>();
        for (Jogador jogador : jogadorService.listarEntidades()) {
            BigDecimal valor = null;

            if (anterior != null) {
                Optional<RodadaJogador> historico = rodadaJogadorRepository
                        .findByRodada_IdRodadaAndJogador_IdJogador(anterior.getIdRodada(), jogador.getIdJogador());
                if (historico.isPresent()) {
                    RodadaJogador ant = historico.get();
                    if (ant.getEstatistica() != null) {
                        valor = CalculadoraDeValor.proximoPreco(
                                ant.getValor_rucoin(), new BigDecimal(ant.getPontos().toString()));
                    } else {
                        valor = ant.getValor_rucoin();
                    }
                }
            }

            if (valor == null) {
                valor = precoPorCarta(jogador);
            }
            novos.add(criar(rodada, jogador, valor));
        }
        rodadaJogadorRepository.saveAll(novos);
    }

    /**
     * Retorna o registro da rodada para o jogador. Se não existir (jogador cadastrado
     * depois da abertura), cria com o preço inicial pelo overall.
     */
    @Override
    @Transactional
    public RodadaJogador obterOuCriarEntidade(Rodada rodada, Integer idJogador) {
        return rodadaJogadorRepository.findByRodada_IdRodadaAndJogador_IdJogador(rodada.getIdRodada(), idJogador)
                .orElseGet(() -> {
                    Jogador jogador = jogadorService.buscarEntidade(idJogador);
                    return rodadaJogadorRepository.save(criar(rodada, jogador, precoPorCarta(jogador)));
                });
    }

    @Override
    @Transactional
    public BigDecimal valorNaRodada(Rodada rodada, Integer idJogador) {
        return obterOuCriarEntidade(rodada, idJogador).getValor_rucoin();
    }

    /**
     * Calcula os pontos de todos os jogadores da rodada. Sem estatística = 0.
     * Retorna idJogador -> pontos.
     */
    @Override
    @Transactional
    public Map<Integer, BigDecimal> apurarPontos(Rodada rodada) {
        List<RodadaJogador> registros = rodadaJogadorRepository.findByRodada_IdRodada(rodada.getIdRodada());
        Map<Integer, BigDecimal> pontosPorJogador = new HashMap<>();

        for (RodadaJogador rj : registros) {
            Estatistica e = rj.getEstatistica();
            BigDecimal pontos = (e == null)
                    ? CalculadoraDePontos.semEstatistica()
                    : CalculadoraDePontos.calcular(rj.getJogador().getPosicao(),
                        e.getGols(), e.getAssistencias(), e.getDefesas(),
                        e.getCartoesAmarelos(), e.getCartoesVermelhos());
            rj.setPontos(pontos.floatValue());
            pontosPorJogador.put(rj.getJogador().getIdJogador(), pontos);
        }
        rodadaJogadorRepository.saveAll(registros);
        return pontosPorJogador;
    }

    /**
     * Cria o preço, para a rodada, dos jogadores cadastrados depois da abertura.
     * Sem isso, eles não aparecem no mercado até alguém tentar escalá-los.
     */
    @Override
    @Transactional
    public void garantirMercado(Rodada rodada) {
        Set<Integer> comRegistro = rodadaJogadorRepository.findByRodada_IdRodada(rodada.getIdRodada()).stream()
                .map(rj -> rj.getJogador().getIdJogador())
                .collect(Collectors.toSet());

        List<RodadaJogador> novos = new ArrayList<>();
        for (Jogador jogador : jogadorService.listarEntidades()) {
            if (!comRegistro.contains(jogador.getIdJogador())) {
                novos.add(criar(rodada, jogador, precoPorCarta(jogador)));
            }
        }
        rodadaJogadorRepository.saveAll(novos);
    }

    private BigDecimal precoPorCarta(Jogador jogador) {
        int overall = cartaService.buscarEntidadePorJogador(jogador.getIdJogador()).getOverall();
        return CalculadoraDeValor.precoInicial(overall);
    }

    private RodadaJogador criar(Rodada rodada, Jogador jogador, BigDecimal valor) {
        RodadaJogador rj = new RodadaJogador();
        rj.setRodada(rodada);
        rj.setJogador(jogador);
        rj.setPontos(0f);
        rj.setValor_rucoin(valor);
        return rj;
    }
}
