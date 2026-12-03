package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorRequestDTO;
import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorResponseDTO;
import br.upe.rachauniversitario.services.JogadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jogadores")
public class JogadorController {

    @Autowired
    private JogadorService jogadorService;

    @GetMapping
    public List<JogadorResponseDTO> buscarJogadores() {
        return jogadorService.buscarJogadores();
    }

    @GetMapping("/{id}")
    public JogadorResponseDTO buscarJogador(@PathVariable Integer id) {
        return jogadorService.buscarJogador(id);
    }

    @PostMapping
    public JogadorResponseDTO criarJogador(@RequestBody JogadorRequestDTO jogador) {
        return jogadorService.criarJogador(jogador);
    }

    @PostMapping("/bulk")
    public List<JogadorResponseDTO> criarJogadores(@RequestBody List<JogadorRequestDTO> jogadores) {
        return jogadorService.criarJogadores(jogadores);
    }

    @DeleteMapping("/{id}")
    public void deletarJogador(@PathVariable Integer id) {
        jogadorService.deletarJogador(id);
    }
}