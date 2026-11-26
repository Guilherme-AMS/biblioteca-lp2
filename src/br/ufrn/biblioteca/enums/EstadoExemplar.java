package br.ufrn.biblioteca.enums;

public enum EstadoExemplar {
    DISPONIVEL("Disponível"),
    EMPRESTADO("Emprestado"),
    RESERVADO("Reservado"),
    EM_MANUTENCAO("Em manutenção"),
    EXTRAVIADO("Extraviado"),
    BAIXADO("Baixado");

    private final String descricao;

    EstadoExemplar(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    // BAIXADO não aparece como origem porque um exemplar baixado saiu do acervo de vez.
    public boolean podeMudarPara(EstadoExemplar novo) {
        return switch (this) {
            case DISPONIVEL -> novo == EMPRESTADO || novo == EM_MANUTENCAO || novo == BAIXADO;
            case EMPRESTADO -> novo == DISPONIVEL || novo == RESERVADO || novo == EXTRAVIADO;
            case RESERVADO -> novo == EMPRESTADO || novo == DISPONIVEL;
            case EM_MANUTENCAO -> novo == DISPONIVEL || novo == BAIXADO;
            case EXTRAVIADO -> novo == BAIXADO;
            case BAIXADO -> false;
        };
    }
}
