package br.ufrn.biblioteca;

import br.ufrn.biblioteca.dados.ArquivoBiblioteca;
import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.menu.MenuPrincipal;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;

public class Main {

    public static void main(String[] args) {
        Biblioteca biblioteca;
        try {
            biblioteca = ArquivoBiblioteca.carregar();
        } catch (BibliotecaException e) {
            System.out.println("Não foi possível montar os dados iniciais: " + e.getMessage());
            return;
        }
        EmprestimoServico emprestimoServico = new EmprestimoServico(biblioteca);
        ReservaServico reservaServico = new ReservaServico(biblioteca);
        AutenticacaoServico autenticacao = new AutenticacaoServico(biblioteca);
        new MenuPrincipal(biblioteca, emprestimoServico, reservaServico, autenticacao).iniciar();
    }
}
