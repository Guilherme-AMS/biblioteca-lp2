package br.ufrn.biblioteca.servico;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Todo o sistema pergunta a data aqui, para que dê para simular atrasos sem mexer no relógio do computador.
public class DataSistema {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static LocalDate hoje = LocalDate.now();

    public static LocalDate getHoje() {
        return hoje;
    }

    public static void avancarDias(int dias) {
        hoje = hoje.plusDays(dias);
    }

    public static String formatar(LocalDate data) {
        return data.format(FORMATO);
    }
}
