package br.com.soc.sistema.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;

class PeriodoDisponivelTest {

    @ParameterizedTest
    @CsvSource({
            "1, MANHA, Manhã",
            "2, TARDE, Tarde",
            "3, AMBOS, Ambos"
    })
    void deveIdentificarPeriodoEDescricaoPeloCodigo(
            Integer codigo,
            PeriodoDisponivel esperado,
            String descricaoEsperada) {

        PeriodoDisponivel periodo = PeriodoDisponivel.buscarPor(codigo);

        assertEquals(esperado, periodo);
        assertEquals(codigo.intValue(), periodo.getCodigo());
        assertEquals(descricaoEsperada, periodo.getDescricao());
    }

    @Test
    void deveRejeitarCodigoNulo() {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> PeriodoDisponivel.buscarPor(null)
        );

        assertEquals("O período disponível é obrigatório.", erro.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 4, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void deveRejeitarCodigoInexistente(int codigo) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> PeriodoDisponivel.buscarPor(codigo)
        );

        assertEquals("Período disponível inválido.", erro.getMessage());
    }

    @ParameterizedTest(name = "{0}: manhã={1}, tarde={2}, ambos={3}")
    @CsvSource({
            "00:00:00, true,  false, true",
            "08:00:00, true,  false, true",
            "11:59:59, true,  false, true",
            "12:00:00, false, true,  true",
            "16:00:00, false, true,  true",
            "23:59:59, false, true,  true"
    })
    void deveValidarHorarioConformeOPeriodo(
            LocalTime horario,
            boolean permitidoManha,
            boolean permitidoTarde,
            boolean permitidoAmbos) {

        assertEquals(permitidoManha, PeriodoDisponivel.MANHA.permiteHorario(horario));
        assertEquals(permitidoTarde, PeriodoDisponivel.TARDE.permiteHorario(horario));
        assertEquals(permitidoAmbos, PeriodoDisponivel.AMBOS.permiteHorario(horario));
    }

    @ParameterizedTest
    @EnumSource(PeriodoDisponivel.class)
    void naoDevePermitirHorarioNuloEmNenhumPeriodo(PeriodoDisponivel periodo) {

        assertFalse(periodo.permiteHorario(null));
    }
}
