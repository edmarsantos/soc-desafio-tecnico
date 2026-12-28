package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.action.CompromissoAction;
import br.com.soc.sistema.vo.CompromissoVo;

class CompromissoActionIntegrationTest extends ActionTestSupport {

    private static final String CODIGO_OBRIGATORIO =
            "Informe o código de compromisso.";
    private static final String NAO_ENCONTRADO = "Compromisso não encontrado.";
    private static final LocalDate DIA = LocalDate.of(2027, 1, 5);
    private static final LocalTime HORARIO = LocalTime.of(8, 30, 15);

    private final CompromissoAction action = new CompromissoAction();

    private long funcionario;
    private long agenda;
    private long id;

    @BeforeEach
    void criarCompromisso() throws SQLException {

        funcionario = inserirFuncionario(nomeUnico("João"));
        agenda = inserirAgenda(nomeUnico("Avaliação"), MANHA);
        id = inserirCompromisso(funcionario, agenda, DIA, HORARIO);
    }

    @Test
    void deveListarCompromissosCadastrados() throws SQLException {

        long outro = inserirOutroCompromisso();

        assertEquals("success", action.todos());

        assertTrue(idsListados().containsAll(Arrays.asList(id, outro)));
        assertSemMensagens(action);
    }

    @Test
    void devePesquisarPorCodigoFuncionarioEAgenda() throws SQLException {

        inserirOutroCompromisso();
        List<Long> esperado = Collections.singletonList(id);

        pesquisar("1", String.valueOf(id));
        assertEquals(esperado, idsListados());

        pesquisar("2", String.valueOf(funcionario));
        assertEquals(esperado, idsListados());

        pesquisar("3", String.valueOf(agenda));
        assertEquals(esperado, idsListados());
        assertSemMensagens(action);
    }

    @Test
    void devePesquisarPorPeriodo() throws SQLException {

        inserirOutroCompromisso();

        pesquisarPeriodo("2027-01-05", "2027-01-05");

        assertEquals(Collections.singletonList(id), idsListados());
        assertSemMensagens(action);
    }

    @Test
    void deveAvisarQuandoPesquisaNaoEncontrarCompromisso()
            throws SQLException {

        pesquisar("1", String.valueOf(
                idDeCompromissoInexistente(funcionario, agenda)));

        assertTrue(action.getCompromissos().isEmpty());
        assertSomenteAviso("Nenhum compromisso encontrado.", action);
    }

    @ParameterizedTest
    @CsvSource({
            ", 1, Selecione uma opção de pesquisa.",
            "999, 1, Opção de pesquisa inválida.",
            "1, , Informe o código de compromisso.",
            "1, abc, Informe um código numérico válido para compromisso.",
            "2, 0, O código de funcionário deve ser maior que zero.",
            "3, 1.5, Informe um código numérico válido para agenda."
    })
    void deveInformarErroDePesquisaInvalida(
            String opcao,
            String valor,
            String mensagem) {

        pesquisar(opcao, valor);

        assertTrue(action.getCompromissos().isEmpty());
        assertSomenteErro(mensagem, action);
    }

    @ParameterizedTest
    @CsvSource({
            ", 2027-01-05, A data inicial é obrigatória.",
            "2027-01-05, , A data final é obrigatória.",
            "2027-02-29, 2027-03-01, Informe uma data inicial válida.",
            "2027-01-06, 2027-01-05, A data inicial não pode ser superior à data final."
    })
    void deveInformarErroDePeriodoInvalido(
            String dataInicial,
            String dataFinal,
            String mensagem) {

        pesquisarPeriodo(dataInicial, dataFinal);

        assertTrue(action.getCompromissos().isEmpty());
        assertSomenteErro(mensagem, action);
    }

    @Test
    void deveInformarErroQuandoFiltroDePesquisaForNulo() {

        action.setFiltrar(null);

        assertEquals("success", action.filtrar());

        assertSomenteErro("Selecione uma opção de pesquisa.", action);
    }

    @Test
    void deveAbrirFormularioComFuncionariosEAgendasSemGravar()
            throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("GET");
        preencher(null, funcionario, agenda, "2027-01-06", "09:00");

        assertEquals("input", action.novo());

