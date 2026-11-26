package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.modelo.Usuario;
import br.ufrn.biblioteca.servico.DataSistema;

public class Tela {

    private static final int LARGURA = 60;
    private static final String NOME_SISTEMA = "SISTEMA DE GESTÃO DE BIBLIOTECA";

    // Código ANSI que apaga o terminal e volta o cursor ao topo, para cada passo parecer uma tela nova.
    public static void limpar() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void abrir(String titulo) {
        limpar();
        linha('=');
        centralizar(NOME_SISTEMA);
        linha('=');
        mostrarTitulo(titulo);
    }

    public static void abrir(Usuario usuario, String titulo) {
        limpar();
        linha('=');
        centralizar(NOME_SISTEMA);
        linha('-');
        System.out.println(" Usuário: " + usuario.getNome());
        System.out.println(" Perfil:  " + usuario.getPerfil().getDescricao()
                + "   |   Data: " + DataSistema.formatar(DataSistema.getHoje()));
        linha('=');
        mostrarTitulo(titulo);
    }

    private static void mostrarTitulo(String titulo) {
        System.out.println();
        System.out.println(" >> " + titulo);
        linha('-');
    }

    private static void linha(char simbolo) {
        System.out.println(String.valueOf(simbolo).repeat(LARGURA));
    }

    private static void centralizar(String texto) {
        int espacos = (LARGURA - texto.length()) / 2;
        System.out.println(" ".repeat(espacos) + texto);
    }
}
