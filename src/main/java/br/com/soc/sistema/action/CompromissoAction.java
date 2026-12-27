package br.com.soc.sistema.action;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.opensymphony.xwork2.ActionContext;
import org.apache.struts2.ServletActionContext;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.CompromissoBusiness;
import br.com.soc.sistema.business.FuncionarioBusiness;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.CompromissoFilter;

import br.com.soc.sistema.infra.Action;
import br.com.soc.sistema.infra.OpcoesComboBuscarCompromisso;

import br.com.soc.sistema.vo.AgendaVo;
import br.com.soc.sistema.vo.CompromissoVo;
import br.com.soc.sistema.vo.FuncionarioVo;

public class CompromissoAction extends Action {

    private final CompromissoBusiness business =
            new CompromissoBusiness();

    private final FuncionarioBusiness funcionarioBusiness =
            new FuncionarioBusiness();

    private final AgendaBusiness agendaBusiness =
            new AgendaBusiness();

    private List<CompromissoVo> compromissos =
            new ArrayList<>();

    private CompromissoFilter filtrar =
            new CompromissoFilter();

    private CompromissoVo compromissoVo =
            new CompromissoVo();

    private List<FuncionarioVo> listaFuncionarios;

    private List<AgendaVo> listaAgendas;

    private String dataFormulario;
    private String horarioFormulario;

    private boolean edicao;

    public String todos() {

        compromissos =
                business.trazerTodosOsCompromissos();

        return SUCCESS;
    }

    public String filtrar() {

        try {

            if (filtrar == null) {

                throw new BusinessException(
                        "Selecione uma opção de pesquisa."
                );
            }

            switch (filtrar.obterOpcaoBusca()) {

                case ID:

                    compromissos =
                            business.filtrarPorCodigo(
                                    filtrar.getValorBusca()
                            );

                    break;

                case FUNCIONARIO:

                    compromissos =
                            business.filtrarPorFuncionario(
                                    filtrar.getValorBusca()
                            );

                    break;

                case AGENDA:

                    compromissos =
                            business.filtrarPorAgenda(
                                    filtrar.getValorBusca()
                            );

                    break;

                case PERIODO:

                    compromissos =
                            business.filtrarPorPeriodo(
                                    filtrar.obterDataInicial(),
                                    filtrar.obterDataFinal()
                            );

                    break;
            }

            if (compromissos.isEmpty()) {

                addActionMessage(
                        "Nenhum compromisso encontrado."
                );
            }

        } catch (BusinessException e) {

            addActionError(e.getMessage());
        }

        return SUCCESS;
    }

    public String novo() {

        if (!isPost()) {

            return INPUT;
        }

        try {

            converterCamposFormulario();

            business.salvarCompromisso(
                    compromissoVo
            );

            return REDIRECT;

        } catch (BusinessException e) {

            addActionError(e.getMessage());

            return INPUT;
        }
    }

    public String editar() {

        try {

            compromissoVo =
                    business.buscarCompromissoPor(
                            compromissoVo == null
                                    ? null
                                    : compromissoVo.getRowid()
                    );

            if (compromissoVo == null) {

                throw new BusinessException(
                        "Compromisso não encontrado."
                );
            }

            edicao = true;

            dataFormulario =
                    compromissoVo.getData().toString();

            horarioFormulario =
                    compromissoVo.getHorario().toString();

            return INPUT;

        } catch (BusinessException e) {

            addActionError(e.getMessage());

            return todos();
        }
    }

    public String atualizar() {

        if (!isPost()) {

            return REDIRECT;
        }

        edicao = true;

        try {

            converterCamposFormulario();

            business.atualizarCompromisso(
                    compromissoVo
            );

            return REDIRECT;

        } catch (BusinessException e) {

            addActionError(e.getMessage());

            return INPUT;
        }
    }

    public String excluir() {

        if (!isPost()) {

            return REDIRECT;
        }

        try {

            business.excluirCompromisso(
                    compromissoVo == null
                            ? null
                            : compromissoVo.getRowid()
            );

            return REDIRECT;

        } catch (BusinessException e) {

            addActionError(e.getMessage());

            return todos();
        }
    }

    private boolean isPost() {

        return "POST".equalsIgnoreCase(
                ServletActionContext
                        .getRequest()
                        .getMethod()
        );
    }

    private void converterCamposFormulario() {

        if (compromissoVo == null) {

            throw new BusinessException(
                    "Informe os dados do compromisso."
            );
        }

        compromissoVo.setData(
                converterData(dataFormulario)
        );

        compromissoVo.setHorario(
                converterHorario(horarioFormulario)
        );
    }

    private LocalDate converterData(String valor) {

        if (valor == null ||
                valor.trim().isEmpty()) {

            return null;
        }

        try {

            return LocalDate.parse(
                    valor.trim(),
                    DateTimeFormatter.ISO_LOCAL_DATE
            );

        } catch (DateTimeParseException e) {

            throw new BusinessException(
                    "Informe uma data válida para o compromisso."
            );
        }
    }

    private LocalTime converterHorario(String valor) {

        if (valor == null ||
                valor.trim().isEmpty()) {

            return null;
        }

        try {

            LocalTime horario = LocalTime.parse(
                    valor.trim(),
                    DateTimeFormatter.ISO_LOCAL_TIME
            );

            if (horario.getNano() != 0) {

                throw new BusinessException(
                        "Informe um horário sem frações de segundo."
                );
            }

            return horario;

        } catch (DateTimeParseException e) {

            throw new BusinessException(
                    "Informe um horário válido para o compromisso."
            );
        }
    }

    public List<FuncionarioVo> getListaFuncionarios() {

        if (listaFuncionarios == null) {

            listaFuncionarios =
                    funcionarioBusiness
                            .trazerTodosOsFuncionarios();
        }

        return listaFuncionarios;
    }

    public List<AgendaVo> getListaAgendas() {

        if (listaAgendas == null) {

            listaAgendas =
                    agendaBusiness
                            .trazerTodasAsAgendas();
        }

        return listaAgendas;
    }

    public List<OpcoesComboBuscarCompromisso>
    getListaOpcoesCombo() {

        return Arrays.asList(
                OpcoesComboBuscarCompromisso.values()
        );
    }

    public List<CompromissoVo> getCompromissos() {

        return compromissos;
    }

    public CompromissoFilter getFiltrar() {

        return filtrar;
    }

    public void setFiltrar(
            CompromissoFilter filtrar) {

        this.filtrar = filtrar;
    }

    public CompromissoVo getCompromissoVo() {

        return compromissoVo;
    }

    public void setCompromissoVo(
            CompromissoVo compromissoVo) {

        this.compromissoVo = compromissoVo;
    }

    public String getDataFormulario() {

        return dataFormulario;
    }

    public void setDataFormulario(
            String dataFormulario) {

        this.dataFormulario = dataFormulario;
    }

    public String getHorarioFormulario() {

        return horarioFormulario;
    }

    public void setHorarioFormulario(
            String horarioFormulario) {

        this.horarioFormulario = horarioFormulario;
    }

    public boolean isEdicao() {

        ActionContext contexto =
                ActionContext.getContext();

        return edicao ||
                (contexto != null &&
                        "atualizarCompromissos".equals(
                                contexto.getName()
                        ));
    }
}