package br.com.soc.sistema.infra;

import br.com.soc.sistema.exception.BusinessException;
import java.time.LocalTime;

public enum PeriodoDisponivel {

    MANHA(1, "Manhã"),
    TARDE(2, "Tarde"),
    AMBOS(3, "Ambos");

    private final int codigo;
    private final String descricao;
    private static final LocalTime MEIO_DIA = LocalTime.of(12, 0);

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

    public boolean permiteHorario(LocalTime horario) {

        if (horario == null) {
            return false;
        }

        switch (this) {

            case MANHA:
                return horario.isBefore(MEIO_DIA);

            case TARDE:
                return !horario.isBefore(MEIO_DIA);

            case AMBOS:
                return true;

            default:
                return false;
        }
    }


}
