package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;
import br.upe.rachauniversitario.services.EscalacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/escalacoes")
public class EscalacaoController {

    @Autowired
    private EscalacaoService escalacaoService;

    @PostMapping
    public EscalacaoResponseDTO criarEscalacao(@RequestBody EscalacaoRequestDTO escalacaoDto) {
        return escalacaoService.criarEscalacao(escalacaoDto);
    }

    @GetMapping
    public EscalacaoResponseDTO buscarEscalacaoAtual() {
        return escalacaoService.buscarEscalacaoAtual();
    }
}