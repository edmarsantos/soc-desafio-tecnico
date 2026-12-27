package br.com.soc.sistema.filter;

import br.com.soc.sistema.infra.OpcoesComboBuscar;

public class AgendaFilter {

    private String opcoesCombo;
    private String valorBusca;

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

    public OpcoesComboBuscar obterOpcaoBusca() {

        if (opcoesCombo == null ||
                opcoesCombo.trim().isEmpty()) {

            return null;
        }

        return OpcoesComboBuscar.buscarPor(
                opcoesCombo.trim()
        );
    }

}
