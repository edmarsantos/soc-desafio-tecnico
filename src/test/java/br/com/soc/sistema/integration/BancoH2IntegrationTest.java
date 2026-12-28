package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BancoH2IntegrationTest extends H2TestSupport {

    private static final String VALOR_NULO = "23502";
    private static final String CHECK_VIOLADO = "23513";

    @ParameterizedTest
    @ValueSource(strings = {"funcionario", "agenda", "compromisso"})
    void deveExistirUmaUnicaTabelaComONomeEsperado(String tabela)
            throws SQLException {

        try (Connection conexao = abrirConexao();
             ResultSet tabelas = conexao.getMetaData()
                     .getTables(null, null, tabela, null)) {

            assertTrue(tabelas.next());
            assertEquals(tabela, tabelas.getString("TABLE_NAME"));
            assertFalse(tabelas.next());
        }
    }

    @Test
    void deveGerarChavesPrimariasDistintasAutomaticamente()
            throws SQLException {

        long funcionario1 = inserirFuncionario(nomeUnico("João"));
        long funcionario2 = inserirFuncionario(nomeUnico("Maria"));
        long agenda1 = inserirAgenda(nomeUnico("Primeira"), AMBOS);
        long agenda2 = inserirAgenda(nomeUnico("Segunda"), AMBOS);
        long compromisso1 = inserirCompromisso(
                funcionario1, agenda1, DATA, OITO_HORAS);
        long compromisso2 = inserirCompromisso(
                funcionario1, agenda1, DATA, OITO_HORAS);

        assertNotEquals(funcionario1, funcionario2);
        assertNotEquals(agenda1, agenda2);
        assertNotEquals(compromisso1, compromisso2);
        assertTrue(existeFuncionario(funcionario1));
        assertTrue(existeAgenda(agenda1));
        assertTrue(existeCompromisso(compromisso1));
    }

    @Test
    void deveRejeitarNomeNuloDoFuncionario() {

        assertViolacao(
                VALOR_NULO,
                "nm_funcionario",
                () -> inserirFuncionario(null)
        );
    }

    @Test
    void deveRejeitarNomeNuloDaAgenda() {

        assertViolacao(
                VALOR_NULO,
                "nm_agenda",
                () -> inserirAgenda(null, AMBOS)
        );
    }

    @Test
    void deveRejeitarPeriodoNuloDaAgenda() throws SQLException {

        String nome = nomeUnico("Sem período");

        assertViolacao(
                VALOR_NULO,
                "periodo_disponivel",
                () -> inserirAgenda(nome, null)
        );

        assertTrue(idsDeAgendasComNome(nome).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 4})
    void deveRejeitarPeriodoForaDoCheckNaInclusaoENaAlteracao(int periodo)
            throws SQLException {

        String nomeInvalido = nomeUnico("Inválida");
        String nomeValido = nomeUnico("Válida");
        long id = inserirAgenda(nomeValido, MANHA);

        assertViolacao(
                CHECK_VIOLADO,
                "ck_agenda_periodo_disponivel",
                () -> inserirAgenda(nomeInvalido, periodo)
        );
        assertViolacao(
                CHECK_VIOLADO,
                "ck_agenda_periodo_disponivel",
                () -> executar(
                        "UPDATE agenda SET periodo_disponivel = ? WHERE rowid = ?",
                        periodo,
                        id
                )
        );

        assertTrue(idsDeAgendasComNome(nomeInvalido).isEmpty());
        assertAgendaPersistida(id, nomeValido, MANHA);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "id_funcionario",
            "id_agenda",
            "dt_compromisso",
            "hr_compromisso"
    })
    void deveRejeitarCompromissoComColunaObrigatoriaNula(String coluna)
            throws SQLException {

        long idFuncionario = inserirFuncionario(nomeUnico("João"));
        long idAgenda = inserirAgenda(nomeUnico("Agenda"), AMBOS);

        assertViolacao(
                VALOR_NULO,
                coluna,
                () -> inserirCompromisso(
                        "id_funcionario".equals(coluna) ? null : idFuncionario,
                        "id_agenda".equals(coluna) ? null : idAgenda,
                        "dt_compromisso".equals(coluna) ? null : DATA,
                        "hr_compromisso".equals(coluna) ? null : OITO_HORAS
                )
        );

        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
        assertTrue(idsDeCompromissosDaAgenda(idAgenda).isEmpty());
    }
}