        assertFalse(action.isEdicao());
        assertSemMensagens(action);
        assertTrue(action.getListaFuncionarios().stream().anyMatch(
                item -> String.valueOf(funcionario).equals(item.getRowid())));
        assertTrue(action.getListaAgendas().stream().anyMatch(
                item -> String.valueOf(agenda).equals(item.getRowid())));
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @ParameterizedTest
    @CsvSource({
            "2027-01-06, 09:00, 09:00:00",
            "2028-02-29, 11:59:59, 11:59:59",
            "' 2027-01-06 ', ' 09:00 ', 09:00:00"
    })
    void deveConverterCamposECadastrarCompromisso(
            String data,
            String horario,
            LocalTime horarioEsperado) throws SQLException {

        simularRequisicao("POST");
        preencher(null, funcionario, agenda, data, horario);

        assertEquals("redirect", action.novo());

        assertSemMensagens(action);
        List<Long> ids = idsDeCompromissosDoFuncionario(funcionario);
        assertEquals(2, ids.size());
        assertCompromissoPersistido(
                ids.get(1),
                funcionario,
                agenda,
                LocalDate.parse(data.trim()),
                horarioEsperado
        );
    }

    @ParameterizedTest(name = "[{index}] {0} {1}: {2}")
    @CsvSource({
            "2027-02-29, 08:00, Informe uma data válida para o compromisso.",
            "05/01/2027, 08:00, Informe uma data válida para o compromisso.",
            ", 08:00, A data do compromisso é obrigatória.",
            "' ', 08:00, A data do compromisso é obrigatória.",
            "2027-01-06, 25:00:00, Informe um horário válido para o compromisso.",
            "2027-01-06, 8h, Informe um horário válido para o compromisso.",
            "2027-01-06, 08:00:00.5, Informe um horário sem frações de segundo.",
            "2027-01-06, , O horário do compromisso é obrigatório.",
            "2027-01-06, ' ', O horário do compromisso é obrigatório.",
            "2027-01-06, 12:00, A agenda está disponível somente no período da manhã."
    })
    void deveRejeitarDataOuHorarioInvalidoPreservandoFormularioEBanco(
            String data,
            String horario,
            String mensagem) throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");

        preencher(null, funcionario, agenda, data, horario);
        assertEquals("input", action.novo());
        assertSomenteErro(mensagem, action);
        assertEquals(data, action.getDataFormulario());
        assertEquals(horario, action.getHorarioFormulario());

