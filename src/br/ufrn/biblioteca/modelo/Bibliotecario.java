package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.Perfil;

public class Bibliotecario extends Usuario {

    private static final long serialVersionUID = 1L;

    private final String matriculaFuncional;
    private String turno;

    public Bibliotecario(int id, String nome, String login, String senha, String matriculaFuncional,
                         String turno) {
        super(id, nome, login, senha);
        this.matriculaFuncional = matriculaFuncional;
        this.turno = turno;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.BIBLIOTECARIO;
    }

    public String getMatriculaFuncional() {
        return matriculaFuncional;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }
}
