package br.ufrn.biblioteca.dados;

import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.enums.TipoTrabalho;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.modelo.Autor;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Livro;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Periodico;
import br.ufrn.biblioteca.modelo.Pessoa;
import br.ufrn.biblioteca.modelo.TrabalhoAcademico;
import br.ufrn.biblioteca.modelo.Usuario;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.vinculos.VinculoAluno;
import br.ufrn.biblioteca.vinculos.VinculoBibliotecario;
import br.ufrn.biblioteca.vinculos.VinculoComunidade;
import br.ufrn.biblioteca.vinculos.VinculoProfessor;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DadosIniciais {

    public static Biblioteca criar() throws BibliotecaException {
        Biblioteca b = new Biblioteca();
        LocalDate hoje = DataSistema.getHoje();

        // Bibliotecarios & ADM
        Pessoa ana = new Pessoa(b.gerarId(), "Ana Souza", "111.111.111-11", "Rua do Sol, 10, Natal", "1000001",
                new VinculoBibliotecario("Integral"));
        b.adicionarPessoa(ana);
        b.adicionarUsuario(new Usuario(ana, "admin", "admin123", Perfil.ADMINISTRADOR));
        Pessoa carlos = new Pessoa(b.gerarId(), "Carlos Lima", "222.222.222-22", "Av. Salgado Filho, 200, Natal",
                "1000002", new VinculoBibliotecario("Manhã"));
        b.adicionarPessoa(carlos);
        b.adicionarUsuario(new Usuario(carlos, "bib", "bib123", Perfil.BIBLIOTECARIO));

        // Leitores (Alunos)
        Leitor maria = new Leitor(b.gerarId(), "Maria Oliveira", "333.333.333-33", "Rua das Palmeiras, 30, Natal",
                null, new VinculoAluno("20230012345", "Tecnologia da Informação"));
        b.adicionarPessoa(maria);
        b.adicionarUsuario(new Usuario(maria, "maria", "123", Perfil.LEITOR));
        Leitor joao = new Leitor(b.gerarId(), "João Pereira", "444.444.444-44", "Rua dos Coqueiros, 50, Natal",
                "1234567", new VinculoProfessor("DIMAp"));
        b.adicionarPessoa(joao);
        b.adicionarUsuario(new Usuario(joao, "joao", "123", Perfil.LEITOR));
        Leitor pedro = new Leitor(b.gerarId(), "Pedro Santos", "555.555.555-55", "Rua das Flores, 100, Natal", null,
                new VinculoComunidade(hoje.plusMonths(6)));
        b.adicionarPessoa(pedro);
        b.adicionarUsuario(new Usuario(pedro, "pedro", "123", Perfil.LEITOR));

        // Leitor sem login (Comunidade)
        
        b.adicionarPessoa(new Leitor(b.gerarId(), "Lucas Ferreira", "666.666.666-66", "Rua do Mar, 5, Natal", null,
                new VinculoComunidade(hoje.plusMonths(6))));
        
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
