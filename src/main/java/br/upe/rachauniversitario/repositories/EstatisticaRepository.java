package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.Estatistica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstatisticaRepository extends JpaRepository<Estatistica, Integer> {
}
