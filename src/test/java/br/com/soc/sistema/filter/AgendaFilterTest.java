package br.com.soc.sistema.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscar;

class AgendaFilterTest {

    @ParameterizedTest
    @CsvSource({
            "1, ID",
            "2, NOME",
            "' 1 ', ID",
            "'2 ', NOME",
            "' 2 ', NOME",
            "'\t1\t', ID"
    })
    void deveObterOpcaoIgnorandoEspacos(
            String codigo,
            OpcoesComboBuscar esperada) {

        AgendaFilter filtro = new AgendaFilter();
        filtro.setOpcoesCombo(codigo);

        assertEquals(esperada, filtro.obterOpcaoBusca());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveRetornarNuloQuandoOpcaoNaoForSelecionada(String codigo) {

        AgendaFilter filtro = new AgendaFilter();
        filtro.setOpcoesCombo(codigo);

        assertNull(filtro.obterOpcaoBusca());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "3", "-1", "abc", "999"})
    void deveRejeitarOpcaoInvalida(String codigo) {

        AgendaFilter filtro = new AgendaFilter();
        filtro.setOpcoesCombo(codigo);

        BusinessException erro = assertThrows(
                BusinessException.class,
                filtro::obterOpcaoBusca
        );

        assertEquals("Opção de pesquisa inválida.", erro.getMessage());
    }
}
