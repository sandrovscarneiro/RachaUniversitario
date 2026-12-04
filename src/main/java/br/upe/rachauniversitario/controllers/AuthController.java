package br.upe.rachauniversitario.controllers;

import br.upe.rachauniversitario.DTOs.TokenDTOs.TokenResponseDTO;
import br.upe.rachauniversitario.DTOs.UsuarioDTOS.UsuarioCadastroRequestDTO;
import br.upe.rachauniversitario.DTOs.UsuarioDTOS.UsuarioLoginRequestDTO;
import br.upe.rachauniversitario.DTOs.UsuarioDTOS.UsuarioResponseDTO;
import br.upe.rachauniversitario.entities.Usuario;
import br.upe.rachauniversitario.services.AutenticacaoService;
import br.upe.rachauniversitario.services.TokenService;
import br.upe.rachauniversitario.services.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AutenticacaoService autenticacaoService;
    private final UsuarioService usuarioService;


    private final AuthenticationManager
            authenticationManager;
    private final TokenService tokenService;



    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @RequestBody @Valid UsuarioLoginRequestDTO dto) {
        var emailSenha =
                new UsernamePasswordAuthenticationToken(
                        dto.email(), dto.senha());
        Authentication auth =
                authenticationManager.authenticate(emailSenha);

        String token = tokenService.gerarToken(
                (Usuario) auth.getPrincipal());
        return ResponseEntity.ok(
                new TokenResponseDTO(token));
    }


    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrarUsuario(@RequestBody UsuarioCadastroRequestDTO dto){
        return ResponseEntity.ok(usuarioService.cadastrarUsuario(dto));
    }
}
