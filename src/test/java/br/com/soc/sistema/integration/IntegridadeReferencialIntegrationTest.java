package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.CompromissoBusiness;
import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.dao.AgendaDao;
import br.com.soc.sistema.exception.RegistroVinculadoException;

class IntegridadeReferencialIntegrationTest extends H2TestSupport {

    private static final String REGISTRO_FILHO_EXISTE = "23503";
    private static final String REGISTRO_PAI_INEXISTENTE = "23506";

    private final FuncionarioBusiness funcionarioBusiness =
            new FuncionarioBusiness();
    private final AgendaBusiness agendaBusiness = new AgendaBusiness();
    private final CompromissoBusiness compromissoBusiness =
            new CompromissoBusiness();

    private long idFuncionario;
    private long idAgenda;

    @BeforeEach
    void criarFuncionarioEAgenda() throws SQLException {

        idFuncionario = inserirFuncionario(nomeUnico("João"));
        idAgenda = inserirAgenda(nomeUnico("Integral"), AMBOS);
    }

    @Test
    void deveExcluirEmCascataSomenteCompromissosDoFuncionarioExcluido()
            throws SQLException {

        long outroFuncionario = inserirFuncionario(nomeUnico("Maria"));
        long primeiro = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);
        long segundo = inserirCompromisso(
                idFuncionario, idAgenda, DATA, DEZESSEIS_HORAS);
        long doOutro = inserirCompromisso(
                outroFuncionario, idAgenda, DATA, OITO_HORAS);

        funcionarioBusiness.excluirFuncionario(String.valueOf(idFuncionario));

        assertFalse(existeFuncionario(idFuncionario));
        assertFalse(existeCompromisso(primeiro));
        assertFalse(existeCompromisso(segundo));
        assertTrue(existeFuncionario(outroFuncionario));
        assertTrue(existeAgenda(idAgenda));
        assertCompromissoPersistido(
                doOutro, outroFuncionario, idAgenda, DATA, OITO_HORAS);
    }

    @Test
    void bancoDeveAplicarCascadeEmExclusaoDiretaDoFuncionario()
            throws SQLException {

        long compromisso = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);

        int excluidos = executar(
                "DELETE FROM funcionario WHERE rowid = ?", idFuncionario);

        assertEquals(1, excluidos);
        assertFalse(existeCompromisso(compromisso));
        assertTrue(existeAgenda(idAgenda));
    }

    @Test
    void deveBloquearExclusaoDaAgendaAteQueOCompromissoSejaExcluido()
            throws SQLException {

        long compromisso = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);

        assertErroDeNegocio(
                "Não é possível excluir a agenda, "
                        + "pois existem compromissos vinculados.",
                () -> agendaBusiness.excluirAgenda(String.valueOf(idAgenda))
        );

        assertTrue(existeAgenda(idAgenda));
        assertTrue(existeFuncionario(idFuncionario));
        assertCompromissoPersistido(
                compromisso, idFuncionario, idAgenda, DATA, OITO_HORAS);

        compromissoBusiness.excluirCompromisso(String.valueOf(compromisso));
        agendaBusiness.excluirAgenda(String.valueOf(idAgenda));

        assertFalse(existeAgenda(idAgenda));
    }

    @Test
    void daoDeveTraduzirViolacaoParaRegistroVinculadoException()
            throws SQLException {

        inserirCompromisso(idFuncionario, idAgenda, DATA, OITO_HORAS);

        try (AgendaDao dao = new AgendaDao()) {

            RegistroVinculadoException erro = assertThrows(
                    RegistroVinculadoException.class,
                    () -> dao.deleteAgenda(idAgenda)
            );

            assertEquals(
                    "A agenda possui registros vinculados.",
                    erro.getMessage()
            );
            assertEquals(
                    REGISTRO_FILHO_EXISTE,
                    ((SQLException) erro.getCause()).getSQLState()
            );
        }

        assertTrue(existeAgenda(idAgenda));
    }

    @Test
    void bancoDeveAplicarRestrictEmExclusaoDiretaDaAgenda()
            throws SQLException {

        long compromisso = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);

        assertViolacao(
                REGISTRO_FILHO_EXISTE,
                "fk_compromisso_agenda",
                () -> executar("DELETE FROM agenda WHERE rowid = ?", idAgenda)
        );

        assertTrue(existeAgenda(idAgenda));
        assertTrue(existeCompromisso(compromisso));
    }

    @Test
    void deveRejeitarCadastroComFuncionarioInexistente() throws SQLException {

        long inexistente = idDeFuncionarioInexistente();

        assertErroDeNegocio(
                "Funcionário não encontrado.",
                () -> compromissoBusiness.salvarCompromisso(compromissoVo(
                        null, inexistente, idAgenda, DATA, OITO_HORAS))
        );

        assertTrue(idsDeCompromissosDaAgenda(idAgenda).isEmpty());
    }

    @Test
    void deveRejeitarCadastroComAgendaInexistente() throws SQLException {

        long inexistente = idDeAgendaInexistente();

        assertErroDeNegocio(
                "Agenda não encontrada.",
                () -> compromissoBusiness.salvarCompromisso(compromissoVo(
                        null, idFuncionario, inexistente, DATA, OITO_HORAS))
        );

        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
    }

    @Test
    void devePreservarCompromissoAoAtualizarParaFuncionarioInexistente()
            throws SQLException {

        long inexistente = idDeFuncionarioInexistente();
        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, OITO_HORAS);

        assertErroDeNegocio(
                "Funcionário não encontrado.",
                () -> compromissoBusiness.atualizarCompromisso(compromissoVo(
                        id, inexistente, idAgenda,
                        DATA.plusDays(1), DEZESSEIS_HORAS))
        );

        assertCompromissoPersistido(
                id, idFuncionario, idAgenda, DATA, OITO_HORAS);
    }

    @Test
    void devePreservarCompromissoAoAtualizarParaAgendaInexistente()
            throws SQLException {

        long inexistente = idDeAgendaInexistente();
        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, OITO_HORAS);

        assertErroDeNegocio(
                "Agenda não encontrada.",
                () -> compromissoBusiness.atualizarCompromisso(compromissoVo(
                        id, idFuncionario, inexistente,
                        DATA.plusDays(1), DEZESSEIS_HORAS))
        );

        assertCompromissoPersistido(
                id, idFuncionario, idAgenda, DATA, OITO_HORAS);
    }

    @Test
    void bancoDeveRejeitarCompromissoComFuncionarioInexistente()
            throws SQLException {

        long inexistente = idDeFuncionarioInexistente();

        assertViolacao(
                REGISTRO_PAI_INEXISTENTE,
                "fk_compromisso_funcionario",
                () -> inserirCompromisso(inexistente, idAgenda, DATA, OITO_HORAS)
        );

        assertTrue(idsDeCompromissosDaAgenda(idAgenda).isEmpty());
    }

    @Test
    void bancoDeveRejeitarCompromissoComAgendaInexistente()
            throws SQLException {

        long inexistente = idDeAgendaInexistente();

        assertViolacao(
                REGISTRO_PAI_INEXISTENTE,
                "fk_compromisso_agenda",
                () -> inserirCompromisso(
                        idFuncionario, inexistente, DATA, OITO_HORAS)
        );

        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
    }
}
