package br.upe.rachauniversitario.DTOs.RodadaDTOS;

import br.upe.rachauniversitario.entities.Rodada;
import java.time.LocalDateTime;

public record RodadaResponseDTO(Integer idRodada, LocalDateTime dataInicio, LocalDateTime dataFim, Integer numero, boolean rodadaAberta, Integer idTime) {
    public static RodadaResponseDTO fromEntity(Rodada rodada) {
        if (rodada == null) {
            return null;
        }
        return new RodadaResponseDTO(
                rodada.getIdRodada(),
                rodada.getDataInicio(),
                rodada.getDataFim(),
                rodada.getNumero(),
                rodada.getRodadaAberta(),
                rodada.getTimeFantasy() != null ? rodada.getTimeFantasy().getIdTime() : null
        );
    }
}