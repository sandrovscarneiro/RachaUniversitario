package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.RodadaDTOS.RodadaResponseDTO;
import br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs.RodadaJogadorResponseDTO;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Leitura pública. Abrir e fechar rodadas fica em AdminRodadaController.
@RestController
@RequestMapping("/api/rodadas")
@RequiredArgsConstructor
public class RodadaController {

    private final RodadaService rodadaService;
    private final RodadaJogadorService rodadaJogadorService;

    @GetMapping
    public List<RodadaResponseDTO> buscarRodadas() {
        return rodadaService.buscarRodadas();
    }

    @GetMapping("/atual")
    public RodadaResponseDTO buscarRodadaAtual() {
        return rodadaService.buscarRodadaAtual();
    }

    @GetMapping("/{idRodada}")
    public RodadaResponseDTO buscarRodada(@PathVariable Integer idRodada) {
        return rodadaService.buscarRodada(idRodada);
    }

    // Mercado da rodada atual: preço e pontos de cada jogador
    @GetMapping("/atual/jogadores")
    public List<RodadaJogadorResponseDTO> mercadoAtual() {
        RodadaResponseDTO atual = rodadaService.buscarRodadaAtual();
        return rodadaJogadorService.listarPorRodada(atual.idRodada());
    }

    @GetMapping("/{idRodada}/jogadores")
    public List<RodadaJogadorResponseDTO> mercado(@PathVariable Integer idRodada) {
        rodadaService.buscarRodada(idRodada); // 404 se a rodada não existir
        return rodadaJogadorService.listarPorRodada(idRodada);
    }
}
