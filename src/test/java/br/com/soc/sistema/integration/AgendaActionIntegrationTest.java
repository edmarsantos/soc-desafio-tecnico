package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.action.AgendaAction;
import br.com.soc.sistema.vo.AgendaVo;

class AgendaActionIntegrationTest extends ActionTestSupport {

    private static final String CODIGO_OBRIGATORIO =
            "O código da agenda é obrigatório.";
    private static final String NAO_ENCONTRADA = "Agenda não encontrada.";

    private final AgendaAction action = new AgendaAction();

    private String nome;
    private long id;

    @BeforeEach
    void criarAgenda() throws SQLException {

        nome = nomeUnico("Avaliação Clínica");
        id = inserirAgenda(nome, AMBOS);
    }

    @Test
    void deveListarAgendasCadastradas() throws SQLException {

        long outra = inserirAgenda(nomeUnico("Audiometria"), MANHA);

        assertEquals("success", action.todos());

        assertTrue(idsListados().containsAll(Arrays.asList(id, outra)));
        assertSemMensagens(action);
    }

    @Test
    void devePesquisarAgendaPorCodigoOuNome() throws SQLException {

        inserirAgenda(nomeUnico("Audiometria"), MANHA);

        pesquisar("1", String.valueOf(id));
        assertEquals(Collections.singletonList(id), idsListados());

        pesquisar("2", nome.toLowerCase());
        assertEquals(Collections.singletonList(id), idsListados());
        assertSemMensagens(action);
    }

    @Test
    void deveAvisarQuandoPesquisaNaoEncontrarAgenda() throws SQLException {

        pesquisar("1", String.valueOf(idDeAgendaInexistente()));

        assertTrue(action.getAgendas().isEmpty());
        assertSomenteAviso("Nenhuma agenda encontrada.", action);
    }

    @ParameterizedTest
    @CsvSource({
            ", 1, Selecione uma opção de pesquisa.",
            "999, 1, Opção de pesquisa inválida.",
            "1, , Informe um valor para pesquisa.",
            "2, ' ', Informe um valor para pesquisa.",
            "1, abc, Informe um código numérico válido.",
            "1, 0, O código da agenda deve ser maior que zero."
    })
    void deveInformarErroDePesquisaInvalida(
            String opcao,
            String valor,
            String mensagem) {

        pesquisar(opcao, valor);

        assertTrue(action.getAgendas().isEmpty());
        assertSomenteErro(mensagem, action);
    }

    @Test
    void deveInformarErroQuandoFiltroDePesquisaForNulo() {

        action.setFiltrar(null);

        assertEquals("success", action.filtrar());

        assertSomenteErro("Selecione uma opção de pesquisa.", action);
    }

    @Test
    void deveAbrirFormularioDeCadastroSemGravar() throws SQLException {

        String novoNome = nomeUnico("Nova");
        simularRequisicao("GET");
        action.setAgendaVo(new AgendaVo(null, novoNome, MANHA));

        assertEquals("input", action.novo());

        assertFalse(action.isEdicao());
        assertSemMensagens(action);
        assertTrue(idsDeAgendasComNome(novoNome).isEmpty());
    }

    @Test
    void deveDescreverOsPeriodosDisponiveisNoFormulario() {

        Map<Integer, String> esperado = new HashMap<>();
        esperado.put(1, "Manhã");
        esperado.put(2, "Tarde");
        esperado.put(3, "Ambos");

        assertEquals(esperado, action.getDescricoesPeriodos());
    }

    @Test
    void deveCadastrarAgendaERedirecionar() throws SQLException {

        String novoNome = nomeUnico("Nova");
        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(null, novoNome, TARDE));

        assertEquals("redirect", action.novo());

