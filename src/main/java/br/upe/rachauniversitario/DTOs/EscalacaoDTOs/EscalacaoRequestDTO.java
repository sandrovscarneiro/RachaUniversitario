package br.upe.rachauniversitario.DTOs.EscalacaoDTOs;

import br.upe.rachauniversitario.enums.Formacao;

public record EscalacaoRequestDTO(Integer idTime, Formacao formacao) {
}
