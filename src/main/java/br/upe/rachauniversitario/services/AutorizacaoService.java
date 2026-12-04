package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.entities.Usuario;
import br.upe.rachauniversitario.enums.Perfil;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Regra de dono dos recursos: um usuário só altera o que é dele.
 * Administrador pode alterar qualquer recurso.
 */
@Service
public class AutorizacaoService {

    /** Usuário autenticado pelo SecurityFilter. */
    public Usuario usuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Usuario usuario)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.");
        }
        return usuario;
    }

    /** Lança 403 se o usuário logado não for o dono e não for administrador. */
    public void exigirDono(Integer idUsuarioDono) {
        Usuario usuario = usuarioLogado();
        if (usuario.getPerfil() == Perfil.ADMINISTRADOR) {
            return;
        }
        if (idUsuarioDono == null || !usuario.getIdUsuario().equals(idUsuarioDono)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você não tem permissão para alterar um recurso de outro usuário.");
        }
    }
}
