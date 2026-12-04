package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaRequestDTO;
import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaResponseDTO;
import br.upe.rachauniversitario.entities.Estatistica;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.RodadaJogador;
import br.upe.rachauniversitario.repositories.EstatisticaRepository;
import br.upe.rachauniversitario.services.EstatisticaService;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class EstatisticaServiceImpl implements EstatisticaService {

    private final EstatisticaRepository estatisticaRepository;
    private final RodadaService rodadaService;
    private final RodadaJogadorService rodadaJogadorService;

    /** Cria ou substitui (idempotente) a estatística do jogador na rodada. */
    @Override
    @Transactional
    public EstatisticaResponseDTO lancarEstatistica(Integer idRodada, Integer idJogador, EstatisticaRequestDTO dto) {
        Rodada rodada = rodadaService.buscarRodadaEntidade(idRodada);
        if (!Boolean.TRUE.equals(rodada.getRodadaAberta())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A rodada já foi fechada; as estatísticas não podem mais ser alteradas.");
        }

        RodadaJogador rj = rodadaJogadorService.obterOuCriarEntidade(rodada, idJogador);

        Estatistica est = rj.getEstatistica() != null ? rj.getEstatistica() : new Estatistica();
        est.setGols(dto.gols());
        est.setAssistencias(dto.assistencias());
        est.setDefesas(dto.defesas());
        est.setCartoesAmarelos(dto.cartoesAmarelos());
        est.setCartoesVermelhos(dto.cartoesVermelhos());
        est.setRodada_jogador(rj);

        Estatistica salva = estatisticaRepository.save(est);
        rj.setEstatistica(salva);
        return EstatisticaResponseDTO.fromEntity(salva);
    }
}
