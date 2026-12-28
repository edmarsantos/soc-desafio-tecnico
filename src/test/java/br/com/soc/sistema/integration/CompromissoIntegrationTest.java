package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.soc.sistema.business.CompromissoBusiness;
import br.com.soc.sistema.vo.CompromissoVo;

class CompromissoIntegrationTest extends H2TestSupport {

    private static final String NAO_ENCONTRADO = "Compromisso não encontrado.";

    private final CompromissoBusiness business = new CompromissoBusiness();

    private String nomeFuncionario;
    private String nomeAgenda;
    private long idFuncionario;
    private long idAgenda;

    @BeforeEach
    void criarFuncionarioEAgenda() throws SQLException {

        nomeFuncionario = nomeUnico("João");
        nomeAgenda = nomeUnico("Avaliação");
        idFuncionario = inserirFuncionario(nomeFuncionario);
        idAgenda = inserirAgenda(nomeAgenda, AMBOS);
    }

    @Test
    void deveCadastrarCompromissoComIdGeradoERelacionamentos()
            throws SQLException {

        LocalTime horario = LocalTime.of(14, 35, 20);

        business.salvarCompromisso(
                compromissoVo(null, idFuncionario, idAgenda, DATA, horario)
        );

        List<Long> ids = idsDeCompromissosDoFuncionario(idFuncionario);
        assertEquals(1, ids.size());
        assertTrue(ids.get(0) > 0);
        assertCompromissoPersistido(
                ids.get(0), idFuncionario, idAgenda, DATA, horario
        );
    }

    @Test
    void deveBuscarCompromissoComNomesDoFuncionarioEDaAgenda()
            throws SQLException {

        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, OITO_HORAS);

        CompromissoVo compromisso =
                business.buscarCompromissoPor(String.valueOf(id));