        action.clearErrorsAndMessages();
        preencher(id, funcionario, agenda, data, horario);
        assertEquals("input", action.atualizar());
        assertTrue(action.isEdicao());
        assertSomenteErro(mensagem, action);

        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveRejeitarFuncionarioOuAgendaInexistente() throws SQLException {

        long semFuncionario = idDeFuncionarioInexistente();
        long semAgenda = idDeAgendaInexistente();
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");

        preencher(null, semFuncionario, agenda, "2027-01-06", "09:00");
        assertEquals("input", action.novo());
        assertSomenteErro("Funcionário não encontrado.", action);

        action.clearErrorsAndMessages();
        preencher(null, funcionario, semAgenda, "2027-01-06", "09:00");
        assertEquals("input", action.novo());
        assertSomenteErro("Agenda não encontrada.", action);

        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExigirSelecaoDeFuncionarioEAgenda() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setDataFormulario("2027-01-06");
        action.setHorarioFormulario("09:00");

        assertEquals("input", action.novo());
        assertSomenteErro("Informe o código de funcionário.", action);

        action.clearErrorsAndMessages();
        action.getCompromissoVo().setIdFuncionario(String.valueOf(funcionario));
        assertEquals("input", action.novo());
        assertSomenteErro("Informe o código de agenda.", action);

        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveRejeitarCadastroSemDadosDoCompromisso() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setCompromissoVo(null);

        assertEquals("input", action.novo());

        assertSomenteErro("Informe os dados do compromisso.", action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveCarregarDataEHorarioNoFormularioDeEdicao() {

        action.getCompromissoVo().setRowid(String.valueOf(id));

        assertEquals("input", action.editar());

        assertTrue(action.isEdicao());
        assertSemMensagens(action);
        assertEquals("2027-01-05", action.getDataFormulario());
        assertEquals("08:30:15", action.getHorarioFormulario());
        assertEquals(
                String.valueOf(funcionario),
                action.getCompromissoVo().getIdFuncionario()
        );
        assertEquals(
                String.valueOf(agenda),
                action.getCompromissoVo().getIdAgenda()
        );
    }

    @Test
    void devePreservarCompromissoAoSalvarEdicaoSemAlteracoes()
            throws SQLException {

        action.getCompromissoVo().setRowid(String.valueOf(id));
        action.editar();
        CompromissoAction envio = new CompromissoAction();
        envio.setCompromissoVo(action.getCompromissoVo());
        envio.setDataFormulario(action.getDataFormulario());
        envio.setHorarioFormulario(action.getHorarioFormulario());
        simularRequisicao("POST");

        assertEquals("redirect", envio.atualizar());

        assertCompromissoPersistido(id, funcionario, agenda, DIA, HORARIO);
    }

    @Test
    void deveListarCompromissosComErroAoEditarInexistente()
            throws SQLException {

        action.getCompromissoVo().setRowid(String.valueOf(
                idDeCompromissoInexistente(funcionario, agenda)));

        assertEquals("success", action.editar());

        assertFalse(action.isEdicao());
        assertSomenteErro(NAO_ENCONTRADO, action);
        assertTrue(idsListados().contains(id));
    }

    @Test
    void deveExigirCodigoAoEditarCompromissoNulo() {

        action.setCompromissoVo(null);

        assertEquals("success", action.editar());

        assertFalse(action.isEdicao());
        assertSomenteErro(CODIGO_OBRIGATORIO, action);
    }

    @ParameterizedTest
    @CsvSource({
            "atualizarCompromissos, true",
            "novoCompromissos, false"
    })
    void deveReconhecerEdicaoPeloNomeDaActionRequisitada(
            String nomeDaAction,
            boolean edicao) {

        simularNomeDaAction(nomeDaAction);

        assertEquals(edicao, action.isEdicao());
    }

    @Test
    void deveAtualizarCompromissoERedirecionar() throws SQLException {

        long novaAgenda = inserirAgenda(nomeUnico("Tarde"), TARDE);
        simularRequisicao("POST");
        preencher(id, funcionario, novaAgenda, "2027-01-10", "16:00");

        assertEquals("redirect", action.atualizar());

        assertSemMensagens(action);
        assertCompromissoPersistido(
                id, funcionario, novaAgenda,
                LocalDate.of(2027, 1, 10), DEZESSEIS_HORAS);
    }

    @Test
    void deveInformarErroAoAtualizarCompromissoInexistente()
            throws SQLException {

        long inexistente = idDeCompromissoInexistente(funcionario, agenda);
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        preencher(inexistente, funcionario, agenda, "2027-01-06", "09:00");

        assertEquals("input", action.atualizar());

        assertSomenteErro(NAO_ENCONTRADO, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExcluirCompromissoERedirecionar() throws SQLException {

        simularRequisicao("POST");
        action.getCompromissoVo().setRowid(String.valueOf(id));

        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertFalse(existeCompromisso(id));
        assertTrue(existeFuncionario(funcionario));
        assertTrue(existeAgenda(agenda));
    }

    @Test
    void deveListarCompromissosComErroAoExcluirInexistente()
            throws SQLException {

        long inexistente = idDeCompromissoInexistente(funcionario, agenda);
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.getCompromissoVo().setRowid(String.valueOf(inexistente));

        assertEquals("success", action.excluir());

        assertSomenteErro(NAO_ENCONTRADO, action);
        assertTrue(idsListados().contains(id));
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExigirCodigoAoExcluirCompromissoNulo() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setCompromissoVo(null);

        assertEquals("success", action.excluir());

        assertSomenteErro(CODIGO_OBRIGATORIO, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT"})
    void naoDeveAtualizarNemExcluirPorMetodoDiferenteDePost(String metodoHttp)
            throws SQLException {

        simularRequisicao(metodoHttp);
        preencher(id, funcionario, agenda, "2027-01-10", "09:00");

        assertEquals("redirect", action.atualizar());
        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertCompromissoPersistido(id, funcionario, agenda, DIA, HORARIO);
    }

    private long inserirOutroCompromisso() throws SQLException {

        return inserirCompromisso(
                inserirFuncionario(nomeUnico("Maria")),
                inserirAgenda(nomeUnico("Audiometria"), AMBOS),
                DIA.plusDays(1),
                DEZESSEIS_HORAS
        );
    }

    private void preencher(
            Long codigo,
            long idFuncionario,
            long idAgenda,
            String data,
            String horario) {

        CompromissoVo compromisso =
                compromissoVo(codigo, idFuncionario, idAgenda, null, null);

        action.setCompromissoVo(compromisso);
        action.setDataFormulario(data);
        action.setHorarioFormulario(horario);
    }

    private void pesquisar(String opcao, String valor) {

        action.getFiltrar().setOpcoesCombo(opcao);
        action.getFiltrar().setValorBusca(valor);

        assertEquals("success", action.filtrar());
    }

    private void pesquisarPeriodo(String dataInicial, String dataFinal) {

        action.getFiltrar().setDataInicial(dataInicial);
        action.getFiltrar().setDataFinal(dataFinal);

        pesquisar("4", null);
    }

    private List<Long> idsListados() {

        return idsDosCompromissos(action.getCompromissos());
    }
}
