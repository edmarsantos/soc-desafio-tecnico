package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.soap.WebServiceFuncionarios;
import br.com.soc.sistema.soap.WebServiceFuncionariosImpl;
import br.com.soc.sistema.vo.FuncionarioVo;

class WebServiceFuncionariosIntegrationTest extends H2TestSupport {

    private static final String NAO_ENCONTRADO = "Funcionário não encontrado.";

    private final WebServiceFuncionarios webService =
            new WebServiceFuncionariosImpl();
    private final FuncionarioBusiness business = new FuncionarioBusiness();

    @Test
    void deveRetornarOFuncionarioCorrespondenteACadaCodigo()
            throws SQLException {

        String nomeJoao = nomeUnico("João Conceição");
        String nomeMaria = nomeUnico("Maria");
        long joao = inserirFuncionario(nomeJoao);
        long maria = inserirFuncionario(nomeMaria);

        assertEquals(resposta(joao, nomeJoao), consultar(joao));
        assertEquals(resposta(maria, nomeMaria), consultar(maria));
    }

    @ParameterizedTest(name = "formato \"{0}\"")
    @ValueSource(strings = {"%d", "  %d  ", "\t%d", "000%d"})
    void deveNormalizarOCodigoInformado(String formato) throws SQLException {

        String nome = nomeUnico("José");
        long id = inserirFuncionario(nome);

        assertEquals(
                resposta(id, nome),
                webService.buscarFuncionario(String.format(formato, id))
        );
    }

    @Test
    void deveInformarQuandoFuncionarioNaoExistir() throws SQLException {

        assertEquals(NAO_ENCONTRADO, consultar(idDeFuncionarioInexistente()));
    }

    @Test
    void deveAceitarOMaiorCodigoPossivelComoInexistente() throws SQLException {

        assertFalse(existeFuncionario(Long.MAX_VALUE));

        assertEquals(NAO_ENCONTRADO, consultar(Long.MAX_VALUE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void deveExigirCodigo(String codigo) throws SQLException {

        assertCodigoRejeitado("O código do funcionário é obrigatório.", codigo);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",
            "1.5",
            "1,5",
            "12abc",
            "1e3",
            "9223372036854775808",
            "-9223372036854775809"
    })
    void deveRejeitarCodigoNaoNumericoOuForaDoLimite(String codigo)
            throws SQLException {

        assertCodigoRejeitado("Informe um código numérico válido.", codigo);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-10"})
    void deveRejeitarCodigoMenorOuIgualAZero(String codigo)
            throws SQLException {

        assertCodigoRejeitado(
                "O código do funcionário deve ser maior que zero.", codigo);
    }

    @Test
    void consultasRepetidasNaoDevemAlterarOBanco() throws SQLException {

        String nome = nomeUnico("João");
        long existente = inserirFuncionario(nome);
        long inexistente = idDeFuncionarioInexistente();
        inserirCompromisso(
                existente,
                inserirAgenda(nomeUnico("Agenda"), AMBOS),
                DATA,
                OITO_HORAS
        );
        List<List<Object>> estadoAnterior = estadoDoBanco();

        for (int i = 0; i < 3; i++) {

            assertEquals(resposta(existente, nome), consultar(existente));
            assertEquals(NAO_ENCONTRADO, consultar(inexistente));
        }

        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveRefletirCadastroAtualizacaoEExclusaoNaMesmaInstancia()
            throws SQLException {

        String nome = nomeUnico("Conceição");
        String novoNome = nomeUnico("Araújo");
        assertTrue(idsDeFuncionariosComNome(nome).isEmpty());

        business.salvarFuncionario(new FuncionarioVo(null, nome));
        List<Long> ids = idsDeFuncionariosComNome(nome);
        assertEquals(1, ids.size());
        long id = ids.get(0);
        assertEquals(resposta(id, nome), consultar(id));

        business.atualizarFuncionario(
                new FuncionarioVo(String.valueOf(id), novoNome));
        assertEquals(resposta(id, novoNome), consultar(id));

        business.excluirFuncionario(String.valueOf(id));
        assertEquals(NAO_ENCONTRADO, consultar(id));
        assertFalse(existeFuncionario(id));
    }

    @Test
    void deveEncontrarNaMesmaInstanciaFuncionarioAntesInexistente()
            throws SQLException {

        String nome = nomeUnico("Recriado");
        long id = idDeFuncionarioInexistente();
        assertEquals(NAO_ENCONTRADO, consultar(id));

        executar(
                "INSERT INTO funcionario (rowid, nm_funcionario) VALUES (?, ?)",
                id,
                nome
        );

        assertEquals(resposta(id, nome), consultar(id));
    }

    @Test
    void deveRefletirExclusaoEmCascataPreservandoAAgenda()
            throws SQLException {

        String nome = nomeUnico("João");
        long funcionario = inserirFuncionario(nome);
        long agenda = inserirAgenda(nomeUnico("Agenda"), AMBOS);
        long compromisso =
                inserirCompromisso(funcionario, agenda, DATA, OITO_HORAS);
        assertEquals(resposta(funcionario, nome), consultar(funcionario));

        business.excluirFuncionario(String.valueOf(funcionario));

        assertEquals(NAO_ENCONTRADO, consultar(funcionario));
        assertFalse(existeCompromisso(compromisso));
        assertTrue(existeAgenda(agenda));
    }

    private void assertCodigoRejeitado(String mensagem, String codigo)
            throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();

        assertErroDeNegocio(mensagem, () -> webService.buscarFuncionario(codigo));

        assertEquals(estadoAnterior, estadoDoBanco());
    }

    private String consultar(long id) {

        return webService.buscarFuncionario(String.valueOf(id));
    }

    private List<List<Object>> estadoDoBanco() throws SQLException {

        List<List<Object>> estado = new ArrayList<>();

        estado.addAll(consultar("SELECT * FROM funcionario ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM agenda ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM compromisso ORDER BY rowid"));

        return estado;
    }

    private static String resposta(long id, String nome) {

        return "FuncionarioVo [rowid=" + id + ", nome=" + nome + "]";
    }
}
