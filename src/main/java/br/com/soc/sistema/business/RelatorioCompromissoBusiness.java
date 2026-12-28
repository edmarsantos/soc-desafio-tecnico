package br.com.soc.sistema.business;

import java.time.LocalDate;
import java.util.List;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.CompromissoFilter;
import br.com.soc.sistema.vo.CompromissoVo;

public class RelatorioCompromissoBusiness {

    private final CompromissoBusiness compromissoBusiness =
            new CompromissoBusiness();

    public List<CompromissoVo> gerarRelatorio(
            CompromissoFilter filtro) {

        if (filtro == null) {

            throw new BusinessException(
                    "Informe o período do relatório."
            );
        }

        LocalDate dataInicial = filtro.obterDataInicial();
        LocalDate dataFinal = filtro.obterDataFinal();

        return compromissoBusiness.filtrarPorPeriodo(
                dataInicial,
                dataFinal
        );
    }
}
