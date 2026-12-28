package br.com.soc.sistema.action;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.business.RelatorioCompromissoBusiness;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.CompromissoFilter;
import br.com.soc.sistema.infra.Action;
import br.com.soc.sistema.vo.CompromissoVo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import br.com.soc.sistema.relatorio.RelatorioCompromissoExcel;

public class RelatorioCompromissoAction extends Action {

    private static final Logger LOGGER =
            LogManager.getLogger(
                    RelatorioCompromissoAction.class
            );

    private static final String EXCEL = "excel";

    private final RelatorioCompromissoBusiness business =
            new RelatorioCompromissoBusiness();

    private final RelatorioCompromissoExcel relatorioExcel =
            new RelatorioCompromissoExcel();

    private CompromissoFilter filtrar =
            new CompromissoFilter();

    private List<CompromissoVo> compromissos =
            new ArrayList<>();

    private boolean pesquisado;

    private InputStream arquivoExcel;

    public String abrir() {

        return SUCCESS;
    }

    public String pesquisar() {

        pesquisado = false;
        compromissos = new ArrayList<>();

        try {

            compromissos = business.gerarRelatorio(filtrar);

            pesquisado = true;

            if (compromissos.isEmpty()) {

                addActionMessage(
                        "Nenhum compromisso encontrado "
                                + "para o período informado."
                );
            }

        } catch (BusinessException e) {

            addActionError(e.getMessage());
        }

        return SUCCESS;
    }

    public String exportarExcel() {

        arquivoExcel = null;

        pesquisar();

        if (!pesquisado || compromissos.isEmpty()) {

            return SUCCESS;
        }

        try {

            byte[] arquivo =
                    relatorioExcel.gerar(compromissos);

            arquivoExcel =
                    new ByteArrayInputStream(arquivo);

            return EXCEL;

        } catch (IOException e) {

            LOGGER.error(
                    "Não foi possível gerar o relatório Excel.",
                    e
            );

            addActionError(
                    "Não foi possível exportar o relatório para Excel."
            );

            return SUCCESS;
        }
    }

    public CompromissoFilter getFiltrar() {
        return filtrar;
    }

    public void setFiltrar(CompromissoFilter filtrar) {
        this.filtrar = filtrar;
    }

    public List<CompromissoVo> getCompromissos() {
        return compromissos;
    }

    public boolean isPesquisado() {
        return pesquisado;
    }

    public int getTotalCompromissos() {

        return compromissos.size();
    }

    public InputStream getArquivoExcel() {

        return arquivoExcel;
    }
}
