package br.ufrn.biblioteca.menu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Entrada {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Scanner scanner;

    public Entrada(Scanner scanner) {
        this.scanner = scanner;
    }

    public String lerTexto(String rotulo) {
        while (true) {
            System.out.print(rotulo);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Esse campo não pode ficar em branco.");
        }
    }

    public String lerTextoOpcional(String rotulo) {
        System.out.print(rotulo);
        return scanner.nextLine().trim();
    }

    public int lerInteiro(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // Aceita vírgula porque é assim que se escreve dinheiro no Brasil.
    public BigDecimal lerDecimal(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo).replace(',', '.');
            try {
                BigDecimal valor = new BigDecimal(texto);
                if (valor.signum() >= 0) {
                    return valor;
                }
                System.out.println("O valor não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor como 45,90.");
            }
        }
    }

    public LocalDate lerData(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Digite a data no formato dd/mm/aaaa.");
            }
        }
    }

    public void pausar() {
        System.out.println();
        System.out.print("Pressione Enter para continuar...");
        scanner.nextLine();
    }

    public boolean lerSimNao(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo).toLowerCase();
            if (texto.equals("s")) {
                return true;
            }
            if (texto.equals("n")) {
                return false;
            }
            System.out.println("Responda s ou n.");
        }
    }
}
