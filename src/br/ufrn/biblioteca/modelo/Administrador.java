package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.BibliotecaException;

// Herda de Bibliotecario porque o administrador faz tudo que o bibliotecário faz, e mais um pouco.
public class Administrador extends Bibliotecario {

    private static final long serialVersionUID = 1L;

    public Administrador(int id, String nome, String login, String senha, String matriculaFuncional,
                         String turno) {
        super(id, nome, login, senha, matriculaFuncional, turno);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ADMINISTRADOR;
    }

    public void perdoarMulta(Multa multa, String motivo) throws BibliotecaException {
        multa.perdoar(motivo);
    }
}
