package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;
import br.upe.rachauniversitario.entities.TimeFantasy;
import br.upe.rachauniversitario.repositories.TemporadaRepository;
import br.upe.rachauniversitario.repositories.TimeFantasyRepository;
import br.upe.rachauniversitario.repositories.UsuarioRepository;
import br.upe.rachauniversitario.services.AutorizacaoService;
import br.upe.rachauniversitario.services.TimeFantasyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class TimeFantasyServiceImpl implements TimeFantasyService {

    @Autowired
    private TimeFantasyRepository timeFantasyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TemporadaRepository temporadaRepository;

    @Autowired
    private AutorizacaoService autorizacaoService;

    @Override
    @Transactional
    public TimeFantasyResponseDTO criarTime(String nome, Integer idUsuario) {
        autorizacaoService.exigirDono(idUsuario); // só cria time para o próprio usuário
        if (!timeFantasyRepository.existsByUsuarioIdUsuario(idUsuario)) {
            TimeFantasy time = new TimeFantasy();
            time.setNome(nome);
            time.setOrcamento(new BigDecimal("75.00"));
            time.setPontuacaoTotal((float) 0);
            time.setUsuario(usuarioRepository.findById(idUsuario).orElseThrow());
            time.setTemporada(temporadaRepository.findByTemporadaAberta(true));

            return TimeFantasyResponseDTO.fromEntity(timeFantasyRepository.save(time));
        }
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Usuário já possui um time cadastrado."
        );
    }

    @Override
    public List<TimeFantasyResponseDTO> criarRanking() {
        return timeFantasyRepository.findByTemporada_TemporadaAbertaTrueOrderByPontuacaoTotalDesc()
                .stream().map(TimeFantasyResponseDTO::fromEntity).toList();
    }

    @Override
    public TimeFantasyResponseDTO buscarTime(Integer idTime) {
        return TimeFantasyResponseDTO.fromEntity(timeFantasyRepository.findById(idTime).orElse(null));
    }

    @Override
    public List<TimeFantasyResponseDTO> buscarTimes() {
        return timeFantasyRepository.findAll().stream().map(TimeFantasyResponseDTO::fromEntity).toList();
    }

    @Override
    public TimeFantasy buscarEntidade(Integer idTime) {
        return timeFantasyRepository.findById(idTime).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Time não encontrado."));
    }

    @Override
    public TimeFantasy buscarEntidadeComLock(Integer idTime) {
        return timeFantasyRepository.findComLockById(idTime).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Time não encontrado."));
    }

    @Override
    @Transactional
    public TimeFantasyResponseDTO debitarOrcamento(Integer idTime, BigDecimal valor) {
        TimeFantasy time = buscarEntidadeComLock(idTime);
        if (time.getOrcamento().compareTo(valor) < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Orçamento insuficiente para este jogador.");
        }
        time.setOrcamento(time.getOrcamento().subtract(valor).setScale(2, RoundingMode.HALF_UP));
        return TimeFantasyResponseDTO.fromEntity(timeFantasyRepository.save(time));
    }

    @Override
    @Transactional
    public TimeFantasyResponseDTO creditarOrcamento(Integer idTime, BigDecimal valor) {
        TimeFantasy time = buscarEntidadeComLock(idTime);
        time.setOrcamento(time.getOrcamento().add(valor).setScale(2, RoundingMode.HALF_UP));
        return TimeFantasyResponseDTO.fromEntity(timeFantasyRepository.save(time));
    }

    @Override
    @Transactional
    public TimeFantasyResponseDTO somarPontuacao(Integer idTime, Float pontos) {
        TimeFantasy time = buscarEntidadeComLock(idTime);
        time.setPontuacaoTotal(time.getPontuacaoTotal() + pontos);
        return TimeFantasyResponseDTO.fromEntity(timeFantasyRepository.save(time));
    }

    @Override
    @Transactional
    public void deletarTime(Integer idTime) {
        timeFantasyRepository.deleteById(idTime);
    }
}