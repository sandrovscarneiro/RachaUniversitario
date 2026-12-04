package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.CompraDTOs.CompraResponseDTO;

public interface CompraService {

    CompraResponseDTO comprarJogador(Integer idTime, Integer idJogador);
}