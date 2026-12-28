package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.soc.sistema.action.RelatorioCompromissoAction;

class RelatorioCompromissoActionIntegrationTest
        extends RelatorioCompromissoTestSupport {

    @Test
    void deveAbrirRelatorioSemPesquisarCompromissos() {

        RelatorioCompromissoAction action = new RelatorioCompromissoAction();

        assertEquals("success", action.abrir());

        assertFalse(action.isPesquisado());
        assertSemCompromissos(action);
        assertNull(action.getArquivoExcel());
        assertFalse(action.hasActionErrors());
        assertFalse(action.hasActionMessages());
    }

    @Test
    void devePesquisarCompromissosDoPeriodoSemAlterarOBanco()
            throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        RelatorioCompromissoAction action = novaAction(INICIO, FIM);

        assertEquals("success", action.pesquisar());

        assertTrue(action.isPesquisado());
        assertEquals(5, action.getTotalCompromissos());
        assertEquals(linhasDoPeriodo(), linhasDoModelo(action.getCompromissos()));
        assertFalse(action.hasActionErrors());
        assertFalse(action.hasActionMessages());
        assertNull(action.getArquivoExcel());
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveInformarQuandoPeriodoValidoNaoPossuirCompromissos() {

        RelatorioCompromissoAction action =
                novaAction(INICIO_SEM_REGISTROS, FIM_SEM_REGISTROS);

        assertEquals("success", action.pesquisar());

        assertTrue(action.isPesquisado());
        assertSemCompromissos(action);
        assertFalse(action.hasActionErrors());
        assertEquals(
                Collections.singletonList(SEM_REGISTROS),
                textos(action.getActionMessages())
        );
    }

    @ParameterizedTest(name = "[{index}] de {0} até {1}: {2}")
    @MethodSource("filtrosInvalidos")
    void deveRejeitarPesquisaComFiltroInvalido(
            String dataInicial,
            String dataFinal,
            String mensagem) {

        assertPesquisaRejeitada(novaAction(dataInicial, dataFinal), mensagem);
    }

    @Test
    void deveRejeitarPesquisaComFiltroNulo() {

        RelatorioCompromissoAction action = new RelatorioCompromissoAction();
        action.setFiltrar(null);

        assertPesquisaRejeitada(action, FILTRO_NAO_INFORMADO);
    }

    @Test
    void deveSubstituirResultadoAnteriorEmNovaPesquisaValida() {

        RelatorioCompromissoAction action = novaAction(INICIO, FIM);
        action.pesquisar();
        assertEquals(5, action.getTotalCompromissos());

        definirPeriodo(action, INICIO, INICIO);
        action.pesquisar();

        assertTrue(action.isPesquisado());
        assertEquals(2, action.getTotalCompromissos());
        assertEquals(
                Arrays.asList(linhaB(), linhaC()),
                linhasDoModelo(action.getCompromissos())
        );
    }

    @Test
    void deveDescartarResultadoAnteriorEmNovaPesquisaInvalida() {

        RelatorioCompromissoAction action = novaAction(INICIO, FIM);
        action.pesquisar();
        assertEquals(5, action.getTotalCompromissos());

        definirPeriodo(action, FIM, INICIO);
        action.pesquisar();

        assertFalse(action.isPesquisado());
        assertSemCompromissos(action);
    }

    private static void assertPesquisaRejeitada(
            RelatorioCompromissoAction action,
            String mensagem) {

        assertEquals("success", action.pesquisar());

        assertFalse(action.isPesquisado());
        assertSemCompromissos(action);
        assertEquals(
                Collections.singletonList(mensagem),
                textos(action.getActionErrors())
        );
        assertFalse(action.hasActionMessages());
    }

    private static void assertSemCompromissos(
            RelatorioCompromissoAction action) {

        assertTrue(action.getCompromissos().isEmpty());
        assertEquals(0, action.getTotalCompromissos());
    }
}
