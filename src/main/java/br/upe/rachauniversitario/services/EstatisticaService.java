package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaRequestDTO;
import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaResponseDTO;

public interface EstatisticaService {
    public EstatisticaResponseDTO lancarEstatistica(Integer idRodada, Integer idJogador, EstatisticaRequestDTO dto);
}
