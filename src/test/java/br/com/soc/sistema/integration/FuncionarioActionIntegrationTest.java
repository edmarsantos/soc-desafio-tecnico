package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.action.FuncionarioAction;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.vo.FuncionarioVo;

class FuncionarioActionIntegrationTest extends ActionTestSupport {

    private static final String CODIGO_OBRIGATORIO =
            "O código do funcionário é obrigatório.";
    private static final String NAO_ENCONTRADO = "Funcionário não encontrado.";

    private final FuncionarioAction action = new FuncionarioAction();

    private String nome;
    private long id;

    @BeforeEach
    void criarFuncionario() throws SQLException {

        nome = nomeUnico("João Conceição");
        id = inserirFuncionario(nome);
    }

    @Test
    void deveCarregarFuncionarioExistenteParaEdicao() throws SQLException {

        action.setFuncionarioVo(new FuncionarioVo(String.valueOf(id), null));

        assertEquals("input", action.editar());

        assertTrue(action.isEdicao());
        assertFalse(action.hasActionErrors());
        assertEquals(String.valueOf(id), action.getFuncionarioVo().getRowid());
        assertEquals(nome, action.getFuncionarioVo().getNome());
        assertFuncionarioPersistido(id, nome);
    }

    @Test
    void deveTratarFuncionarioNuloComoCodigoNaoInformado()
            throws SQLException {

        action.setFuncionarioVo(null);

        assertEdicaoRejeitada(CODIGO_OBRIGATORIO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void deveExigirCodigoParaEdicao(String codigo) throws SQLException {

        action.setFuncionarioVo(new FuncionarioVo(codigo, null));

        assertEdicaoRejeitada(CODIGO_OBRIGATORIO);
    }

    @ParameterizedTest
    @CsvSource({
            "abc, Informe um código numérico válido.",
            "1.5, Informe um código numérico válido.",
            "0, O código do funcionário deve ser maior que zero.",
            "-1, O código do funcionário deve ser maior que zero."
    })
    void deveRejeitarCodigoInvalidoParaEdicao(String codigo, String mensagem)
            throws SQLException {

        action.setFuncionarioVo(new FuncionarioVo(codigo, null));

        assertEdicaoRejeitada(mensagem);
    }

    @Test
    void deveTratarNovaEdicaoAposFuncionarioInexistente() throws SQLException {

        action.setFuncionarioVo(new FuncionarioVo(
                String.valueOf(idDeFuncionarioInexistente()), null));

        assertEdicaoRejeitada(NAO_ENCONTRADO);
        assertNull(action.getFuncionarioVo());

        assertEdicaoRejeitada(NAO_ENCONTRADO, CODIGO_OBRIGATORIO);
    }

    @Test
    void deveListarFuncionariosCadastrados() throws SQLException {

        long outro = inserirFuncionario(nomeUnico("Maria"));

        assertEquals("success", action.todos());

        assertTrue(idsListados().containsAll(Arrays.asList(id, outro)));
        assertSemMensagens(action);
    }

    @Test
    void devePesquisarFuncionarioPorCodigoOuNome() throws SQLException {

        inserirFuncionario(nomeUnico("Maria"));

        pesquisar("1", String.valueOf(id));
        assertEquals(Collections.singletonList(id), idsListados());

        pesquisar("2", nome.toLowerCase());
        assertEquals(Collections.singletonList(id), idsListados());
        assertSemMensagens(action);
    }

    @Test
    void deveAvisarQuandoPesquisaNaoEncontrarFuncionario()
            throws SQLException {

        pesquisar("1", String.valueOf(idDeFuncionarioInexistente()));

        assertTrue(action.getFuncionarios().isEmpty());
        assertSomenteAviso("Nenhum funcionário encontrado.", action);
    }

    @ParameterizedTest
    @CsvSource({
            ", 1, Selecione uma opção de pesquisa.",
            "1, , Informe um valor para pesquisa.",
            "2, ' ', Informe um valor para pesquisa.",
            "1, abc, Informe um código numérico válido.",
            "1, 0, O código do funcionário deve ser maior que zero."
    })
    void deveInformarErroDePesquisaInvalida(
            String opcao,
            String valor,
            String mensagem) {

        pesquisar(opcao, valor);

        assertTrue(action.getFuncionarios().isEmpty());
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

        String novoNome = nomeUnico("Novo");
        simularRequisicao("GET");
        action.setFuncionarioVo(new FuncionarioVo(null, novoNome));

        assertEquals("input", action.novo());

        assertSemMensagens(action);
        assertTrue(idsDeFuncionariosComNome(novoNome).isEmpty());
    }

    @Test
    void deveCadastrarFuncionarioERedirecionar() throws SQLException {

        String novoNome = nomeUnico("Novo");
        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(null, novoNome));

        assertEquals("redirect", action.novo());

        assertSemMensagens(action);
        assertEquals(1, idsDeFuncionariosComNome(novoNome).size());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void deveVoltarAoFormularioQuandoCadastroForInvalido(String nomeInvalido)
            throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(null, nomeInvalido));

        assertEquals("input", action.novo());

        assertSomenteErro("O nome do funcionário é obrigatório.", action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveAtualizarFuncionarioERedirecionar() throws SQLException {

        String novoNome = nomeUnico("Alterado");
        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(String.valueOf(id), novoNome));

        assertEquals("redirect", action.atualizar());

        assertSemMensagens(action);
        assertFuncionarioPersistido(id, novoNome);
    }

    @Test
    void deveManterEdicaoQuandoAtualizacaoForInvalida() throws SQLException {

        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(String.valueOf(id), " "));

        assertEquals("input", action.atualizar());

        assertTrue(action.isEdicao());
        assertSomenteErro("O nome do funcionário é obrigatório.", action);
        assertFuncionarioPersistido(id, nome);
    }

