package br.upe.rachauniversitario.DTOs.CartaDTOs;

import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorResponseDTO;
import br.upe.rachauniversitario.entities.Carta;

public record CartaResponseDTO(Integer idCarta, Integer overall, Integer ataque, Integer defesa, Integer forca, Integer habilidade, JogadorResponseDTO jogador) {
    public static CartaResponseDTO fromEntity(Carta carta) {
        if (carta == null) {
            return null;
        }
        return new CartaResponseDTO(
                carta.getIdCarta(),
                carta.getOverall(),
                carta.getAtaque(),
                carta.getDefesa(),
                carta.getForca(),
                carta.getHabilidade(),
                JogadorResponseDTO.fromEntity(carta.getJogador())
        );
    }
}