        assertSemMensagens(action);
        List<Long> ids = idsDeAgendasComNome(novoNome);
        assertEquals(1, ids.size());
        assertAgendaPersistida(ids.get(0), novoNome, TARDE);
    }

    @ParameterizedTest
    @CsvSource({
            "' ', 1, O nome da agenda é obrigatório.",
            "Nova, , O período disponível é obrigatório.",
            "Nova, 4, Período disponível inválido."
    })
    void deveVoltarAoFormularioQuandoCadastroForInvalido(
            String nomeInformado,
            Integer periodo,
            String mensagem) throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(null, nomeInformado, periodo));

        assertEquals("input", action.novo());

        assertSomenteErro(mensagem, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveCarregarAgendaExistenteParaEdicao() {

        action.setAgendaVo(new AgendaVo(String.valueOf(id), null, null));

        assertEquals("input", action.editar());

        assertTrue(action.isEdicao());
        assertSemMensagens(action);
        assertEquals(String.valueOf(id), action.getAgendaVo().getRowid());
        assertEquals(nome, action.getAgendaVo().getNome());
        assertEquals(
                Integer.valueOf(AMBOS),
                action.getAgendaVo().getPeriodoDisponivel()
        );
    }

    @Test
    void deveListarAgendasComErroAoEditarInexistente() throws SQLException {

        action.setAgendaVo(new AgendaVo(
                String.valueOf(idDeAgendaInexistente()), null, null));

        assertEquals("success", action.editar());

        assertFalse(action.isEdicao());
        assertSomenteErro(NAO_ENCONTRADA, action);
        assertTrue(idsListados().contains(id));
    }

    @Test
    void deveExigirCodigoAoEditarAgendaNula() {

        action.setAgendaVo(null);

        assertEquals("success", action.editar());

        assertFalse(action.isEdicao());
        assertSomenteErro(CODIGO_OBRIGATORIO, action);
    }

    @ParameterizedTest
    @CsvSource({
            "atualizarAgendas, true",
            "novoAgendas, false"
    })
    void deveReconhecerEdicaoPeloNomeDaActionRequisitada(
            String nomeDaAction,
            boolean edicao) {

        simularNomeDaAction(nomeDaAction);

        assertEquals(edicao, action.isEdicao());
    }

    @Test
    void deveAtualizarAgendaERedirecionar() throws SQLException {

        String novoNome = nomeUnico("Alterada");
        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(String.valueOf(id), novoNome, MANHA));

        assertEquals("redirect", action.atualizar());

        assertSemMensagens(action);
        assertAgendaPersistida(id, novoNome, MANHA);
    }

    @Test
    void deveManterEdicaoQuandoAtualizacaoForInvalida() throws SQLException {

        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(String.valueOf(id), " ", MANHA));

        assertEquals("input", action.atualizar());

        assertTrue(action.isEdicao());
        assertSomenteErro("O nome da agenda é obrigatório.", action);
        assertAgendaPersistida(id, nome, AMBOS);
    }

    @Test
    void deveBloquearPeriodoIncompativelComCompromissos()
            throws SQLException {

        inserirCompromissoVinculado();
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(
                String.valueOf(id), nomeUnico("Alterada"), TARDE));

        assertEquals("input", action.atualizar());

        assertTrue(action.isEdicao());
        assertSomenteErro(
                "Não é possível alterar o período da agenda, "
                        + "pois existem compromissos incompatíveis "
                        + "com a nova disponibilidade.",
                action
        );
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExcluirAgendaSemCompromissosERedirecionar()
            throws SQLException {

        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(String.valueOf(id), null, null));

        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertFalse(existeAgenda(id));
    }

    @Test
    void deveBloquearExclusaoDeAgendaComCompromissos() throws SQLException {

        inserirCompromissoVinculado();
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setAgendaVo(new AgendaVo(String.valueOf(id), null, null));

        assertEquals("success", action.excluir());

        assertSomenteErro(
                "Não é possível excluir a agenda, "
                        + "pois existem compromissos vinculados.",
                action
        );
        assertTrue(idsListados().contains(id));
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExigirCodigoAoExcluirAgendaNula() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setAgendaVo(null);

        assertEquals("success", action.excluir());

        assertSomenteErro(CODIGO_OBRIGATORIO, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT"})
    void naoDeveAtualizarNemExcluirPorMetodoDiferenteDePost(String metodoHttp)
            throws SQLException {

        simularRequisicao(metodoHttp);
        action.setAgendaVo(new AgendaVo(
                String.valueOf(id), nomeUnico("Alterada"), MANHA));

        assertEquals("redirect", action.atualizar());
        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertAgendaPersistida(id, nome, AMBOS);
    }

    private void inserirCompromissoVinculado() throws SQLException {

        inserirCompromisso(
                inserirFuncionario(nomeUnico("João")), id, DATA, OITO_HORAS);
    }

    private void pesquisar(String opcao, String valor) {

        action.getFiltrar().setOpcoesCombo(opcao);
        action.getFiltrar().setValorBusca(valor);

        assertEquals("success", action.filtrar());
    }

    private List<Long> idsListados() {

        return action.getAgendas().stream()
                .map(agenda -> Long.valueOf(agenda.getRowid()))
                .collect(Collectors.toList());
    }
}
