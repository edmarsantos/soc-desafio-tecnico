package br.com.soc.sistema.filter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscarCompromisso;

public class CompromissoFilter {

    private String opcoesCombo;
    private String valorBusca;

    private String dataInicial;
    private String dataFinal;

    public String getOpcoesCombo() {
        return opcoesCombo;
    }

    public void setOpcoesCombo(String opcoesCombo) {
        this.opcoesCombo = opcoesCombo;
    }

    public String getValorBusca() {
        return valorBusca;
    }

    public void setValorBusca(String valorBusca) {
        this.valorBusca = valorBusca;
    }

    public String getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(String dataInicial) {
        this.dataInicial = dataInicial;
    }

    public String getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(String dataFinal) {
        this.dataFinal = dataFinal;
    }

    public OpcoesComboBuscarCompromisso obterOpcaoBusca() {

        return OpcoesComboBuscarCompromisso.buscarPor(
                opcoesCombo
        );
    }

    public LocalDate obterDataInicial() {

        return converterData(
                dataInicial,
                "inicial"
        );
    }

    public LocalDate obterDataFinal() {

        return converterData(
                dataFinal,
                "final"
        );
    }

    private LocalDate converterData(
            String valor,
            String campo) {

        if (valor == null ||
                valor.trim().isEmpty()) {

            return null;
        }

        try {

            return LocalDate.parse(
                    valor.trim(),
                    DateTimeFormatter.ISO_LOCAL_DATE
            );

        } catch (DateTimeParseException e) {

            throw new BusinessException(
                    "Informe uma data " + campo + " válida."
            );
        }
    }
}