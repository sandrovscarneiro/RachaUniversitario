package br.upe.rachauniversitario.DTOs.TokenDTOs;

public record TokenResponseDTO(String token,
                               String tipo) {
    public TokenResponseDTO(String token) {
        this(token, "Bearer");
    }
}
