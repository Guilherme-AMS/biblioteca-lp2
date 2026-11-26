package br.ufrn.biblioteca.servico;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.AcessoNegadoException;
import br.ufrn.biblioteca.excecao.LoginInvalidoException;
import br.ufrn.biblioteca.modelo.Usuario;

public class AutenticacaoServico {

    private final Biblioteca biblioteca;
    private Usuario usuarioLogado;

    public AutenticacaoServico(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
    }

    // A mensagem não diz se errou o login ou a senha, para não ajudar quem tenta adivinhar.
    public Usuario entrar(String login, String senha) throws LoginInvalidoException {
        Usuario usuario = biblioteca.buscarUsuarioPorLogin(login);
        if (usuario == null || !usuario.confereSenha(senha)) {
            throw new LoginInvalidoException("Login ou senha incorretos.");
        }
        usuarioLogado = usuario;
        return usuario;
    }

    public void sair() {
        usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void verificarPerfil(Perfil... permitidos) throws AcessoNegadoException {
        if (usuarioLogado == null) {
            throw new AcessoNegadoException("Faça login primeiro.");
        }
        for (Perfil perfil : permitidos) {
            if (usuarioLogado.getPerfil() == perfil) {
                return;
            }
        }
        throw new AcessoNegadoException(usuarioLogado.getNome() + " não tem permissão para esta operação.");
    }
}
