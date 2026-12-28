package br.com.soc.sistema.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.vo.CompromissoVo;

class CompromissoBusinessTest {

    private static final LocalDate DATA = LocalDate.of(2024, 3, 15);
    private static final LocalTime HORARIO = LocalTime.of(8, 0);

    private final CompromissoBusiness business = new CompromissoBusiness();

    static Stream<Arguments> codigosInvalidos() {

        String obrigatorio = "Informe o código de %s.";
        String naoPositivo = "O código de %s deve ser maior que zero.";
        String naoNumerico = "Informe um código numérico válido para %s.";

        return Stream.of(
                Arguments.of(null, obrigatorio),
                Arguments.of("", obrigatorio),
                Arguments.of("   ", obrigatorio),
                Arguments.of("0", naoPositivo),
                Arguments.of("-1", naoPositivo),
                Arguments.of("abc", naoNumerico),
                Arguments.of("1.5", naoNumerico),
                Arguments.of("9223372036854775808", naoNumerico)
        );
    }

    @Test
    void deveRejeitarCompromissoNuloNoCadastroENaAtualizacao() {

        assertErroAoSalvarEAtualizar("Informe os dados do compromisso.", null);
    }

    @Test
    void deveExigirDataNoCadastroENaAtualizacao() {

        assertErroAoSalvarEAtualizar(
                "A data do compromisso é obrigatória.",
                new CompromissoVo("1", "1", "1", null, HORARIO)
        );
    }

    @Test
    void deveExigirHorarioNoCadastroENaAtualizacao() {

        assertErroAoSalvarEAtualizar(
                "O horário do compromisso é obrigatório.",
                new CompromissoVo("1", "1", "1", DATA, null)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarFuncionarioInvalidoNoCadastroENaAtualizacao(
            String codigo,
            String mensagem) {

        assertErroAoSalvarEAtualizar(
                String.format(mensagem, "funcionário"),
                new CompromissoVo("1", codigo, "1", DATA, HORARIO)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarAgendaInvalidaNoCadastroENaAtualizacao(
            String codigo,
            String mensagem) {

        assertErroAoSalvarEAtualizar(
                String.format(mensagem, "agenda"),
                new CompromissoVo("1", "1", codigo, DATA, HORARIO)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoDoCompromissoInvalidoNaAtualizacao(
            String codigo,
            String mensagem) {

        CompromissoVo compromisso =
                new CompromissoVo(codigo, "1", "1", DATA, HORARIO);

        assertErro(
                String.format(mensagem, "compromisso"),
                () -> business.atualizarCompromisso(compromisso)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoDoCompromissoInvalidoNaExclusao(
            String codigo,
            String mensagem) {

        assertErro(
                String.format(mensagem, "compromisso"),
                () -> business.excluirCompromisso(codigo)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoDoCompromissoInvalidoNasBuscas(
            String codigo,
            String mensagem) {

        String esperada = String.format(mensagem, "compromisso");

        assertErro(esperada, () -> business.buscarCompromissoPor(codigo));
        assertErro(esperada, () -> business.filtrarPorCodigo(codigo));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaPesquisaPorFuncionario(
            String codigo,
            String mensagem) {

        assertErro(
                String.format(mensagem, "funcionário"),
                () -> business.filtrarPorFuncionario(codigo)
        );
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaPesquisaPorAgenda(
            String codigo,
            String mensagem) {

        assertErro(
                String.format(mensagem, "agenda"),
                () -> business.filtrarPorAgenda(codigo)
        );
    }

    @Test
    void deveExigirDataInicialNaPesquisaPorPeriodo() {

        assertErro(
                "A data inicial é obrigatória.",
                () -> business.filtrarPorPeriodo(null, DATA)
        );
    }

    @Test
    void deveExigirDataFinalNaPesquisaPorPeriodo() {

        assertErro(
                "A data final é obrigatória.",
                () -> business.filtrarPorPeriodo(DATA, null)
        );
    }

    @Test
    void deveRejeitarDataInicialUmDiaAposADataFinal() {

        assertErro(
                "A data inicial não pode ser superior à data final.",
                () -> business.filtrarPorPeriodo(DATA.plusDays(1), DATA)
        );
    }

    private void assertErroAoSalvarEAtualizar(
            String mensagem,
            CompromissoVo compromisso) {

        assertErro(mensagem, () -> business.salvarCompromisso(compromisso));
        assertErro(mensagem, () -> business.atualizarCompromisso(compromisso));
    }

    private static void assertErro(String mensagem, Executable operacao) {

        BusinessException erro =
                assertThrows(BusinessException.class, operacao);

        assertEquals(mensagem, erro.getMessage());
    }
}
