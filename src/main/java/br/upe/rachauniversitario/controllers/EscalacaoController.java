package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;
import br.upe.rachauniversitario.services.EscalacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/escalacoes")
@RequiredArgsConstructor
public class EscalacaoController {

    private final EscalacaoService escalacaoService;

    // Inicia a escalação (vazia) do time na rodada atual
    @PostMapping
    public EscalacaoResponseDTO criarEscalacao(@RequestBody EscalacaoRequestDTO escalacaoDto) {
        return escalacaoService.criarEscalacao(escalacaoDto);
    }

    // Estado atual da escalação do time (jogadores já escalados e se está completa)
    @GetMapping("/time/{idTime}")
    public EscalacaoResponseDTO buscarEscalacaoAtual(@PathVariable Integer idTime) {
        return escalacaoService.buscarEscalacaoAtual(idTime);
    }

    // Adiciona um jogador
    @PostMapping("/time/{idTime}/jogadores/{idJogador}")
    public EscalacaoResponseDTO escalarJogador(@PathVariable Integer idTime,
                                               @PathVariable Integer idJogador) {
        return escalacaoService.escalarJogador(idTime, idJogador);
    }

    // Remove um jogador
    @DeleteMapping("/time/{idTime}/jogadores/{idJogador}")
    public EscalacaoResponseDTO removerJogador(@PathVariable Integer idTime,
                                               @PathVariable Integer idJogador) {
        return escalacaoService.removerJogador(idTime, idJogador);
    }
}
