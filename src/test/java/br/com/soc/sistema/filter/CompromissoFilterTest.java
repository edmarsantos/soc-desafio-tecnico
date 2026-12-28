package br.com.soc.sistema.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscarCompromisso;

class CompromissoFilterTest {

    private final CompromissoFilter filtro = new CompromissoFilter();

    @ParameterizedTest
    @CsvSource({
            "1, ID",
            "2, FUNCIONARIO",
            "3, AGENDA",
            "4, PERIODO",
            "' 4 ', PERIODO"
    })
    void deveObterOpcaoDeBusca(
            String codigo,
            OpcoesComboBuscarCompromisso esperada) {

        filtro.setOpcoesCombo(codigo);

        assertEquals(esperada, filtro.obterOpcaoBusca());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void deveExigirOpcaoDeBusca(String codigo) {

        filtro.setOpcoesCombo(codigo);

        BusinessException erro = assertThrows(
                BusinessException.class,
                filtro::obterOpcaoBusca
        );

        assertEquals("Selecione uma opção de pesquisa.", erro.getMessage());
    }

    @Test
    void deveRejeitarOpcaoDeBuscaInexistente() {

        filtro.setOpcoesCombo("5");

        BusinessException erro = assertThrows(
                BusinessException.class,
                filtro::obterOpcaoBusca
        );

        assertEquals("Opção de pesquisa inválida.", erro.getMessage());
    }

    @Test
    void deveConverterDataInicialEFinalDeFormaIndependente() {

        filtro.setDataInicial("2024-01-01");
        filtro.setDataFinal("2024-12-31");

        assertEquals(LocalDate.of(2024, 1, 1), filtro.obterDataInicial());
        assertEquals(LocalDate.of(2024, 12, 31), filtro.obterDataFinal());
    }

    @ParameterizedTest
    @CsvSource({
            "2024-02-29, 2024, 2, 29",
            "2000-02-29, 2000, 2, 29",
            "2023-02-28, 2023, 2, 28",
            "' 2024-03-15 ', 2024, 3, 15"
    })
    void deveConverterDatasIsoValidasIncluindoAnoBissexto(
            String valor, int ano, int mes, int dia) {

        LocalDate esperada = LocalDate.of(ano, mes, dia);
        filtro.setDataInicial(valor);
        filtro.setDataFinal(valor);

        assertEquals(esperada, filtro.obterDataInicial());
        assertEquals(esperada, filtro.obterDataFinal());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveRetornarNuloQuandoDataNaoForInformada(String valor) {

        filtro.setDataInicial(valor);
        filtro.setDataFinal(valor);

        assertNull(filtro.obterDataInicial());
        assertNull(filtro.obterDataFinal());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "2023-02-29",
            "1900-02-29",
            "2024-02-30",
            "2024-04-31",
            "2024-13-01",
            "2024-00-10",
            "15/03/2024",
            "2024-3-5",
            "2024-03-15T10:00:00",
            "abc"
    })
    void deveRejeitarDataInexistenteOuForaDoFormatoIso(String valor) {

        filtro.setDataInicial(valor);
        filtro.setDataFinal(valor);

        BusinessException erroInicial = assertThrows(
                BusinessException.class,
                filtro::obterDataInicial
        );
        BusinessException erroFinal = assertThrows(
                BusinessException.class,
                filtro::obterDataFinal
        );

        assertEquals("Informe uma data inicial válida.", erroInicial.getMessage());
        assertEquals("Informe uma data final válida.", erroFinal.getMessage());
    }
}
