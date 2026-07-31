package br.com.finexa.service;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.UsuarioRepository;

public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;

    public AutenticacaoService(
            UsuarioRepository usuarioRepository
    ) {
        if (usuarioRepository == null) {
            throw new IllegalArgumentException(
                    "O repositório de usuários é obrigatório."
            );
        }

        this.usuarioRepository = usuarioRepository;
    }

    public Usuario autenticar(
            String email,
            String senha
    ) {

        if (email == null || email.isBlank()) {
            throw new ValidacaoException(
                    "Informe o e-mail."
            );
        }

        if (senha == null || senha.isBlank()) {
            throw new ValidacaoException(
                    "Informe a senha."
            );
        }

        return usuarioRepository
                .autenticar(email.trim(), senha)
                .orElseThrow(
                        () -> new ValidacaoException(
                                "E-mail ou senha inválidos."
                        )
                );
    }
}