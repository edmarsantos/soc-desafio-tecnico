package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.CompromissoBusiness;
import br.com.soc.sistema.vo.AgendaVo;

class RegrasAgendamentoIntegrationTest extends H2TestSupport {

    private static final String SOMENTE_MANHA =
            "A agenda está disponível somente no período da manhã.";
    private static final String SOMENTE_TARDE =
            "A agenda está disponível somente no período da tarde.";
    private static final String COMPROMISSOS_INCOMPATIVEIS =
            "Não é possível alterar o período da agenda, "
                    + "pois existem compromissos incompatíveis "
                    + "com a nova disponibilidade.";

    private final CompromissoBusiness compromissoBusiness =
            new CompromissoBusiness();
    private final AgendaBusiness agendaBusiness = new AgendaBusiness();

    private long idFuncionario;

    @BeforeEach
    void criarFuncionario() throws SQLException {

        idFuncionario = inserirFuncionario(nomeUnico("João"));
    }

    @ParameterizedTest(name = "período {0} às {1}")
    @CsvSource({
            "1, 00:00:00",
            "1, 08:00:00",
            "1, 11:59:59",
            "2, 12:00:00",
            "2, 16:00:00",
            "2, 23:59:59",
            "3, 00:00:00",
            "3, 08:00:00",
            "3, 11:59:59",
            "3, 12:00:00",
            "3, 16:00:00",
            "3, 23:59:59"
    })
    void deveCadastrarCompromissoEmHorarioDisponivel(
            int periodo,
            LocalTime horario) throws SQLException {

        long idAgenda = inserirAgenda(nomeUnico("Agenda"), periodo);

        compromissoBusiness.salvarCompromisso(
                compromissoVo(null, idFuncionario, idAgenda, DATA, horario)
        );

        List<Long> ids = idsDeCompromissosDaAgenda(idAgenda);
        assertEquals(1, ids.size());
        assertCompromissoPersistido(
                ids.get(0), idFuncionario, idAgenda, DATA, horario);
    }

    @ParameterizedTest(name = "período {0} às {1}")
    @CsvSource({
            "1, 12:00:00",
            "1, 16:00:00",
            "1, 23:59:59",
            "2, 00:00:00",
            "2, 08:00:00",
            "2, 11:59:59"
    })
    void deveBloquearCadastroEmHorarioIndisponivel(
            int periodo,
            LocalTime horario) throws SQLException {

        long idAgenda = inserirAgenda(nomeUnico("Agenda"), periodo);

        assertErroDeNegocio(
                mensagemDoPeriodo(periodo),
                () -> compromissoBusiness.salvarCompromisso(compromissoVo(
                        null, idFuncionario, idAgenda, DATA, horario))
        );

        assertTrue(idsDeCompromissosDaAgenda(idAgenda).isEmpty());
        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
    }

    @ParameterizedTest(name = "período {0} de {1} para {2}")
    @CsvSource({
            "1, 08:00:00, 11:59:59",
            "2, 16:00:00, 12:00:00"
    })
    void deveAtualizarParaHorarioCompativel(
            int periodo,
            LocalTime original,
            LocalTime novo) throws SQLException {

        long idAgenda = inserirAgenda(nomeUnico("Agenda"), periodo);
        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, original);

        compromissoBusiness.atualizarCompromisso(
                compromissoVo(id, idFuncionario, idAgenda, DATA, novo)
        );

