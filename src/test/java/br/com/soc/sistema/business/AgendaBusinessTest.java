package br.com.soc.sistema.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscar;
import br.com.soc.sistema.infra.PeriodoDisponivel;
import br.com.soc.sistema.vo.AgendaVo;

class AgendaBusinessTest {

    private static final String NOME_OBRIGATORIO =
            "O nome da agenda é obrigatório.";
    private static final String NOME_LONGO =
            "O nome deve possuir no máximo 255 caracteres.";
    private static final String CODIGO_OBRIGATORIO =
            "O código da agenda é obrigatório.";
    private static final String PERIODO_OBRIGATORIO =
            "O período disponível é obrigatório.";
    private static final String PERIODO_INVALIDO =
            "Período disponível inválido.";

    private final AgendaBusiness business = new AgendaBusiness();

    static Stream<Arguments> codigosInvalidos() {

        String naoPositivo = "O código da agenda deve ser maior que zero.";
        String naoNumerico = "Informe um código numérico válido.";

        return Stream.of(
                Arguments.of(null, CODIGO_OBRIGATORIO),
                Arguments.of("", CODIGO_OBRIGATORIO),
                Arguments.of("   ", CODIGO_OBRIGATORIO),
                Arguments.of("0", naoPositivo),
                Arguments.of("-1", naoPositivo),
                Arguments.of("abc", naoNumerico),
                Arguments.of("1.5", naoNumerico),
                Arguments.of("9223372036854775808", naoNumerico)
        );
    }

    @Test
    void deveRejeitarAgendaNulaNoCadastroENaAtualizacao() {

        assertErro(NOME_OBRIGATORIO, () -> business.salvarAgenda(null));
        assertErro(NOME_OBRIGATORIO, () -> business.atualizarAgenda(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void deveExigirNomeNoCadastroENaAtualizacao(String nome) {

        AgendaVo agenda = new AgendaVo("1", nome, 1);

        assertErro(NOME_OBRIGATORIO, () -> business.salvarAgenda(agenda));
        assertErro(NOME_OBRIGATORIO, () -> business.atualizarAgenda(agenda));
    }

    @Test
    void deveRejeitarNomeCom256CaracteresNoCadastroENaAtualizacao() {

        AgendaVo agenda = new AgendaVo("1", nomeCom(256), 1);

        assertErro(NOME_LONGO, () -> business.salvarAgenda(agenda));
        assertErro(NOME_LONGO, () -> business.atualizarAgenda(agenda));
    }

    @Test
    void deveAceitarNomeCom255CaracteresERemoverEspacosExcedentes() {

        String nome = nomeCom(255);
        AgendaVo agenda = new AgendaVo(null, "  " + nome + "  ", null);

        assertErro(PERIODO_OBRIGATORIO, () -> business.salvarAgenda(agenda));

        assertEquals(nome, agenda.getNome());
    }

    @Test
    void deveExigirPeriodoDisponivelNoCadastroENaAtualizacao() {

        AgendaVo agenda = new AgendaVo("1", "Exame clínico", null);

        assertErro(PERIODO_OBRIGATORIO, () -> business.salvarAgenda(agenda));
        assertErro(PERIODO_OBRIGATORIO, () -> business.atualizarAgenda(agenda));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 4})
    void deveRejeitarPeriodoInvalidoNoCadastroENaAtualizacao(int periodo) {

        AgendaVo agenda = new AgendaVo("1", "Exame clínico", periodo);

        assertErro(PERIODO_INVALIDO, () -> business.salvarAgenda(agenda));
        assertErro(PERIODO_INVALIDO, () -> business.atualizarAgenda(agenda));
    }

    @ParameterizedTest
    @EnumSource(PeriodoDisponivel.class)
    void deveAceitarTodosOsPeriodosValidosNaAtualizacao(
            PeriodoDisponivel periodo) {

        AgendaVo agenda =
                new AgendaVo(null, "Exame clínico", periodo.getCodigo());

        assertErro(CODIGO_OBRIGATORIO, () -> business.atualizarAgenda(agenda));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaAtualizacao(String codigo, String mensagem) {

        AgendaVo agenda = new AgendaVo(codigo, "Exame clínico", 1);

        assertErro(mensagem, () -> business.atualizarAgenda(agenda));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaExclusao(String codigo, String mensagem) {

        assertErro(mensagem, () -> business.excluirAgenda(codigo));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaBusca(String codigo, String mensagem) {

        assertErro(mensagem, () -> business.buscarAgendaPor(codigo));
    }

    @Test
    void deveExigirOpcaoDePesquisa() {

        assertErro(
                "Selecione uma opção de pesquisa.",
                () -> business.filtrarAgendas(null, "Exame")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveExigirValorEmTodasAsOpcoesDePesquisa(String valor) {

        for (OpcoesComboBuscar opcao : OpcoesComboBuscar.values()) {

            assertErro(
                    "Informe um valor para pesquisa.",
                    () -> business.filtrarAgendas(opcao, valor)
            );
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", " 1,5 ", "9223372036854775808"})
    void deveRejeitarCodigoNaoNumericoNaPesquisaPorId(String codigo) {

        assertErro(
                "Informe um código numérico válido.",
                () -> business.filtrarAgendas(OpcoesComboBuscar.ID, codigo)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", " -10 "})
    void deveRejeitarCodigoMenorOuIgualAZeroNaPesquisaPorId(String codigo) {

        assertErro(
                "O código da agenda deve ser maior que zero.",
                () -> business.filtrarAgendas(OpcoesComboBuscar.ID, codigo)
        );
    }

    private static void assertErro(String mensagem, Executable operacao) {

        BusinessException erro =
                assertThrows(BusinessException.class, operacao);

        assertEquals(mensagem, erro.getMessage());
    }

    private static String nomeCom(int tamanho) {

        return String.join("", Collections.nCopies(tamanho, "a"));
    }
}
