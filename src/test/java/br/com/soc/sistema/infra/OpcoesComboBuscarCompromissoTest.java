package br.com.soc.sistema.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;

class OpcoesComboBuscarCompromissoTest {

    @ParameterizedTest
    @CsvSource({
            "1, ID, Código do compromisso",
            "2, FUNCIONARIO, Código do funcionário",
            "3, AGENDA, Código da agenda",
            "4, PERIODO, Período"
    })
    void deveIdentificarOpcaoEDescricaoPeloCodigo(
            String codigo,
            OpcoesComboBuscarCompromisso esperada,
            String descricaoEsperada) {

        OpcoesComboBuscarCompromisso opcao =
                OpcoesComboBuscarCompromisso.buscarPor(codigo);

        assertEquals(esperada, opcao);
        assertEquals(codigo, opcao.getCodigo());
        assertEquals(descricaoEsperada, opcao.getDescricao());
    }

    @ParameterizedTest
    @CsvSource({
            "' 1', ID",
            "'2 ', FUNCIONARIO",
            "'  4  ', PERIODO"
    })
    void deveIgnorarEspacosAoRedorDoCodigo(
            String codigo,
            OpcoesComboBuscarCompromisso esperada) {

        assertEquals(esperada, OpcoesComboBuscarCompromisso.buscarPor(codigo));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveExigirSelecaoDeOpcao(String codigo) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> OpcoesComboBuscarCompromisso.buscarPor(codigo)
        );

        assertEquals("Selecione uma opção de pesquisa.", erro.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "5", "-1", "abc", "PERIODO"})
    void deveRejeitarCodigoInexistente(String codigo) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> OpcoesComboBuscarCompromisso.buscarPor(codigo)
        );

        assertEquals("Opção de pesquisa inválida.", erro.getMessage());
    }
}
