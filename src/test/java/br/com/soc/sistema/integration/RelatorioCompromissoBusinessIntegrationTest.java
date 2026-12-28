package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.CompromissoBusiness;
import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.business.RelatorioCompromissoBusiness;
import br.com.soc.sistema.filter.CompromissoFilter;
import br.com.soc.sistema.vo.AgendaVo;
import br.com.soc.sistema.vo.FuncionarioVo;

class RelatorioCompromissoBusinessIntegrationTest
        extends RelatorioCompromissoTestSupport {

    private final RelatorioCompromissoBusiness relatorio =
            new RelatorioCompromissoBusiness();
    private final CompromissoBusiness compromissoBusiness =
            new CompromissoBusiness();

    @Test
    void deveRetornarSomenteCompromissosDoPeriodoOrdenadosECompletos()
            throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();

        List<List<Object>> linhas = gerar(INICIO, FIM);

        assertEquals(linhasDoPeriodo(), linhas);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @Test
    void deveRetornarSomenteODiaQuandoAsDatasForemIguais() {

        assertEquals(Arrays.asList(linhaB(), linhaC()), gerar(INICIO, INICIO));
    }

    @Test
    void deveRetornarListaVaziaParaPeriodoSemCompromissos() {

        assertTrue(gerar(INICIO_SEM_REGISTROS, FIM_SEM_REGISTROS).isEmpty());
    }

    @Test
    void deveDesempatarPeloCodigoQuandoDataEHorarioForemIguais()
            throws SQLException {

        long primeiro = inserir(jose, integral, "2027-03-10", "10:00:00");
        long segundo = inserir(joao, manha, "2027-03-10", "10:00:00");

        assertEquals(
                Arrays.asList(
                        linha(primeiro, jose, nomeJose, integral, nomeIntegral,
                                "2027-03-10", "10:00:00"),
                        linha(segundo, joao, nomeJoao, manha, nomeManha,
                                "2027-03-10", "10:00:00")
                ),
                gerar("2027-03-10", "2027-03-10")
        );
    }

    @Test
    void deveIncluirCompromissoCadastradoAposAPrimeiraConsulta()
            throws SQLException {

        long agenda = inserirAgenda(nomeUnico("Nova"), AMBOS);
        assertEquals(linhasDoPeriodo(), gerar(INICIO, FIM));

        compromissoBusiness.salvarCompromisso(compromissoVo(
                null, maria, agenda,
                LocalDate.of(2027, 1, 6), LocalTime.of(9, 0)));

        long id = idsDeCompromissosDaAgenda(agenda).get(0);
        assertEquals(
                Arrays.asList(
                        linhaB(),
                        linhaC(),
                        linha(id, maria, nomeMaria, agenda, nomeUnico("Nova"),
                                "2027-01-06", "09:00:00"),
                        linhaD(),
                        linhaE(),
                        linhaF()
                ),
                gerar(INICIO, FIM)
        );
    }

    @Test
    void deveMoverCompromissoDePeriodoAposAlteracaoDaData() {

        assertTrue(gerar(INICIO, FIM).contains(linhaD()));

        compromissoBusiness.atualizarCompromisso(compromissoVo(
                registroD, jose, integral,
                LocalDate.of(2027, 2, 10), LocalTime.of(10, 0)));

        assertEquals(
                Arrays.asList(linhaB(), linhaC(), linhaE(), linhaF()),
                gerar(INICIO, FIM)
        );
        assertEquals(
                Collections.singletonList(linha(
                        registroD, jose, nomeJose, integral, nomeIntegral,
                        "2027-02-10", "10:00:00")),
                gerar(INICIO_SEM_REGISTROS, FIM_SEM_REGISTROS)
        );
    }

    @Test
    void deveReordenarRelatorioAposAlteracaoDoHorario() {

        compromissoBusiness.atualizarCompromisso(compromissoVo(
                registroE, joao, integral,
                LocalDate.of(2027, 1, 7), LocalTime.of(17, 30, 15)));

        assertEquals(
                Arrays.asList(
                        linhaF(),
                        linha(registroE, joao, nomeJoao, integral, nomeIntegral,
                                "2027-01-07", "17:30:15")
                ),
                gerar(FIM, FIM)
        );
    }

    @Test
    void deveApresentarNovoNomeDoFuncionario() {

        String novoNome = nomeUnico("José Araújo");

        new FuncionarioBusiness().atualizarFuncionario(
                new FuncionarioVo(String.valueOf(jose), novoNome));

        assertEquals(
                Collections.singletonList(linha(
                        registroD, jose, novoNome, integral, nomeIntegral,
                        "2027-01-06", "10:00:00")),
                gerar("2027-01-06", "2027-01-06")
        );
    }

    @Test
    void deveApresentarNovoNomeDaAgenda() {

        String novoNome = nomeUnico("Avaliação Periódica");

        new AgendaBusiness().atualizarAgenda(
                new AgendaVo(String.valueOf(integral), novoNome, AMBOS));

        assertEquals(
                Collections.singletonList(linha(
                        registroD, jose, nomeJose, integral, novoNome,
                        "2027-01-06", "10:00:00")),
                gerar("2027-01-06", "2027-01-06")
        );
    }

    @Test
    void naoDeveApresentarCompromissoExcluido() {

        assertTrue(gerar(INICIO, FIM).contains(linhaC()));

        compromissoBusiness.excluirCompromisso(String.valueOf(registroC));

        assertEquals(
                Arrays.asList(linhaB(), linhaD(), linhaE(), linhaF()),
                gerar(INICIO, FIM)
        );
    }

    @Test
    void deveRemoverSomenteCompromissosDoFuncionarioExcluido() {

        assertEquals(linhasDoPeriodo(), gerar(INICIO, FIM));

        new FuncionarioBusiness().excluirFuncionario(String.valueOf(joao));

        assertEquals(
                Arrays.asList(linhaC(), linhaD(), linhaF()),
                gerar(INICIO, FIM)
        );
    }

    private List<List<Object>> gerar(String dataInicial, String dataFinal) {

        CompromissoFilter filtro = new CompromissoFilter();
        filtro.setDataInicial(dataInicial);
        filtro.setDataFinal(dataFinal);

        return linhasDoModelo(relatorio.gerarRelatorio(filtro));
    }
}
