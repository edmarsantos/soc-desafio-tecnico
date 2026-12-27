package br.com.soc.sistema.infra;

import br.com.soc.sistema.exception.BusinessException;

public enum OpcoesComboBuscarCompromisso {

    ID("1", "Código do compromisso"),
    FUNCIONARIO("2", "Código do funcionário"),
    AGENDA("3", "Código da agenda"),
    PERIODO("4", "Período");

    private final String codigo;
    private final String descricao;

    OpcoesComboBuscarCompromisso(
            String codigo,
            String descricao) {

        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static OpcoesComboBuscarCompromisso buscarPor(
            String codigo) {

        if (codigo == null ||
                codigo.trim().isEmpty()) {

            throw new BusinessException(
                    "Selecione uma opção de pesquisa."
            );
        }

        for (OpcoesComboBuscarCompromisso opcao : values()) {

            if (opcao.getCodigo().equals(codigo.trim())) {

                return opcao;
            }
        }

        throw new BusinessException(
                "Opção de pesquisa inválida."
        );
    }
}