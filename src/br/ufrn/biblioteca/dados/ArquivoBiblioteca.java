package br.ufrn.biblioteca.dados;

import br.ufrn.biblioteca.excecao.BibliotecaException;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ArquivoBiblioteca {

    private static final String PASTA = "dados";
    private static final String CAMINHO = PASTA + File.separator + "biblioteca.dat";

    public static void salvar(Biblioteca biblioteca) {
        new File(PASTA).mkdirs();
        ObjectOutputStream saida = null;
        try {
            saida = new ObjectOutputStream(new FileOutputStream(CAMINHO));
            saida.writeObject(biblioteca);
        } catch (IOException e) {
            System.out.println("Não foi possível salvar os dados: " + e.getMessage());
        } finally {
            fechar(saida);
        }
    }

    public static Biblioteca carregar() throws BibliotecaException {
        File arquivo = new File(CAMINHO);
        if (!arquivo.exists()) {
            return criarNova();
        }
        ObjectInputStream entrada = null;
        try {
            entrada = new ObjectInputStream(new FileInputStream(arquivo));
            return (Biblioteca) entrada.readObject();
        } catch (IOException e) {
            System.out.println("Não foi possível ler " + CAMINHO + ". Começando com os dados iniciais.");
        } catch (ClassNotFoundException e) {
            System.out.println("O arquivo " + CAMINHO + " é de outra versão do sistema. Começando com os dados iniciais.");
        } finally {
            fechar(entrada);
        }
        return criarNova();
    }

    private static Biblioteca criarNova() throws BibliotecaException {
        Biblioteca biblioteca = DadosIniciais.criar();
        salvar(biblioteca);
        return biblioteca;
    }

    private static void fechar(Closeable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (IOException e) {
            System.out.println("Não foi possível fechar o arquivo: " + e.getMessage());
        }
    }
}
