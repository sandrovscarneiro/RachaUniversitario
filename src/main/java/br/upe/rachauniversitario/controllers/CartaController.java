package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.CartaDTOs.CartaResponseDTO;
import br.upe.rachauniversitario.services.CartaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cartas")
public class CartaController {

    @Autowired
    private CartaService cartaService;

    @GetMapping
    public List<CartaResponseDTO> buscarCartas() {
        return cartaService.buscarCartas();
    }

    @GetMapping("/ranking")
    public List<CartaResponseDTO> criarRankingCartas() {
        return cartaService.criarRankingCartas();
    }

    @GetMapping("/{id}")
    public CartaResponseDTO buscarCarta(@PathVariable Integer id) {
        return cartaService.buscarCarta(id);
    }
}