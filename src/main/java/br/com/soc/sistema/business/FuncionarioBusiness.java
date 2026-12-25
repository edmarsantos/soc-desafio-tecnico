package br.com.soc.sistema.business;

import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.dao.FuncionarioDao;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.vo.FuncionarioVo;

public class FuncionarioBusiness {

	private static final String FOI_INFORMADO_CARACTER_NO_LUGAR_DE_UM_NUMERO = "Foi informado um caracter no lugar de um numero";

	public List<FuncionarioVo> trazerTodosOsFuncionarios() {

		try (FuncionarioDao dao = new FuncionarioDao()) {

			return dao.findAllFuncionarios();
		}
	}

	public void salvarFuncionario(FuncionarioVo funcionarioVo) {

		if (funcionarioVo == null ||
				funcionarioVo.getNome() == null ||
				funcionarioVo.getNome().trim().isEmpty()) {

			throw new BusinessException(
					"O nome do funcionário é obrigatório."
			);
		}

		try (FuncionarioDao dao = new FuncionarioDao()) {

			dao.insertFuncionario(funcionarioVo);
		}
	}

	public List<FuncionarioVo> filtrarFuncionarios(
			FuncionarioFilter filter) {

		List<FuncionarioVo> funcionarios = new ArrayList<>();

		try (FuncionarioDao dao = new FuncionarioDao()) {

			switch (filter.getOpcoesCombo()) {

				case ID:
					try {
						Integer codigo = Integer.parseInt(
								filter.getValorBusca()
						);

						FuncionarioVo funcionario =
								dao.findByCodigo(codigo);

						if (funcionario != null) {
							funcionarios.add(funcionario);
						}

					} catch (NumberFormatException e) {
						throw new BusinessException(
								FOI_INFORMADO_CARACTER_NO_LUGAR_DE_UM_NUMERO
						);
					}
					break;

				case NOME:
					funcionarios.addAll(
							dao.findAllByNome(filter.getValorBusca())
					);
					break;
			}
		}

		return funcionarios;
	}

	public FuncionarioVo buscarFuncionarioPor(String codigo) {

		try (FuncionarioDao dao = new FuncionarioDao()) {

			Integer cod = Integer.parseInt(codigo);
			return dao.findByCodigo(cod);

		} catch (NumberFormatException e) {
			throw new BusinessException(FOI_INFORMADO_CARACTER_NO_LUGAR_DE_UM_NUMERO);
		}
	}
}
