package br.upe.rachauniversitario.repositories;

import br.upe.rachauniversitario.entities.TimeFantasy;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimeFantasyRepository extends JpaRepository<TimeFantasy, Integer> {
    public List<TimeFantasy> findByTemporada_TemporadaAbertaTrueOrderByPontuacaoTotalDesc();
    public boolean existsByUsuarioIdUsuario(Integer idUsuario);

    // Trava pessimista: operações de orçamento do mesmo time ficam em fila
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TimeFantasy t WHERE t.idTime = :idTime")
    Optional<TimeFantasy> findComLockById(@Param("idTime") Integer idTime);
}
