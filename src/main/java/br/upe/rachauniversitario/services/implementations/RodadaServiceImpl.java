package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.RodadaDTOS.RodadaResponseDTO;
import br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs.RodadaJogadorResponseDTO;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.repositories.RodadaRepository;
import br.upe.rachauniversitario.services.RodadaJogadorService;
import br.upe.rachauniversitario.services.RodadaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RodadaServiceImpl implements RodadaService {

    private final RodadaRepository rodadaRepository;
    private final RodadaJogadorService rodadaJogadorService;

    @Override
    public List<RodadaResponseDTO> buscarRodadas() {
        return rodadaRepository.findAll().stream().map(RodadaResponseDTO::fromEntity).toList();
    }

    @Override
    public RodadaResponseDTO buscarRodadaAtual() {
        return RodadaResponseDTO.fromEntity(buscarRodadaAtualEntidade());
    }

    @Override
    public RodadaResponseDTO buscarRodada(Integer idRodada) {
        return RodadaResponseDTO.fromEntity(buscarRodadaEntidade(idRodada));
    }

    @Override
    public Rodada buscarRodadaAtualEntidade() {
        Rodada rodada = rodadaRepository.findByRodadaAberta(true);
        if (rodada == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma rodada aberta no momento.");
        }
        return rodada;
    }

    @Override
    public Rodada buscarRodadaEntidade(Integer idRodada) {
        return rodadaRepository.findById(idRodada).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Rodada não encontrada."));
    }

    /**
     * Abre uma nova rodada e gera o preço de todos os jogadores para ela.
     * Não fecha a anterior: o fechamento é feito por ApuracaoService.
     */
    @Override
    @Transactional
    public RodadaResponseDTO abrirRodada() {
        if (rodadaRepository.findByRodadaAberta(true) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe uma rodada aberta. Feche-a antes de abrir outra.");
        }

        int numero = rodadaRepository.findMaxNumero() + 1;
        Rodada nova = new Rodada();
        nova.setNumero(numero);
        nova.setDataInicio(LocalDateTime.now());
        nova.setRodadaAberta(true);
        Rodada salva = rodadaRepository.save(nova);

        Rodada anterior = rodadaRepository.findByNumero(numero - 1);
        rodadaJogadorService.gerarRodada(salva, anterior);

        return RodadaResponseDTO.fromEntity(salva);
    }

    /** Mercado da rodada. Numa rodada aberta, garante o preço de todos os jogadores antes de listar. */
    @Override
    @Transactional
    public List<RodadaJogadorResponseDTO> buscarMercado(Integer idRodada) {
        Rodada rodada = buscarRodadaEntidade(idRodada);
        if (Boolean.TRUE.equals(rodada.getRodadaAberta())) {
            rodadaJogadorService.garantirMercado(rodada);
        }
        return rodadaJogadorService.listarPorRodada(idRodada);
    }

    @Override
    @Transactional
    public void encerrarRodada(Rodada rodada) {
        rodada.setRodadaAberta(false);
        rodada.setDataFim(LocalDateTime.now());
        rodadaRepository.save(rodada);
    }
}
