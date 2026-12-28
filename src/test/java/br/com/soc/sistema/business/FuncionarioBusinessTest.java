package br.com.soc.sistema.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.vo.FuncionarioVo;

class FuncionarioBusinessTest {

    private static final String NOME_OBRIGATORIO =
            "O nome do funcionário é obrigatório.";
    private static final String NOME_LONGO =
            "O nome deve possuir no máximo 255 caracteres.";
    private static final String CODIGO_OBRIGATORIO =
            "O código do funcionário é obrigatório.";

    private final FuncionarioBusiness business = new FuncionarioBusiness();

    static Stream<Arguments> codigosInvalidos() {

        String naoPositivo = "O código do funcionário deve ser maior que zero.";
        String naoNumerico = "Informe um código numérico válido.";

        return Stream.of(
                Arguments.of(null, CODIGO_OBRIGATORIO),
                Arguments.of("", CODIGO_OBRIGATORIO),
                Arguments.of("   ", CODIGO_OBRIGATORIO),
                Arguments.of("0", naoPositivo),
                Arguments.of("-1", naoPositivo),
                Arguments.of("abc", naoNumerico),
                Arguments.of("1.5", naoNumerico),
                Arguments.of("1,5", naoNumerico),
                Arguments.of("9223372036854775808", naoNumerico)
        );
    }

    @Test
    void deveRejeitarFuncionarioNuloNoCadastroENaAtualizacao() {

        assertErro(NOME_OBRIGATORIO, () -> business.salvarFuncionario(null));
        assertErro(NOME_OBRIGATORIO, () -> business.atualizarFuncionario(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void deveExigirNomeNoCadastroENaAtualizacao(String nome) {

        FuncionarioVo funcionario = new FuncionarioVo("1", nome);

        assertErro(NOME_OBRIGATORIO, () -> business.salvarFuncionario(funcionario));
        assertErro(NOME_OBRIGATORIO, () -> business.atualizarFuncionario(funcionario));
    }

    @Test
    void deveRejeitarNomeCom256CaracteresNoCadastroENaAtualizacao() {

        FuncionarioVo funcionario = new FuncionarioVo("1", nomeCom(256));

        assertErro(NOME_LONGO, () -> business.salvarFuncionario(funcionario));
        assertErro(NOME_LONGO, () -> business.atualizarFuncionario(funcionario));
    }

    @Test
    void deveAceitarNomeCom255CaracteresERemoverEspacosExcedentes() {

        String nome = nomeCom(255);
        FuncionarioVo funcionario = new FuncionarioVo(null, "  " + nome + "  ");

        assertErro(CODIGO_OBRIGATORIO, () -> business.atualizarFuncionario(funcionario));

        assertEquals(nome, funcionario.getNome());
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaAtualizacao(String codigo, String mensagem) {

        FuncionarioVo funcionario = new FuncionarioVo(codigo, "João");

        assertErro(mensagem, () -> business.atualizarFuncionario(funcionario));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaExclusao(String codigo, String mensagem) {

        assertErro(mensagem, () -> business.excluirFuncionario(codigo));
    }

    @ParameterizedTest
    @MethodSource("codigosInvalidos")
    void deveRejeitarCodigoInvalidoNaBusca(String codigo, String mensagem) {

        assertErro(mensagem, () -> business.buscarFuncionarioPor(codigo));
    }

    @Test
    void deveExigirOpcaoDePesquisa() {

        FuncionarioFilter semOpcao =
                FuncionarioFilter.builder().setValorBusca("João");

        String mensagem = "Selecione uma opção de pesquisa.";

        assertErro(mensagem, () -> business.filtrarFuncionarios(null));
        assertErro(mensagem, () -> business.filtrarFuncionarios(semOpcao));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveExigirValorNaPesquisaPorIdEPorNome(String valor) {

        FuncionarioFilter porId = FuncionarioFilter.builder()
                .setOpcoesCombo("1")
                .setValorBusca(valor);
        FuncionarioFilter porNome = FuncionarioFilter.builder()
                .setOpcoesCombo("2")
                .setValorBusca(valor);

        String mensagem = "Informe um valor para pesquisa.";

        assertErro(mensagem, () -> business.filtrarFuncionarios(porId));
        assertErro(mensagem, () -> business.filtrarFuncionarios(porNome));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", " 1,5 ", "9223372036854775808"})
    void deveRejeitarCodigoNaoNumericoNaPesquisaPorId(String codigo) {

        assertErro(
                "Informe um código numérico válido.",
                () -> business.filtrarFuncionarios(
                        FuncionarioFilter.builder()
                                .setOpcoesCombo("1")
                                .setValorBusca(codigo))
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", " -10 "})
    void deveRejeitarCodigoMenorOuIgualAZeroNaPesquisaPorId(String codigo) {

        assertErro(
                "O código do funcionário deve ser maior que zero.",
                () -> business.filtrarFuncionarios(
                        FuncionarioFilter.builder()
                                .setOpcoesCombo("1")
                                .setValorBusca(codigo))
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
