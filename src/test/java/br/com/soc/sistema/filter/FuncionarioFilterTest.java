package br.com.soc.sistema.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscar;

class FuncionarioFilterTest {

    @Test
    void deveIniciarSemOpcaoESemValorDeBusca() {

        FuncionarioFilter filtro = FuncionarioFilter.builder();

        assertTrue(filtro.isNullOpcoesCombo());
        assertNull(filtro.getValorBusca());
    }

    @ParameterizedTest
    @CsvSource({
            "1, ID, 10",
            "2, NOME, João"
    })
    void deveMontarFiltroComOpcaoEValorEncadeados(
            String codigo,
            OpcoesComboBuscar esperada,
            String valor) {

        FuncionarioFilter filtro = FuncionarioFilter.builder()
                .setOpcoesCombo(codigo)
                .setValorBusca(valor);

        assertEquals(esperada, filtro.getOpcoesCombo());
        assertFalse(filtro.isNullOpcoesCombo());
        assertEquals(valor, filtro.getValorBusca());
    }

    @ParameterizedTest
    @CsvSource({
            "' 1 ', ID",
            "' 2 ', NOME",
            "'\t1\t', ID"
    })
    void deveNormalizarOpcaoPreservandoOValorDeBusca(
            String codigo,
            OpcoesComboBuscar esperada) {

        FuncionarioFilter filtro = FuncionarioFilter.builder()
                .setValorBusca(" João ")
                .setOpcoesCombo(codigo);

        assertEquals(esperada, filtro.getOpcoesCombo());
        assertEquals(" João ", filtro.getValorBusca());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveLimparOpcaoAnteriorQuandoCodigoNaoForInformado(String codigo) {

        FuncionarioFilter filtro = FuncionarioFilter.builder()
                .setOpcoesCombo("1");

        filtro.setOpcoesCombo(codigo);

        assertTrue(filtro.isNullOpcoesCombo());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "3", "-1", "abc", "999"})
    void deveRejeitarOpcaoInvalida(String codigo) {

        FuncionarioFilter filtro = FuncionarioFilter.builder();

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> filtro.setOpcoesCombo(codigo)
        );

        assertEquals("Opção de pesquisa inválida.", erro.getMessage());
    }
}
