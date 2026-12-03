package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyRequestDTO;
import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;
import br.upe.rachauniversitario.services.TimeFantasyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/times")
public class TimeFantasyController {

    @Autowired
    private TimeFantasyService timeFantasyService;

    @GetMapping
    public List<TimeFantasyResponseDTO> buscarTimes() {
        return timeFantasyService.buscarTimes();
    }

    @GetMapping("/ranking")
    public List<TimeFantasyResponseDTO> criarRanking() {
        return timeFantasyService.criarRanking();
    }

    @GetMapping("/{id}")
    public TimeFantasyResponseDTO buscarTime(@PathVariable Integer id) {
        return timeFantasyService.buscarTime(id);
    }

    @PostMapping
    public TimeFantasyResponseDTO criarTime(@RequestBody TimeFantasyRequestDTO dto) {
        return timeFantasyService.criarTime(dto.nome(), dto.idUsuario());
    }

    @DeleteMapping("/{id}")
    public void deletarTime(@PathVariable Integer id) {
        timeFantasyService.deletarTime(id);
    }
}