package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.CompraDTOs.CompraResponseDTO;
import br.upe.rachauniversitario.entities.Escalacao;
import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.RodadaJogador;
import br.upe.rachauniversitario.entities.TimeFantasy;
import br.upe.rachauniversitario.repositories.EscalacaoRepository;
import br.upe.rachauniversitario.repositories.JogadorRepository;
import br.upe.rachauniversitario.repositories.RodadaJogadorRepository;
import br.upe.rachauniversitario.repositories.RodadaRepository;
import br.upe.rachauniversitario.repositories.TimeFantasyRepository;
import br.upe.rachauniversitario.services.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
public class CompraServiceImpl implements CompraService {

    private static final BigDecimal PRECO_INICIAL_PADRAO = BigDecimal.TEN;

    @Autowired
    private TimeFantasyRepository timeFantasyRepository;

    @Autowired
    private JogadorRepository jogadorRepository;

    @Autowired
    private EscalacaoRepository escalacaoRepository;

    @Autowired
    private RodadaRepository rodadaRepository;

    @Autowired
    private RodadaJogadorRepository rodadaJogadorRepository;

    @Override
    @Transactional
    public CompraResponseDTO comprarJogador(Integer idTime, Integer idJogador) {
        TimeFantasy time = timeFantasyRepository.findById(idTime).orElseThrow();
        Jogador jogador = jogadorRepository.findById(idJogador).orElseThrow();

        Escalacao escalacao = buscarOuCriarEscalacao(time);
        BigDecimal preco = buscarPreco(idJogador);

        time.setOrcamento(time.getOrcamento().subtract(preco));
        escalacao.getJogadores().add(jogador);

        timeFantasyRepository.save(time);
        escalacaoRepository.save(escalacao);

        return new CompraResponseDTO(time.getIdTime(), jogador.getIdJogador(), preco, time.getOrcamento());
    }

    private Escalacao buscarOuCriarEscalacao(TimeFantasy time) {
        Escalacao escalacao = escalacaoRepository.findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(time.getIdTime());
        if (escalacao != null) {
            if (escalacao.getJogadores() == null) {
                escalacao.setJogadores(new ArrayList<>());
            }
            return escalacao;
        }

        Rodada rodadaAberta = rodadaRepository.findByRodadaAbertaTrue();
        Escalacao nova = new Escalacao();
        nova.setTimeFantasy(time);
        nova.setRodada(rodadaAberta);
        nova.setPontuacaoRodada(0f);
        nova.setJogadores(new ArrayList<>());
        return escalacaoRepository.save(nova);
    }

    private BigDecimal buscarPreco(Integer idJogador) {
        return rodadaJogadorRepository
                .findFirstByJogador_IdJogadorOrderByIdRodadaJogadorDesc(idJogador)
                .map(RodadaJogador::getValorRucoin)
                .orElse(PRECO_INICIAL_PADRAO);
    }
}