package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.CompraDTOs.CompraResponseDTO;
import br.upe.rachauniversitario.services.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/times")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @PostMapping("/{idTime}/jogadores/{idJogador}")
    public CompraResponseDTO comprarJogador(@PathVariable Integer idTime, @PathVariable Integer idJogador) {
        return compraService.comprarJogador(idTime, idJogador);
    }
}