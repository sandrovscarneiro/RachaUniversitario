package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.CartaDTOs.CartaResponseDTO;
import br.upe.rachauniversitario.entities.Carta;

import java.util.List;

public interface CartaService {

    public Carta criarCarta(Carta carta);
    public CartaResponseDTO buscarCarta(Integer id);
    public List<CartaResponseDTO> buscarCartas();
    public List<CartaResponseDTO> criarRankingCartas();
    // Uso interno entre services (nunca expor em controller)
    public Carta buscarEntidadePorJogador(Integer idJogador);
}