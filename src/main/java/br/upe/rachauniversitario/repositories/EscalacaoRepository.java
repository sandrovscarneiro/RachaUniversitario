package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.Escalacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EscalacaoRepository extends JpaRepository<Escalacao, Integer> {
    Optional<Escalacao> findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(Integer idTime);
    List<Escalacao> findByRodada_IdRodada(Integer idRodada);
}
