package br.com.soc.sistema.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;

class OpcoesComboBuscarTest {

    @ParameterizedTest
    @CsvSource({
            "1, ID, ID",
            "2, NOME, NOME"
    })
    void deveIdentificarOpcaoEDescricaoPeloCodigo(
            String codigo,
            OpcoesComboBuscar esperada,
            String descricaoEsperada) {

        OpcoesComboBuscar opcao = OpcoesComboBuscar.buscarPor(codigo);

        assertEquals(esperada, opcao);
        assertEquals(codigo, opcao.getCodigo());
        assertEquals(descricaoEsperada, opcao.getDescricao());
    }

    @ParameterizedTest
    @CsvSource({
            "' 1 ', ID",
            "'2 ', NOME",
            "' 2 ', NOME"
    })
    void deveIgnorarEspacosAoRedorDoCodigo(
            String codigo,
            OpcoesComboBuscar esperada) {

        assertEquals(esperada, OpcoesComboBuscar.buscarPor(codigo));
    }

    @Test
    void deveIgnorarTabulacaoAoRedorDoCodigo() {

        assertEquals(OpcoesComboBuscar.ID, OpcoesComboBuscar.buscarPor("\t1\t"));
        assertEquals(OpcoesComboBuscar.NOME, OpcoesComboBuscar.buscarPor("\t2"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void deveExigirSelecaoDeOpcao(String codigo) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> OpcoesComboBuscar.buscarPor(codigo)
        );

        assertEquals("Selecione uma opção de pesquisa.", erro.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "3", "-1", "abc", "ID", "999", "1 2"})
    void deveRejeitarCodigoInexistente(String codigo) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> OpcoesComboBuscar.buscarPor(codigo)
        );

        assertEquals("Opção de pesquisa inválida.", erro.getMessage());
    }
}
