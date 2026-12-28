package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.infra.OpcoesComboBuscar;

class PesquisaPorNomeIntegrationTest extends H2TestSupport {

    private static final String[] NOMES = {
            "D'Ávila", "50% meta", "x_z", "xyz", "r\\s"
    };

    @ParameterizedTest(name = "pesquisa [{0}] encontra [{1}]")
    @CsvSource(quoteCharacter = '"', value = {
            "d'ávila, D'Ávila",
            "%, D'Ávila;50% meta;x_z;xyz;r\\s",
            "_, D'Ávila;50% meta;x_z;xyz;r\\s",
            "50% m, 50% meta",
            "5%me, 50% meta",
            "x_z, x_z;xyz",
            "x\\_z, x_z",
            "r\\s, \"\"",
            "r\\\\s, r\\s"
    })
    void deveInterpretarCaracteresEspeciaisComoPadraoLike(
            String pesquisa,
            String esperados) throws SQLException {

        inserirNomes();
        List<String> nomes = Stream.of(esperados.split(";"))
                .filter(nome -> !nome.isEmpty())
                .map(this::nomeUnico)
                .collect(Collectors.toList());

        assertEquals(nomes, pesquisarFuncionarios(pesquisa));
        assertEquals(nomes, pesquisarAgendas(pesquisa));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "'; DROP TABLE funcionario; --",
            "'; DELETE FROM agenda; --",
            "' OR '1'='1",
            "x' UNION SELECT 1, 'x' --"
    })
    void deveTratarInstrucoesSqlComoTexto(String pesquisa)
            throws SQLException {

        inserirNomes();
        List<List<Object>> estadoAnterior = estadoDoBanco();

        assertEquals(0, pesquisarFuncionarios(pesquisa).size());
        assertEquals(0, pesquisarAgendas(pesquisa).size());
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    private void inserirNomes() throws SQLException {

        for (String nome : NOMES) {

            inserirFuncionario(nomeUnico(nome));
            inserirAgenda(nomeUnico(nome), AMBOS);
        }
    }

    private List<String> pesquisarFuncionarios(String pesquisa) {

        return somenteDoTeste(new FuncionarioBusiness()
                .filtrarFuncionarios(FuncionarioFilter.builder()
                        .setOpcoesCombo("2")
                        .setValorBusca(pesquisa))
                .stream()
                .map(funcionario -> funcionario.getNome()));
    }

    private List<String> pesquisarAgendas(String pesquisa) {

        return somenteDoTeste(new AgendaBusiness()
                .filtrarAgendas(OpcoesComboBuscar.NOME, pesquisa)
                .stream()
                .map(agenda -> agenda.getNome()));
    }

    private List<String> somenteDoTeste(Stream<String> nomes) {

        return nomes
                .filter(nome -> nome.endsWith(nomeUnico("")))
                .collect(Collectors.toList());
    }

    private List<List<Object>> estadoDoBanco() throws SQLException {

        List<List<Object>> estado = new ArrayList<>();

        estado.addAll(consultar("SELECT * FROM funcionario ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM agenda ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM compromisso ORDER BY rowid"));

        return estado;
    }
}
