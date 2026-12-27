package br.com.soc.sistema.action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import com.opensymphony.xwork2.ActionContext;
import org.apache.struts2.ServletActionContext;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.AgendaFilter;
import br.com.soc.sistema.infra.Action;
import br.com.soc.sistema.infra.OpcoesComboBuscar;
import br.com.soc.sistema.infra.PeriodoDisponivel;
import br.com.soc.sistema.vo.AgendaVo;

public class AgendaAction extends Action {

private List<AgendaVo> agendas = new ArrayList<>();
private AgendaBusiness business = new AgendaBusiness();
private AgendaFilter filtrar = new AgendaFilter();
private AgendaVo agendaVo = new AgendaVo();
private boolean edicao;

public String todos() {

    agendas = business.trazerTodasAsAgendas();

    return SUCCESS;
}

public String filtrar() {

    try {

        if (filtrar == null) {

            throw new BusinessException(
                    "Selecione uma opção de pesquisa."
            );
        }

        agendas = business.filtrarAgendas(
                filtrar.obterOpcaoBusca(),
                filtrar.getValorBusca()
        );

        if (agendas.isEmpty()) {

            addActionMessage(
                    "Nenhuma agenda encontrada."
            );
        }

    } catch (BusinessException e) {

        addActionError(e.getMessage());
    }

    return SUCCESS;
}

public String novo() {

    if (!"POST".equalsIgnoreCase(
            ServletActionContext.getRequest().getMethod())) {

        return INPUT;
    }

    try {

        business.salvarAgenda(agendaVo);

        return REDIRECT;

    } catch (BusinessException e) {

        addActionError(e.getMessage());

        return INPUT;
    }
}

public String editar() {

    try {

        agendaVo = business.buscarAgendaPor(
                agendaVo == null ? null : agendaVo.getRowid()
        );

        if (agendaVo == null) {

            throw new BusinessException(
                    "Agenda não encontrada."
            );
        }

        edicao = true;

        return INPUT;

    } catch (BusinessException e) {

        addActionError(e.getMessage());

        return todos();
    }
}

public String atualizar() {

    if (!"POST".equalsIgnoreCase(
            ServletActionContext.getRequest().getMethod())) {

        return REDIRECT;
    }

    edicao = true;

    try {

        business.atualizarAgenda(agendaVo);

        return REDIRECT;

    } catch (BusinessException e) {

        addActionError(e.getMessage());

        return INPUT;
    }
}

public String excluir() {

    if (!"POST".equalsIgnoreCase(
            ServletActionContext.getRequest().getMethod())) {

        return REDIRECT;
    }

    try {

        business.excluirAgenda(
                agendaVo == null ? null : agendaVo.getRowid()
        );

        return REDIRECT;

    } catch (BusinessException e) {

        addActionError(e.getMessage());

        return todos();
    }
}

public List<OpcoesComboBuscar> getListaOpcoesCombo() {

    return Arrays.asList(OpcoesComboBuscar.values());
}

public List<PeriodoDisponivel> getListaPeriodosDisponiveis() {

    return Arrays.asList(PeriodoDisponivel.values());
}

public Map<Integer, String> getDescricoesPeriodos() {

    Map<Integer, String> descricoes = new HashMap<>();

    for (PeriodoDisponivel periodo : PeriodoDisponivel.values()) {

        descricoes.put(
                periodo.getCodigo(),
                periodo.getDescricao()
        );
    }

    return descricoes;
}

public List<AgendaVo> getAgendas() {
    return agendas;
}

public void setAgendas(List<AgendaVo> agendas) {
    this.agendas = agendas;
}

public AgendaFilter getFiltrar() {
    return filtrar;
}

public void setFiltrar(AgendaFilter filtrar) {
    this.filtrar = filtrar;
}

public AgendaVo getAgendaVo() {
    return agendaVo;
}

public void setAgendaVo(AgendaVo agendaVo) {
    this.agendaVo = agendaVo;
}

    public boolean isEdicao() {

        ActionContext contexto = ActionContext.getContext();

        return edicao ||
                (contexto != null &&
                        "atualizarAgendas".equals(contexto.getName()));
    }
}
