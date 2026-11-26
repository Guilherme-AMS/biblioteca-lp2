package br.ufrn.biblioteca.dados;

import br.ufrn.biblioteca.enums.TipoTrabalho;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.modelo.Administrador;
import br.ufrn.biblioteca.modelo.Aluno;
import br.ufrn.biblioteca.modelo.Autor;
import br.ufrn.biblioteca.modelo.Bibliotecario;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Livro;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.MembroComunidade;
import br.ufrn.biblioteca.modelo.Periodico;
import br.ufrn.biblioteca.modelo.Professor;
import br.ufrn.biblioteca.modelo.TrabalhoAcademico;
import br.ufrn.biblioteca.servico.DataSistema;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DadosIniciais {

    public static Biblioteca criar() throws BibliotecaException {
        Biblioteca b = new Biblioteca();
        LocalDate hoje = DataSistema.getHoje();

        b.adicionarUsuario(new Administrador(b.gerarId(), "Ana Souza", "admin", "admin123", "F001", "Integral"));
        b.adicionarUsuario(new Bibliotecario(b.gerarId(), "Carlos Lima", "bib", "bib123", "F002", "Manhã"));
        Aluno maria = new Aluno(b.gerarId(), "Maria Oliveira", "maria", "123", "20230012345",
                "Tecnologia da Informação");
        b.adicionarUsuario(maria);
        b.adicionarUsuario(new Professor(b.gerarId(), "João Pereira", "joao", "123", "1234567", "DIMAp"));
        b.adicionarUsuario(new MembroComunidade(b.gerarId(), "Pedro Santos", "pedro", "123",
                "Rua das Flores, 100, Natal", hoje.plusMonths(6)));

        Autor machado = new Autor("Machado de Assis", "Brasileira");
        Autor deitel = new Autor("Paul Deitel", "Americana");
        Autor lucas = new Autor("Lucas Mendes", "Brasileira");
        b.adicionarAutor(machado);
        b.adicionarAutor(deitel);
        b.adicionarAutor(lucas);

        Material domCasmurro = new Livro(b.gerarId(), "Dom Casmurro", 1899, "978-8535910667", "Penguin", 1);
        domCasmurro.adicionarAutor(machado);
        Material bras = new Livro(b.gerarId(), "Memórias Póstumas de Brás Cubas", 1881, "978-8535911664",
                "Penguin", 1);
        bras.adicionarAutor(machado);
        Material java = new Livro(b.gerarId(), "Java: Como Programar", 2016, "978-8543004792", "Pearson", 10);
        java.adicionarAutor(deitel);
        Material revista = new Periodico(b.gerarId(), "Revista Brasileira de Informática na Educação", 2024,
                "1414-5685", 32, 1);
        revista.adicionarAutor(new Autor("Comissão Editorial SBC", "Brasileira"));
        Material tcc = new TrabalhoAcademico(b.gerarId(), "Sistema de Gestão de Bibliotecas em Java", 2024,
                TipoTrabalho.TCC, "Profa. Beatriz Costa");
        tcc.adicionarAutor(lucas);
        b.adicionarMaterial(domCasmurro);
        b.adicionarMaterial(bras);
        b.adicionarMaterial(java);
        b.adicionarMaterial(revista);
        b.adicionarMaterial(tcc);

        Exemplar domCasmurro1 = new Exemplar("T001", domCasmurro, new BigDecimal("45.00"));
        b.adicionarExemplar(domCasmurro1);
        b.adicionarExemplar(new Exemplar("T002", domCasmurro, new BigDecimal("45.00")));
        b.adicionarExemplar(new Exemplar("T003", bras, new BigDecimal("40.00")));
        b.adicionarExemplar(new Exemplar("T004", java, new BigDecimal("320.00")));
        b.adicionarExemplar(new Exemplar("T005", java, new BigDecimal("320.00")));
        b.adicionarExemplar(new Exemplar("T006", revista, new BigDecimal("30.00")));
        b.adicionarExemplar(new Exemplar("T007", tcc, new BigDecimal("80.00")));

        // Empréstimo vencido há 6 dias, para mostrar o bloqueio e a multa na apresentação.
        domCasmurro1.emprestar(maria);
        b.adicionarEmprestimo(new Emprestimo(b.gerarId(), maria, domCasmurro1, hoje.minusDays(20),
                hoje.minusDays(6)));

        return b;
    }
}
