package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.Escalacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EscalacaoRepository extends JpaRepository<Escalacao, Integer> {

    public Escalacao findByRodada_RodadaAbertaTrue();

    public Escalacao findByTimeFantasy_IdTimeAndRodada_RodadaAbertaTrue(Integer idTime);
}