        assertCompromissoPersistido(id, idFuncionario, idAgenda, DATA, novo);
    }

    @ParameterizedTest(name = "período {0} de {1} para {2}")
    @CsvSource({
            "1, 08:00:00, 12:00:00",
            "2, 16:00:00, 11:59:59"
    })
    void devePreservarCompromissoAoAtualizarParaHorarioIncompativel(
            int periodo,
            LocalTime original,
            LocalTime novo) throws SQLException {

        long idAgenda = inserirAgenda(nomeUnico("Agenda"), periodo);
        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, original);

        assertErroDeNegocio(
                mensagemDoPeriodo(periodo),
                () -> compromissoBusiness.atualizarCompromisso(compromissoVo(
                        id, idFuncionario, idAgenda, DATA.plusDays(1), novo))
        );

        assertCompromissoPersistido(
                id, idFuncionario, idAgenda, DATA, original);
    }

    @ParameterizedTest(name = "{0} para agenda de período {1}")
    @CsvSource({
            "08:00:00, 1",
            "16:00:00, 2"
    })
    void deveAtualizarParaAgendaCompativel(
            LocalTime horario,
            int periodoDestino) throws SQLException {

        long origem = inserirAgenda(nomeUnico("Origem"), AMBOS);
        long destino = inserirAgenda(nomeUnico("Destino"), periodoDestino);
        long id = inserirCompromisso(idFuncionario, origem, DATA, horario);

        compromissoBusiness.atualizarCompromisso(
                compromissoVo(id, idFuncionario, destino, DATA, horario)
        );

        assertCompromissoPersistido(id, idFuncionario, destino, DATA, horario);
    }

    @ParameterizedTest(name = "{0} para agenda de período {1}")
    @CsvSource({
            "16:00:00, 1",
            "08:00:00, 2"
    })
    void devePreservarCompromissoAoAtualizarParaAgendaIncompativel(
            LocalTime horario,
            int periodoDestino) throws SQLException {

        long origem = inserirAgenda(nomeUnico("Origem"), AMBOS);
        long destino = inserirAgenda(nomeUnico("Destino"), periodoDestino);
        long id = inserirCompromisso(idFuncionario, origem, DATA, horario);

        assertErroDeNegocio(
                mensagemDoPeriodo(periodoDestino),
                () -> compromissoBusiness.atualizarCompromisso(compromissoVo(
                        id, idFuncionario, destino, DATA.plusDays(1), horario))
        );

        assertCompromissoPersistido(id, idFuncionario, origem, DATA, horario);
        assertTrue(idsDeCompromissosDaAgenda(destino).isEmpty());
    }

    @ParameterizedTest(name = "período {0} para {1} com compromissos {2}")
    @CsvSource({
            "3, 1, 08:00",
            "3, 2, 16:00",
            "3, 2, 12:00",
            "1, 3, 08:00",
            "2, 3, 16:00"
    })
    void devePermitirAlterarPeriodoComCompromissosCompativeis(
            int periodoOriginal,
            int novoPeriodo,
            String horarios) throws SQLException {

        long idAgenda = inserirAgenda(nomeUnico("Original"), periodoOriginal);
        List<Long> compromissos = inserirCompromissos(idAgenda, horarios);
        String novoNome = nomeUnico("Alterada");

        agendaBusiness.atualizarAgenda(new AgendaVo(
                String.valueOf(idAgenda), novoNome, novoPeriodo));

        assertAgendaPersistida(idAgenda, novoNome, novoPeriodo);
        assertCompromissosPreservados(compromissos, idAgenda, horarios);
    }

    @ParameterizedTest(name = "período 3 para {0} com compromissos {1}")
    @CsvSource({
            "1, 16:00",
            "2, 08:00",
            "1, 12:00",
            "1, 08:00;16:00",
            "2, 08:00;16:00"
    })
    void devePreservarAgendaAoAlterarPeriodoComCompromissosIncompativeis(
            int novoPeriodo,
            String horarios) throws SQLException {

        String nomeOriginal = nomeUnico("Original");
        long idAgenda = inserirAgenda(nomeOriginal, AMBOS);
        List<Long> compromissos = inserirCompromissos(idAgenda, horarios);

        assertErroDeNegocio(
                COMPROMISSOS_INCOMPATIVEIS,
                () -> agendaBusiness.atualizarAgenda(new AgendaVo(
                        String.valueOf(idAgenda),
                        nomeUnico("Alterada"),
                        novoPeriodo))
        );

        assertAgendaPersistida(idAgenda, nomeOriginal, AMBOS);
        assertCompromissosPreservados(compromissos, idAgenda, horarios);
    }

    private List<Long> inserirCompromissos(long idAgenda, String horarios)
            throws SQLException {

        List<Long> ids = new ArrayList<>();

        for (String horario : horarios.split(";")) {

            ids.add(inserirCompromisso(
                    idFuncionario, idAgenda, DATA, LocalTime.parse(horario)));
        }

        return ids;
    }

    private void assertCompromissosPreservados(
            List<Long> ids,
            long idAgenda,
            String horarios) throws SQLException {

        String[] esperados = horarios.split(";");

        assertEquals(ids, idsDeCompromissosDaAgenda(idAgenda));

        for (int i = 0; i < esperados.length; i++) {

            assertCompromissoPersistido(
                    ids.get(i),
                    idFuncionario,
                    idAgenda,
                    DATA,
                    LocalTime.parse(esperados[i])
            );
        }
    }

    private static String mensagemDoPeriodo(int periodo) {

        return periodo == MANHA ? SOMENTE_MANHA : SOMENTE_TARDE;
    }
}
