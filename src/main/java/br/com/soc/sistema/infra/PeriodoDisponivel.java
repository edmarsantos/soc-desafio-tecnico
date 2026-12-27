package br.com.soc.sistema.infra;

import br.com.soc.sistema.exception.BusinessException;

public enum PeriodoDisponivel {

    MANHA(1, "Manhã"),
    TARDE(2, "Tarde"),
    AMBOS(3, "Ambos");

    private final int codigo;
    private final String descricao;

    PeriodoDisponivel(int codigo, String descricao) {

        this.codigo = codigo;
        this.descricao = descricao;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static PeriodoDisponivel buscarPor(Integer codigo) {

        if (codigo == null) {

            throw new BusinessException(
                    "O período disponível é obrigatório."
            );
        }

        for (PeriodoDisponivel periodo : values()) {

            if (periodo.getCodigo() == codigo) {

                return periodo;
            }
        }

        throw new BusinessException(
                "Período disponível inválido."
        );
    }

}
