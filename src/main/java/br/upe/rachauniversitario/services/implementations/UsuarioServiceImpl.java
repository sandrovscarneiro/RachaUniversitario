package br.upe.rachauniversitario.services.implementations;

import br.upe.rachauniversitario.DTOs.UsuarioDTOS.UsuarioCadastroRequestDTO;
import br.upe.rachauniversitario.DTOs.UsuarioDTOS.UsuarioResponseDTO;
import br.upe.rachauniversitario.entities.Usuario;
import br.upe.rachauniversitario.repositories.UsuarioRepository;
import br.upe.rachauniversitario.services.AutorizacaoService;
import br.upe.rachauniversitario.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AutorizacaoService autorizacaoService;

    @Override
    public UsuarioResponseDTO cadastrarUsuario(UsuarioCadastroRequestDTO dto){
        if(verificarEmail(dto.email())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O e-mail informado já está cadastrado no sistema."
            );
        }
        if(dto.senha().length() < 8){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sua senha não pode ter menos de 8 caracteres."
            );
        }

        Usuario usuario = dto.toEntity();
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuarioRepository.save(usuario);
        return UsuarioResponseDTO.fromEntity(usuario);

    }

    @Override
    public UsuarioResponseDTO buscarUsuarioEmail(String email){
        Usuario usuario = usuarioRepository.findByEmail(email);
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @Override
    public UsuarioResponseDTO buscarUsuario(Integer id){
        autorizacaoService.exigirDono(id); // o próprio usuário ou administrador
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @Override
    public List<UsuarioResponseDTO> buscarUsuarios(){
        return usuarioRepository.findAll().stream().map(UsuarioResponseDTO::fromEntity).toList();
    }

    public boolean verificarEmail(String email){
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    public void deletarUsuario(Integer idUsuario){
        usuarioRepository.deleteById(idUsuario);
    }



}
