package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.RodadaJogador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RodadaJogadorRepository extends JpaRepository<RodadaJogador, Integer> {

    Optional<RodadaJogador> findFirstByJogador_IdJogadorOrderByIdRodadaJogadorDesc(Integer idJogador);
}