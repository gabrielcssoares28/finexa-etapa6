package br.com.finexa.service;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.UsuarioRepository;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(
            UsuarioRepository usuarioRepository
    ) {
        if (usuarioRepository == null) {
            throw new IllegalArgumentException(
                    "O repositório de usuários é obrigatório."
            );
        }

        this.usuarioRepository = usuarioRepository;
    }

    public Usuario cadastrar(Usuario usuario) {
        validarUsuario(usuario, false);
        return usuarioRepository.salvar(usuario);
    }

    public void atualizar(Usuario usuario) {
        validarUsuario(usuario, true);
        usuarioRepository.atualizar(usuario);
    }

    public Usuario buscarPorId(int idUsuario) {

        if (idUsuario <= 0) {
            throw new ValidacaoException(
                    "O ID do usuário é inválido."
            );
        }

        return usuarioRepository
                .buscarPorId(idUsuario)
                .orElseThrow(
                        () -> new ValidacaoException(
                                "Usuário não encontrado."
                        )
                );
    }

    private void validarUsuario(
            Usuario usuario,
            boolean exigirId
    ) {

        if (usuario == null) {
            throw new ValidacaoException(
                    "Os dados do usuário são obrigatórios."
            );
        }

        if (exigirId
                && (usuario.getIdUsuario() == null
                || usuario.getIdUsuario() <= 0)) {

            throw new ValidacaoException(
                    "O ID do usuário é inválido."
            );
        }

        if (usuario.getNome() == null
                || usuario.getNome().isBlank()) {

            throw new ValidacaoException(
                    "Informe o nome do usuário."
            );
        }

        if (usuario.getEmail() == null
                || usuario.getEmail().isBlank()) {

            throw new ValidacaoException(
                    "Informe o e-mail do usuário."
            );
        }

        if (!usuario.getEmail().contains("@")) {
            throw new ValidacaoException(
                    "Informe um e-mail válido."
            );
        }

        if (usuario.getSenha() == null
                || usuario.getSenha().isBlank()) {

            throw new ValidacaoException(
                    "Informe a senha do usuário."
            );
        }

        if (usuario.getSenha().length() < 6) {
            throw new ValidacaoException(
                    "A senha deve possuir pelo menos 6 caracteres."
            );
        }

        if (usuario.getTipoUsuario() == null) {
            throw new ValidacaoException(
                    "Informe o tipo do usuário."
            );
        }
    }
}