package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorRequestDTO;
import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorResponseDTO;
import br.upe.rachauniversitario.entities.Carta;
import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.repositories.CartaRepository;
import br.upe.rachauniversitario.repositories.JogadorRepository;
import br.upe.rachauniversitario.services.JogadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class JogadorServiceImpl implements JogadorService {

    @Autowired
    private JogadorRepository jogadorRepository;

    @Autowired
    private CartaRepository cartaRepository;

    @Override
    @Transactional
    public JogadorResponseDTO criarJogador(JogadorRequestDTO dto) {
        Jogador jogadorSalvo = jogadorRepository.save(dto.toEntity());

        Carta carta = new Carta();
        carta.setAll(50);
        carta.setJogador(jogadorSalvo);
        cartaRepository.save(carta);

        return JogadorResponseDTO.fromEntity(jogadorSalvo);
    }

    @Override
    @Transactional
    public List<JogadorResponseDTO> criarJogadores(List<JogadorRequestDTO> dtos) {
        List<Jogador> jogadoresSalvos = jogadorRepository.saveAll(
                dtos.stream().map(JogadorRequestDTO::toEntity).toList()
        );

        for (Jogador jogadorSalvo : jogadoresSalvos) {
            Carta carta = new Carta();
            carta.setAll(50);
            carta.setJogador(jogadorSalvo);
            cartaRepository.save(carta);
        }

        return jogadoresSalvos.stream().map(JogadorResponseDTO::fromEntity).toList();
    }

    @Override
    public JogadorResponseDTO buscarJogador(Integer idJogador) {
        return JogadorResponseDTO.fromEntity(jogadorRepository.findById(idJogador).orElse(null));
    }

    @Override
    public List<JogadorResponseDTO> buscarJogadores() {
        return jogadorRepository.findAll().stream().map(JogadorResponseDTO::fromEntity).toList();
    }

    @Override
    public Jogador buscarEntidade(Integer idJogador) {
        return jogadorRepository.findById(idJogador).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Jogador não encontrado."));
    }

    @Override
    public List<Jogador> listarEntidades() {
        return jogadorRepository.findAll();
    }

    @Override
    @Transactional
    public void deletarJogador(Integer idJogador) {
        jogadorRepository.deleteById(idJogador);
    }
}