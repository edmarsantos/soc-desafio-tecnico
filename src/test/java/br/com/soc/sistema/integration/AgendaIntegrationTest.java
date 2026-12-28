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
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.infra.OpcoesComboBuscar;
import br.com.soc.sistema.vo.AgendaVo;

class AgendaIntegrationTest extends H2TestSupport {

    private static final String NAO_ENCONTRADA = "Agenda não encontrada.";

    private final AgendaBusiness business = new AgendaBusiness();

    @ParameterizedTest
    @ValueSource(ints = {MANHA, TARDE, AMBOS})
    void deveCadastrarAgendaComIdGeradoENomeNormalizado(int periodo)
            throws SQLException {

        String nome = nomeUnico("Avaliação Clínica");

        business.salvarAgenda(new AgendaVo(null, "  " + nome + "  ", periodo));

        List<Long> ids = idsDeAgendasComNome(nome);
        assertEquals(1, ids.size());
        assertTrue(ids.get(0) > 0);
        assertAgendaPersistida(ids.get(0), nome, periodo);
    }

    @Test
    void deveBuscarAgendaPorIdExistente() throws SQLException {

        String nome = nomeUnico("Audiometria");
        long id = inserirAgenda(nome, TARDE);

        AgendaVo porCodigo = business.buscarAgendaPor(String.valueOf(id));
        List<AgendaVo> porFiltro =
                business.filtrarAgendas(OpcoesComboBuscar.ID, " " + id + " ");

        assertEquals(String.valueOf(id), porCodigo.getRowid());
        assertEquals(nome, porCodigo.getNome());
        assertEquals(Integer.valueOf(TARDE), porCodigo.getPeriodoDisponivel());
        assertEquals(Collections.singletonList(id), ids(porFiltro));
    }

    @Test
    void naoDeveEncontrarAgendaPorIdInexistente() throws SQLException {

        String id = String.valueOf(idDeAgendaInexistente());

        assertNull(business.buscarAgendaPor(id));
        assertTrue(business.filtrarAgendas(OpcoesComboBuscar.ID, id).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "abc, Informe um código numérico válido.",
            "0, O código da agenda deve ser maior que zero."
    })
    void deveRejeitarCodigoInvalidoNaPesquisaPorId(
            String codigo,
            String mensagem) {

        assertErroDeNegocio(
                mensagem,
                () -> business.filtrarAgendas(OpcoesComboBuscar.ID, codigo)
        );
    }

    @Test
    void deveListarTodasAsAgendasCadastradas() throws SQLException {

        long primeira = inserirAgenda(nomeUnico("Primeira"), MANHA);
        long segunda = inserirAgenda(nomeUnico("Segunda"), TARDE);

        List<Long> ids = ids(business.trazerTodasAsAgendas());

        assertTrue(ids.containsAll(Arrays.asList(primeira, segunda)));
    }

    @Test
    void devePesquisarPorNomeCompletoParcialESemDiferenciarMaiusculas()
            throws SQLException {

        String nome = nomeUnico("Avaliação Clínica");
        long id = inserirAgenda(nome, AMBOS);
        inserirAgenda(nomeUnico("Outra"), AMBOS);

        List<Long> esperado = Collections.singletonList(id);

        assertEquals(esperado, pesquisarPorNome(nome));
        assertEquals(esperado, pesquisarPorNome(nome.substring(10)));
        assertEquals(esperado, pesquisarPorNome(nome.toUpperCase()));
        assertEquals(esperado, pesquisarPorNome(nome.toLowerCase()));
    }

    @Test
    void deveRetornarListaVaziaQuandoNomeNaoTiverCorrespondencia()
            throws SQLException {

        inserirAgenda(nomeUnico("Existente"), AMBOS);

        assertTrue(pesquisarPorNome(nomeUnico("Ausente")).isEmpty());
    }

    @Test
    void deveAtualizarSomenteAAgendaInformadaPreservandoOId()
            throws SQLException {

        String nomeDaOutra = nomeUnico("Outra");
        long id = inserirAgenda(nomeUnico("Antes"), MANHA);
        long outra = inserirAgenda(nomeDaOutra, MANHA);
        String novoNome = nomeUnico("Depois");

        business.atualizarAgenda(
                new AgendaVo(String.valueOf(id), novoNome, TARDE)
        );

        assertAgendaPersistida(id, novoNome, TARDE);
        assertAgendaPersistida(outra, nomeDaOutra, MANHA);
        assertEquals(
                Collections.singletonList(id),
                idsDeAgendasComNome(novoNome)
        );
    }

    @Test
    void deveRejeitarAtualizacaoDeAgendaInexistente() throws SQLException {

        String nome = nomeUnico("Fantasma");
        String id = String.valueOf(idDeAgendaInexistente());

        assertErroDeNegocio(
                NAO_ENCONTRADA,
                () -> business.atualizarAgenda(new AgendaVo(id, nome, MANHA))
        );

        assertTrue(idsDeAgendasComNome(nome).isEmpty());
    }

    @Test
    void deveExcluirSomenteAAgendaInformada() throws SQLException {

        long excluida = inserirAgenda(nomeUnico("Excluída"), AMBOS);
        long mantida = inserirAgenda(nomeUnico("Mantida"), AMBOS);

        business.excluirAgenda(String.valueOf(excluida));

        assertFalse(existeAgenda(excluida));
        assertTrue(existeAgenda(mantida));
    }

    @Test
    void deveRejeitarExclusaoDeAgendaInexistente() throws SQLException {

        long mantida = inserirAgenda(nomeUnico("Mantida"), AMBOS);
        String id = String.valueOf(idDeAgendaInexistente());

        assertErroDeNegocio(NAO_ENCONTRADA, () -> business.excluirAgenda(id));

        assertTrue(existeAgenda(mantida));
    }

    private List<Long> pesquisarPorNome(String nome) {

        return ids(business.filtrarAgendas(OpcoesComboBuscar.NOME, nome));
    }

    private static List<Long> ids(List<AgendaVo> agendas) {

        return agendas.stream()
                .map(agenda -> Long.valueOf(agenda.getRowid()))
                .collect(Collectors.toList());
    }
}
