package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.ApuracaoDTOs.FechamentoRodadaResponseDTO;
import br.upe.rachauniversitario.DTOs.ApuracaoDTOs.FechamentoRodadaResponseDTO.TimeApuradoDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.ResultadoEscalacaoDTO;
import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.services.ApuracaoService;
import br.upe.rachauniversitario.services.EscalacaoService;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import br.upe.rachauniversitario.services.TimeFantasyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static br.upe.rachauniversitario.config.RegrasDoJogo.RECOMPENSA_POR_PONTO;

/**
 * Orquestra o fechamento da rodada. Tudo numa transação: se algo falhar, nada é gravado.
 */
@Service
@RequiredArgsConstructor
public class ApuracaoServiceImpl implements ApuracaoService {

    private final RodadaService rodadaService;
    private final RodadaJogadorService rodadaJogadorService;
    private final EscalacaoService escalacaoService;
    private final TimeFantasyService timeFantasyService;

    @Override
    @Transactional
    public FechamentoRodadaResponseDTO fecharRodadaAtual() {
        Rodada rodada = rodadaService.buscarRodadaAtualEntidade(); // 404 se não houver

        // 1. pontos de cada jogador
        Map<Integer, BigDecimal> pontosPorJogador = rodadaJogadorService.apurarPontos(rodada);
        // 2. pontuação de cada escalação
        List<ResultadoEscalacaoDTO> resultados = escalacaoService.apurarEscalacoes(rodada, pontosPorJogador);

        // 3 e 4. pontuação do time e dinheiro
        List<TimeApuradoDTO> times = new ArrayList<>();
        for (ResultadoEscalacaoDTO r : resultados) {
            BigDecimal ganho = r.pontuacao().max(BigDecimal.ZERO)
                    .multiply(RECOMPENSA_POR_PONTO)
                    .setScale(2, RoundingMode.HALF_UP);

            timeFantasyService.somarPontuacao(r.idTime(), r.pontuacao().floatValue());
            TimeFantasyResponseDTO atualizado =
                    timeFantasyService.creditarOrcamento(r.idTime(), r.devolucao().add(ganho));

            times.add(new TimeApuradoDTO(r.idTime(), r.pontuacao(), r.devolucao(), ganho, atualizado.orcamento()));
        }

        // 5. só agora a rodada fica fechada
        rodadaService.encerrarRodada(rodada);

        return new FechamentoRodadaResponseDTO(rodada.getIdRodada(), times.size(), times);
    }
}
