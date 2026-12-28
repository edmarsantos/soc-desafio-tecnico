package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.vo.FuncionarioVo;

class FuncionarioIntegrationTest extends H2TestSupport {

    private static final String NAO_ENCONTRADO = "Funcionário não encontrado.";

    private final FuncionarioBusiness business = new FuncionarioBusiness();

    @Test
    void deveCadastrarFuncionarioComIdGeradoERemoverEspacosExcedentes()
            throws SQLException {

        String nome = nomeUnico("João Conceição");

        business.salvarFuncionario(new FuncionarioVo(null, "  " + nome + "  "));

        List<Long> ids = idsDeFuncionariosComNome(nome);
        assertEquals(1, ids.size());
        assertTrue(ids.get(0) > 0);
    }

    @Test
    void deveCadastrarNomeComExatamente255Caracteres() throws SQLException {

        String prefixo = nomeUnico("Limite");
        String nome = prefixo + String.join(
                "", Collections.nCopies(255 - prefixo.length(), "x")
        );

        business.salvarFuncionario(new FuncionarioVo(null, nome));

        assertEquals(255, nome.length());
        assertEquals(1, idsDeFuncionariosComNome(nome).size());
    }

    @Test
    void deveBuscarFuncionarioPorIdExistente() throws SQLException {

        String nome = nomeUnico("Maria");
        long id = inserirFuncionario(nome);

        FuncionarioVo porCodigo = business.buscarFuncionarioPor(String.valueOf(id));
        List<FuncionarioVo> porFiltro = pesquisar("1", " " + id + " ");

        assertEquals(String.valueOf(id), porCodigo.getRowid());
        assertEquals(nome, porCodigo.getNome());
        assertEquals(Collections.singletonList(id), ids(porFiltro));
    }

    @Test
    void naoDeveEncontrarFuncionarioPorIdInexistente() throws SQLException {

        String id = String.valueOf(idDeFuncionarioInexistente());

        assertNull(business.buscarFuncionarioPor(id));
        assertTrue(pesquisar("1", id).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "abc, Informe um código numérico válido.",
            "0, O código do funcionário deve ser maior que zero."
    })
    void deveRejeitarCodigoInvalidoNaPesquisaPorId(
            String codigo,
            String mensagem) {

        assertErroDeNegocio(mensagem, () -> pesquisar("1", codigo));
    }

    @Test
    void deveListarTodosOsFuncionariosCadastrados() throws SQLException {

        long primeiro = inserirFuncionario(nomeUnico("Ana"));
        long segundo = inserirFuncionario(nomeUnico("Bruno"));

        List<Long> ids = ids(business.trazerTodosOsFuncionarios());

        assertTrue(ids.containsAll(Arrays.asList(primeiro, segundo)));
    }

    @Test
    void devePesquisarPorNomeCompletoParcialESemDiferenciarMaiusculas()
            throws SQLException {

        String nome = nomeUnico("José Conceição");
        long id = inserirFuncionario(nome);
        inserirFuncionario(nomeUnico("Outro"));

        List<Long> esperado = Collections.singletonList(id);

        assertEquals(esperado, ids(pesquisar("2", nome)));
        assertEquals(esperado, ids(pesquisar("2", nome.substring(5))));
        assertEquals(esperado, ids(pesquisar("2", nome.toUpperCase())));
        assertEquals(esperado, ids(pesquisar("2", nome.toLowerCase())));
    }

    @Test
    void deveRetornarListaVaziaQuandoNomeNaoTiverCorrespondencia()
            throws SQLException {

        inserirFuncionario(nomeUnico("Existente"));

        assertTrue(pesquisar("2", nomeUnico("Ausente")).isEmpty());
    }

    @Test
    void deveAtualizarSomenteOFuncionarioInformadoPreservandoOId()
            throws SQLException {

        String nomeDoOutro = nomeUnico("Outro");
        long id = inserirFuncionario(nomeUnico("Antes"));
        long outro = inserirFuncionario(nomeDoOutro);
        String novoNome = nomeUnico("Depois");

        business.atualizarFuncionario(
                new FuncionarioVo(String.valueOf(id), novoNome)
        );

        assertFuncionarioPersistido(id, novoNome);
        assertFuncionarioPersistido(outro, nomeDoOutro);
        assertEquals(
                Collections.singletonList(id),
                idsDeFuncionariosComNome(novoNome)
        );
    }

    @Test
    void deveRejeitarAtualizacaoDeFuncionarioInexistente() throws SQLException {

        String nome = nomeUnico("Fantasma");
        String id = String.valueOf(idDeFuncionarioInexistente());

        assertErroDeNegocio(
                NAO_ENCONTRADO,
                () -> business.atualizarFuncionario(new FuncionarioVo(id, nome))
        );

        assertTrue(idsDeFuncionariosComNome(nome).isEmpty());
    }

    @Test
    void deveExcluirSomenteOFuncionarioInformado() throws SQLException {

        long excluido = inserirFuncionario(nomeUnico("Excluído"));
        long mantido = inserirFuncionario(nomeUnico("Mantido"));

        business.excluirFuncionario(String.valueOf(excluido));

        assertFalse(existeFuncionario(excluido));
        assertTrue(existeFuncionario(mantido));
    }

    @Test
    void deveRejeitarExclusaoDeFuncionarioInexistente() throws SQLException {

        long mantido = inserirFuncionario(nomeUnico("Mantido"));
        String id = String.valueOf(idDeFuncionarioInexistente());

        assertErroDeNegocio(
                NAO_ENCONTRADO,
                () -> business.excluirFuncionario(id)
        );

        assertTrue(existeFuncionario(mantido));
    }

    private List<FuncionarioVo> pesquisar(String opcao, String valor) {

        return business.filtrarFuncionarios(
                FuncionarioFilter.builder()
                        .setOpcoesCombo(opcao)
                        .setValorBusca(valor)
        );
    }

    private static List<Long> ids(List<FuncionarioVo> funcionarios) {

        return funcionarios.stream()
                .map(funcionario -> Long.valueOf(funcionario.getRowid()))
                .collect(Collectors.toList());
    }
}