        assertEquals(String.valueOf(id), compromisso.getRowid());
        assertEquals(String.valueOf(idFuncionario), compromisso.getIdFuncionario());
        assertEquals(String.valueOf(idAgenda), compromisso.getIdAgenda());
        assertEquals(nomeFuncionario, compromisso.getNomeFuncionario());
        assertEquals(nomeAgenda, compromisso.getNomeAgenda());
        assertEquals(DATA, compromisso.getData());
        assertEquals(OITO_HORAS, compromisso.getHorario());
        assertEquals(
                Collections.singletonList(id),
                idsDosCompromissos(business.filtrarPorCodigo(String.valueOf(id)))
        );
    }

    @Test
    void naoDeveEncontrarCompromissoPorIdInexistente() throws SQLException {

        String id = String.valueOf(
                idDeCompromissoInexistente(idFuncionario, idAgenda)
        );

        assertNull(business.buscarCompromissoPor(id));
        assertTrue(business.filtrarPorCodigo(id).isEmpty());
    }

    @Test
    void devePesquisarSomenteCompromissosDoFuncionarioOuDaAgenda()
            throws SQLException {

        long outroFuncionario = inserirFuncionario(nomeUnico("Maria"));
        long outraAgenda = inserirAgenda(nomeUnico("Audiometria"), AMBOS);

        long base = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);
        long mesmoFuncionario = inserirCompromisso(
                idFuncionario, outraAgenda, DATA, DEZESSEIS_HORAS);
        long mesmaAgenda = inserirCompromisso(
                outroFuncionario, idAgenda, DATA, DEZESSEIS_HORAS);

        assertEquals(
                Arrays.asList(base, mesmoFuncionario),
                idsDosCompromissos(business.filtrarPorFuncionario(
                        String.valueOf(idFuncionario)))
        );
        assertEquals(
                Arrays.asList(base, mesmaAgenda),
                idsDosCompromissos(business.filtrarPorAgenda(
                        String.valueOf(idAgenda)))
        );
    }

    @Test
    void deveIncluirOsLimitesDoPeriodoEExcluirDatasForaDele()
            throws SQLException {

        LocalDate inicio = LocalDate.of(2024, 2, 28);
        LocalDate fim = LocalDate.of(2024, 3, 2);

        inserirCompromissoEm(LocalDate.of(2024, 2, 27));
        long noInicio = inserirCompromissoEm(inicio);
        long noMeio = inserirCompromissoEm(LocalDate.of(2024, 2, 29));
        long noFim = inserirCompromissoEm(fim);
        inserirCompromissoEm(LocalDate.of(2024, 3, 3));

        assertEquals(
                Arrays.asList(noInicio, noMeio, noFim),
                idsDoTeste(business.filtrarPorPeriodo(inicio, fim))
        );
    }

    @Test
    void devePesquisarPeriodoDeUmUnicoDia() throws SQLException {

        inserirCompromissoEm(DATA.minusDays(1));
        long noDia = inserirCompromissoEm(DATA);
        inserirCompromissoEm(DATA.plusDays(1));

        assertEquals(
                Collections.singletonList(noDia),
                idsDoTeste(business.filtrarPorPeriodo(DATA, DATA))
        );
    }

    @Test
    void naoDeveRetornarCompromissosEmPeriodoSemResultados()
            throws SQLException {

        inserirCompromissoEm(DATA);

        assertTrue(idsDoTeste(business.filtrarPorPeriodo(
                DATA.plusDays(1), DATA.plusDays(30))).isEmpty());
    }

    @Test
    void deveOrdenarPorDataHorarioEIdEmTodasAsConsultas() throws SQLException {

        LocalDate diaSeguinte = DATA.plusDays(1);

        long quarto = inserirCompromisso(
                idFuncionario, idAgenda, diaSeguinte, OITO_HORAS);
        long terceiro = inserirCompromisso(
                idFuncionario, idAgenda, DATA, DEZESSEIS_HORAS);
        long primeiro = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);
        long segundo = inserirCompromisso(
                idFuncionario, idAgenda, DATA, OITO_HORAS);

        List<Long> esperado = Arrays.asList(primeiro, segundo, terceiro, quarto);

        assertEquals(esperado, idsDoTeste(business.trazerTodosOsCompromissos()));
        assertEquals(esperado, idsDosCompromissos(
                business.filtrarPorFuncionario(String.valueOf(idFuncionario))));
        assertEquals(esperado, idsDosCompromissos(
                business.filtrarPorAgenda(String.valueOf(idAgenda))));
        assertEquals(esperado, idsDoTeste(
                business.filtrarPorPeriodo(DATA, diaSeguinte)));
    }

    @Test
    void deveAtualizarDataEHorarioSemAfetarOutroCompromisso()
            throws SQLException {

        long id = inserirCompromissoEm(DATA);
        long outro = inserirCompromissoEm(DATA);
        LocalDate novaData = LocalDate.of(2024, 12, 31);

        business.atualizarCompromisso(compromissoVo(
                id, idFuncionario, idAgenda, novaData, DEZESSEIS_HORAS));

        assertCompromissoPersistido(
                id, idFuncionario, idAgenda, novaData, DEZESSEIS_HORAS);
        assertCompromissoPersistido(
                outro, idFuncionario, idAgenda, DATA, OITO_HORAS);
    }

    @Test
    void deveAtualizarFuncionarioVinculado() throws SQLException {

        long id = inserirCompromissoEm(DATA);
        long novoFuncionario = inserirFuncionario(nomeUnico("Maria"));

        business.atualizarCompromisso(compromissoVo(
                id, novoFuncionario, idAgenda, DATA, OITO_HORAS));

        assertCompromissoPersistido(
                id, novoFuncionario, idAgenda, DATA, OITO_HORAS);
        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
    }

    @Test
    void deveAtualizarAgendaVinculada() throws SQLException {

        long id = inserirCompromissoEm(DATA);
        long novaAgenda = inserirAgenda(nomeUnico("Audiometria"), AMBOS);

        business.atualizarCompromisso(compromissoVo(
                id, idFuncionario, novaAgenda, DATA, OITO_HORAS));

        assertCompromissoPersistido(
                id, idFuncionario, novaAgenda, DATA, OITO_HORAS);
        assertTrue(idsDeCompromissosDaAgenda(idAgenda).isEmpty());
    }

    @Test
    void deveRejeitarAtualizacaoDeCompromissoInexistente()
            throws SQLException {

        long id = idDeCompromissoInexistente(idFuncionario, idAgenda);

        assertErroDeNegocio(
                NAO_ENCONTRADO,
                () -> business.atualizarCompromisso(compromissoVo(
                        id, idFuncionario, idAgenda, DATA, OITO_HORAS))
        );

        assertTrue(idsDeCompromissosDoFuncionario(idFuncionario).isEmpty());
    }

    @Test
    void deveExcluirCompromissoPreservandoFuncionarioEAgenda()
            throws SQLException {

        long excluido = inserirCompromissoEm(DATA);
        long mantido = inserirCompromissoEm(DATA);

        business.excluirCompromisso(String.valueOf(excluido));

        assertFalse(existeCompromisso(excluido));
        assertTrue(existeCompromisso(mantido));
        assertTrue(existeFuncionario(idFuncionario));
        assertTrue(existeAgenda(idAgenda));
    }

    @Test
    void deveRejeitarExclusaoDeCompromissoInexistente() throws SQLException {

        long mantido = inserirCompromissoEm(DATA);
        String id = String.valueOf(
                idDeCompromissoInexistente(idFuncionario, idAgenda)
        );

        assertErroDeNegocio(
                NAO_ENCONTRADO,
                () -> business.excluirCompromisso(id)
        );

        assertTrue(existeCompromisso(mantido));
    }

    private long inserirCompromissoEm(LocalDate data) throws SQLException {

        return inserirCompromisso(idFuncionario, idAgenda, data, OITO_HORAS);
    }

    private List<Long> idsDoTeste(List<CompromissoVo> compromissos) {

        return idsDosCompromissos(compromissos.stream()
                .filter(compromisso ->
                        nomeFuncionario.equals(compromisso.getNomeFuncionario()))
                .collect(Collectors.toList()));
    }
}
