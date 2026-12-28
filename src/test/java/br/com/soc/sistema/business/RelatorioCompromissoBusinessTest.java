package br.com.soc.sistema.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.CompromissoFilter;

class RelatorioCompromissoBusinessTest {

    private static final String DATA_VALIDA = "2024-03-15";

    private final RelatorioCompromissoBusiness business =
            new RelatorioCompromissoBusiness();

    @Test
    void deveRejeitarFiltroNulo() {

        assertErro("Informe o período do relatório.", null);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void deveExigirDataInicial(String dataInicial) {

        assertErro(
                "A data inicial é obrigatória.",
                filtro(dataInicial, DATA_VALIDA)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void deveExigirDataFinal(String dataFinal) {

        assertErro(
                "A data final é obrigatória.",
                filtro(DATA_VALIDA, dataFinal)
        );
    }

    @Test
    void deveRejeitarPeriodoInvertido() {

        assertErro(
                "A data inicial não pode ser superior à data final.",
                filtro("2024-03-16", "2024-03-15")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"15/03/2024", "2024-02-30", "abc"})
    void deveRejeitarDataInicialComFormatoInvalido(String dataInicial) {

        assertErro(
                "Informe uma data inicial válida.",
                filtro(dataInicial, DATA_VALIDA)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"15/03/2024", "2024-02-30", "abc"})
    void deveRejeitarDataFinalComFormatoInvalido(String dataFinal) {

        assertErro(
                "Informe uma data final válida.",
                filtro(DATA_VALIDA, dataFinal)
        );
    }

    private void assertErro(String mensagem, CompromissoFilter filtro) {

        BusinessException erro = assertThrows(
                BusinessException.class,
                () -> business.gerarRelatorio(filtro)
        );

        assertEquals(mensagem, erro.getMessage());
    }

    private static CompromissoFilter filtro(
            String dataInicial,
            String dataFinal) {

        CompromissoFilter filtro = new CompromissoFilter();
        filtro.setDataInicial(dataInicial);
        filtro.setDataFinal(dataFinal);

        return filtro;
    }
}
