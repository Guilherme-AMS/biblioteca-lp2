package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.excecao.LoginInvalidoException;
import br.ufrn.biblioteca.modelo.Usuario;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;

import java.util.Scanner;

public class MenuPrincipal {

    private final Biblioteca biblioteca;
    private final EmprestimoServico emprestimoServico;
    private final ReservaServico reservaServico;
    private final AutenticacaoServico autenticacao;
    private final Entrada entrada;

    public MenuPrincipal(Biblioteca biblioteca, EmprestimoServico emprestimoServico, ReservaServico reservaServico,
                         AutenticacaoServico autenticacao) {
        this.biblioteca = biblioteca;
        this.emprestimoServico = emprestimoServico;
        this.reservaServico = reservaServico;
        this.autenticacao = autenticacao;
        this.entrada = new Entrada(new Scanner(System.in));
    }

    public void iniciar() {
        while (true) {
            Tela.abrir("Bem-vindo");
            System.out.println(" 1 - Entrar");
            System.out.println(" 0 - Encerrar");
            System.out.println();
            int opcao = entrada.lerInteiro("Escolha: ");
            switch (opcao) {
                case 1 -> entrar();
                case 0 -> {
                    Tela.limpar();
                    System.out.println("Sistema encerrado.");
                    return;
                }
                default -> {
                    System.out.println("Opção inválida.");
                    entrada.pausar();
                }
            }
        }
    }

    private void entrar() {
        Tela.abrir("Login");
        String login = entrada.lerTexto("Login: ");
        String senha = entrada.lerTexto("Senha: ");
        try {
            abrirMenuDoPerfil(autenticacao.entrar(login, senha));
        } catch (LoginInvalidoException e) {
            System.out.println(e.getMessage());
            entrada.pausar();
        }
    }

    private void abrirMenuDoPerfil(Usuario usuario) {
        Menu menu = switch (usuario.getPerfil()) {
            case ADMINISTRADOR -> new MenuAdministrador(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
            case BIBLIOTECARIO -> new MenuBibliotecario(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
            case LEITOR -> new MenuLeitor(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
        };
        menu.exibir();
    }
}