    @Test
    void deveInformarErroAoAtualizarFuncionarioInexistente()
            throws SQLException {

        String inexistente = String.valueOf(idDeFuncionarioInexistente());
        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setFuncionarioVo(
                new FuncionarioVo(inexistente, nomeUnico("Alterado")));

        assertEquals("input", action.atualizar());

        assertSomenteErro(NAO_ENCONTRADO, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveExcluirFuncionarioERedirecionar() throws SQLException {

        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(String.valueOf(id), null));

        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertFalse(existeFuncionario(id));
    }

    @Test
    void deveListarFuncionariosComErroAoExcluirInexistente()
            throws SQLException {

        String inexistente = String.valueOf(idDeFuncionarioInexistente());
        simularRequisicao("POST");
        action.setFuncionarioVo(new FuncionarioVo(inexistente, null));

        assertEquals("success", action.excluir());

        assertSomenteErro(NAO_ENCONTRADO, action);
        assertTrue(idsListados().contains(id));
        assertTrue(existeFuncionario(id));
    }

    @Test
    void deveExigirCodigoAoExcluirFuncionarioNulo() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        simularRequisicao("POST");
        action.setFuncionarioVo(null);

        assertEquals("success", action.excluir());

        assertSomenteErro(CODIGO_OBRIGATORIO, action);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT"})
    void naoDeveAtualizarNemExcluirPorMetodoDiferenteDePost(String metodoHttp)
            throws SQLException {

        simularRequisicao(metodoHttp);
        action.setFuncionarioVo(
                new FuncionarioVo(String.valueOf(id), nomeUnico("Alterado")));

        assertEquals("redirect", action.atualizar());
        assertEquals("redirect", action.excluir());

        assertSemMensagens(action);
        assertFuncionarioPersistido(id, nome);
    }

    private void pesquisar(String opcao, String valor) {

        action.setFiltrar(FuncionarioFilter.builder()
                .setOpcoesCombo(opcao)
                .setValorBusca(valor));

        assertEquals("success", action.filtrar());
    }

    private List<Long> idsListados() {

        return action.getFuncionarios().stream()
                .map(funcionario -> Long.valueOf(funcionario.getRowid()))
                .collect(Collectors.toList());
    }

    private void assertEdicaoRejeitada(String... mensagens)
            throws SQLException {

        assertEquals("success", action.editar());

        assertFalse(action.isEdicao());
        assertEquals(
                Arrays.asList(mensagens),
                new ArrayList<>(action.getActionErrors())
        );
        assertTrue(action.getFuncionarios().stream().anyMatch(
                funcionario -> String.valueOf(id).equals(funcionario.getRowid())));
        assertEquals(
                Collections.singletonList(id),
                idsDeFuncionariosComNome(nome)
        );
    }
}
