package br.com.soc.sistema.action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.struts2.ServletActionContext;

import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.infra.Action;
import br.com.soc.sistema.infra.OpcoesComboBuscar;
import br.com.soc.sistema.vo.FuncionarioVo;

public class FuncionarioAction extends Action {
	
	private List<FuncionarioVo> funcionarios = new ArrayList<>();
	private FuncionarioBusiness business = new FuncionarioBusiness();
	private FuncionarioFilter filtrar = new FuncionarioFilter();
	private FuncionarioVo funcionarioVo = new FuncionarioVo();
	private boolean edicao;

	public String todos() {
		funcionarios.addAll(business.trazerTodosOsFuncionarios());	

		return SUCCESS;
	}
	
	public String filtrar() {
		try {

			funcionarios = business.filtrarFuncionarios(filtrar);

			if (funcionarios.isEmpty()) {

				addActionMessage(
						"Nenhum funcionário encontrado."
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

			business.salvarFuncionario(funcionarioVo);

			return REDIRECT;

		} catch (BusinessException e) {

			addActionError(e.getMessage());

			return INPUT;
		}
	}

	public String editar() {

		try {

			funcionarioVo = business.buscarFuncionarioPor(
					funcionarioVo == null ? null : funcionarioVo.getRowid()
			);

			if (funcionarioVo == null) {
				throw new BusinessException(
						"Funcionário não encontrado."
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

			business.atualizarFuncionario(funcionarioVo);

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

			business.excluirFuncionario(
					funcionarioVo == null ? null : funcionarioVo.getRowid()
			);

			return REDIRECT;

		} catch (BusinessException e) {

			addActionError(e.getMessage());

			return todos();
		}
	}

	public List<OpcoesComboBuscar> getListaOpcoesCombo(){
		return Arrays.asList(OpcoesComboBuscar.values());
	}
	
	public List<FuncionarioVo> getFuncionarios() {
		return funcionarios;
	}

	public void setFuncionarios(List<FuncionarioVo> funcionarios) {
		this.funcionarios = funcionarios;
	}

	public FuncionarioFilter getFiltrar() {
		return filtrar;
	}

	public void setFiltrar(FuncionarioFilter filtrar) {
		this.filtrar = filtrar;
	}

	public FuncionarioVo getFuncionarioVo() {
		return funcionarioVo;
	}

	public void setFuncionarioVo(FuncionarioVo funcionarioVo) {
		this.funcionarioVo = funcionarioVo;
	}

	public boolean isEdicao() {
		return edicao;
	}

}
