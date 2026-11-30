package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;

import java.io.Serializable;

// Acesso ao sistema de uma Pessoa (login, senha e perfil). Não é um tipo de pessoa: a pessoa pode existir sem ele.
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Pessoa pessoa;
    private final String login;
    private String senha;
    private Perfil perfil;

    public Usuario(Pessoa pessoa, String login, String senha, Perfil perfil) throws DadoInvalidoException {
        if (perfil == Perfil.LEITOR && !(pessoa instanceof Leitor)) {
            throw new DadoInvalidoException(pessoa.getNome() + " não é leitor, então não pode ter perfil de leitor.");
        }
        this.pessoa = pessoa;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }

    public boolean confereSenha(String senhaDigitada) {
        return senha.equals(senhaDigitada);
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    // Devolve null quando a pessoa deste acesso não é leitor (por exemplo, um bibliotecário).
    public Leitor getLeitor() {
        if (pessoa instanceof Leitor) {
            return (Leitor) pessoa;
        }
        return null;
    }

    public String getNome() {
        return pessoa.getNome();
    }

    public String getLogin() {
        return login;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }

    @Override
    public String toString() {
        return login + " (" + perfil.getDescricao() + ") - " + pessoa;
    }
}
