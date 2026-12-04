package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.ApuracaoDTOs.FechamentoRodadaResponseDTO;
import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaRequestDTO;
import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaResponseDTO;
import br.upe.rachauniversitario.DTOs.RodadaDTOS.RodadaResponseDTO;
import br.upe.rachauniversitario.services.ApuracaoService;
import br.upe.rachauniversitario.services.EstatisticaService;
import br.upe.rachauniversitario.services.RodadaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// Endpoints de administrador. Sob /api/admin para receber autorização depois com uma regra só.
@RestController
@RequestMapping("/api/admin/rodadas")
@RequiredArgsConstructor
public class AdminRodadaController {

    private final RodadaService rodadaService;
    private final ApuracaoService apuracaoService;
    private final EstatisticaService estatisticaService;

    @PostMapping
    public RodadaResponseDTO abrirRodada() {
        return rodadaService.abrirRodada();
    }

    @PostMapping("/atual/fechar")
    public FechamentoRodadaResponseDTO fecharRodadaAtual() {
        return apuracaoService.fecharRodadaAtual();
    }

    @PutMapping("/{idRodada}/jogadores/{idJogador}/estatisticas")
    public EstatisticaResponseDTO lancarEstatistica(@PathVariable Integer idRodada,
                                                    @PathVariable Integer idJogador,
                                                    @Valid @RequestBody EstatisticaRequestDTO dto) {
        return estatisticaService.lancarEstatistica(idRodada, idJogador, dto);
    }
}
