package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.CartaDTOs.CartaResponseDTO;
import br.upe.rachauniversitario.entities.Carta;
import br.upe.rachauniversitario.repositories.CartaRepository;
import br.upe.rachauniversitario.services.CartaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CartaServiceImpl implements CartaService {

    @Autowired
    private CartaRepository cartaRepository;

    @Override
    public Carta criarCarta(Carta carta) {
        return cartaRepository.save(carta);
    }

    @Override
    public CartaResponseDTO buscarCarta(Integer id) {
        return CartaResponseDTO.fromEntity(cartaRepository.findById(id).orElse(null));
    }

    @Override
    public List<CartaResponseDTO> buscarCartas() {
        return cartaRepository.findAll().stream().map(CartaResponseDTO::fromEntity).toList();
    }

    @Override
    public Carta buscarEntidadePorJogador(Integer idJogador) {
        return cartaRepository.findByJogador_IdJogador(idJogador).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Carta do jogador não encontrada."));
    }

    @Override
    public List<CartaResponseDTO> criarRankingCartas() {
        return cartaRepository.findAllByOrderByOverallDesc().stream().map(CartaResponseDTO::fromEntity).toList();
    }
}