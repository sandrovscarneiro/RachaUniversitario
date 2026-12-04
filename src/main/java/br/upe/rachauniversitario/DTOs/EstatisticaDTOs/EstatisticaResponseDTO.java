package br.upe.rachauniversitario.DTOs.EstatisticaDTOs;

import br.upe.rachauniversitario.entities.Estatistica;

public record EstatisticaResponseDTO(Integer idEstatistica,
                                     Integer gols,
                                     Integer assistencias,
                                     Integer defesas,
                                     Integer cartoesAmarelos,
                                     Integer cartoesVermelhos) {
    public static EstatisticaResponseDTO fromEntity(Estatistica e) {
        if (e == null) {
            return null;
        }
        return new EstatisticaResponseDTO(e.getIdEstatistica(), e.getGols(), e.getAssistencias(),
                e.getDefesas(), e.getCartoesAmarelos(), e.getCartoesVermelhos());
    }
}
