package br.com.soc.sistema.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CompromissoVoTest {

    @ParameterizedTest
    @CsvSource({
            "2024-03-05, 05/03/2024",
            "2024-02-29, 29/02/2024",
            "2024-12-31, 31/12/2024"
    })
    void deveFormatarDataNoPadraoBrasileiro(LocalDate data, String esperada) {

        CompromissoVo compromisso = new CompromissoVo();
        compromisso.setData(data);

        assertEquals(esperada, compromisso.getDataFormatada());
    }

    @ParameterizedTest
    @CsvSource({
            "00:00:00, 00:00:00",
            "08:05, 08:05:00",
            "12:00:00, 12:00:00",
            "23:59:59, 23:59:59"
    })
    void deveFormatarHorarioEm24HorasComSegundos(
            LocalTime horario,
            String esperado) {

        CompromissoVo compromisso = new CompromissoVo();
        compromisso.setHorario(horario);

        assertEquals(esperado, compromisso.getHorarioFormatado());
    }

    @Test
    void deveRetornarTextoVazioQuandoDataEHorarioForemNulos() {

        CompromissoVo compromisso = new CompromissoVo("1", "2", "3", null, null);

        assertEquals("", compromisso.getDataFormatada());
        assertEquals("", compromisso.getHorarioFormatado());
    }
}
