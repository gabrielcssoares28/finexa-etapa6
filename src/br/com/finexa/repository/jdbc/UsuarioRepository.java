package br.com.finexa.repository;

import br.com.finexa.model.Usuario;
import java.util.Optional;

public interface UsuarioRepository {

    Usuario salvar(Usuario usuario);

    Optional<Usuario> autenticar(String email, String senha);

    Optional<Usuario> buscarPorId(int idUsuario);

    void atualizar(Usuario usuario);
}