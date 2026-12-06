package br.edu.ifrs.petbemestar.dominio;

public enum SituacaoAgendamento {

    MARCADO("Marcado"),
    REALIZADO("Realizado"),
    DESMARCADO("Desmarcado"),
    NAO_COMPARECEU("Faltou");

    private final String descricao;

    SituacaoAgendamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

}
