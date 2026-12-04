package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.RodadaJogador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RodadaJogadorRepository extends JpaRepository<RodadaJogador, Integer> {
    Optional<RodadaJogador> findByRodada_IdRodadaAndJogador_IdJogador(Integer idRodada, Integer idJogador);
    List<RodadaJogador> findByRodada_IdRodada(Integer idRodada);
}
