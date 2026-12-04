package br.upe.rachauniversitario.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "rodada_jogador",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_rodada", "id_jogador"}))
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RodadaJogador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRodadaJogador;

    @Column(nullable = false)
    private Float pontos;

    @Column(nullable = false)
    private BigDecimal valor_rucoin;

    @ManyToOne
    @JoinColumn(name="id_rodada")
    private Rodada rodada;

    @ManyToOne
    @JoinColumn(name="id_jogador")
    private Jogador jogador;

    // Lado inverso de Estatistica. Sem coluna nova: indica se o jogador jogou (tem estatística) na rodada.
    @OneToOne(mappedBy = "rodada_jogador")
    private Estatistica estatistica;
}
