package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.TemporadaDTOs.TemporadaRequestDTO;
import br.upe.rachauniversitario.DTOs.TemporadaDTOs.TemporadaResponseDTO;
import br.upe.rachauniversitario.services.TemporadaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/temporadas")
public class TemporadaController {

    @Autowired
    private TemporadaService temporadaService;

    @PostMapping
    public ResponseEntity<TemporadaResponseDTO> criarTemporada(@RequestBody TemporadaRequestDTO dto) {
        return ResponseEntity.ok(temporadaService.criarTemporada(dto.nome()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TemporadaResponseDTO> buscarTemporada(@PathVariable Integer id) {
        return ResponseEntity.ok(temporadaService.buscarTemporada(id));
    }

    @GetMapping
    public ResponseEntity<List<TemporadaResponseDTO>> buscarTemporadas() {
        return ResponseEntity.ok(temporadaService.buscarTemporadas());
    }
}