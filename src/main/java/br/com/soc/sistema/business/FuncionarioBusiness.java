package br.com.soc.sistema.business;

import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.dao.FuncionarioDao;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.vo.FuncionarioVo;
import br.com.soc.sistema.infra.OperacoesIntegradas;

public class FuncionarioBusiness {

	public List<FuncionarioVo> trazerTodosOsFuncionarios() {

		try (FuncionarioDao dao = new FuncionarioDao()) {

			return dao.findAllFuncionarios();
		}
	}

	public void salvarFuncionario(FuncionarioVo funcionarioVo) {

		validarNome(funcionarioVo);

		try (FuncionarioDao dao = new FuncionarioDao()) {

			dao.insertFuncionario(funcionarioVo);
		}
	}

	public void atualizarFuncionario(FuncionarioVo funcionarioVo) {

		validarNome(funcionarioVo);

		long codigo = validarCodigo(funcionarioVo.getRowid());

		try (FuncionarioDao dao = new FuncionarioDao()) {

			int registrosAfetados = dao.updateFuncionario(
					codigo,
					funcionarioVo.getNome()
			);

			if (registrosAfetados == 0) {

				throw new BusinessException(
						"Funcionário não encontrado."
				);
			}
		}
	}

	private void excluirFuncionarioInterno(String codigo) {

		long id = validarCodigo(codigo);

		try (FuncionarioDao dao = new FuncionarioDao()) {

			int registrosAfetados = dao.deleteFuncionario(id);

			if (registrosAfetados == 0) {

				throw new BusinessException(
						"Funcionário não encontrado."
				);
			}
		}
	}

	public void excluirFuncionario(String codigo) {

		OperacoesIntegradas.executar(
				() -> excluirFuncionarioInterno(codigo)
		);
	}

	public List<FuncionarioVo> filtrarFuncionarios(
			FuncionarioFilter filter) {

		List<FuncionarioVo> funcionarios = new ArrayList<>();

		if (filter == null || filter.getOpcoesCombo() == null) {
			throw new BusinessException(
					"Selecione uma opção de pesquisa."
			);
		}

		String valorBusca = filter.getValorBusca();

		if (valorBusca == null || valorBusca.trim().isEmpty()) {
			throw new BusinessException(
					"Informe um valor para pesquisa."
			);
		}

		valorBusca = valorBusca.trim();


		try (FuncionarioDao dao = new FuncionarioDao()) {

			switch (filter.getOpcoesCombo()) {

				case ID:

					long codigo = validarCodigo(valorBusca);

					FuncionarioVo funcionario =
							dao.findByCodigo(codigo);

					if (funcionario != null) {

						funcionarios.add(funcionario);
					}

					break;

				case NOME:
					funcionarios.addAll(
							dao.findAllByNome(valorBusca)
					);
					break;
			}
		}

		return funcionarios;
	}

	public FuncionarioVo buscarFuncionarioPor(String codigo) {

		long id = validarCodigo(codigo);

		try (FuncionarioDao dao = new FuncionarioDao()) {

			return dao.findByCodigo(id);
		}
	}

	private void validarNome(FuncionarioVo funcionarioVo) {

		if (funcionarioVo == null ||
				funcionarioVo.getNome() == null ||
				funcionarioVo.getNome().trim().isEmpty()) {

			throw new BusinessException(
					"O nome do funcionário é obrigatório."
			);
		}

		String nome = funcionarioVo.getNome().trim();

		if (nome.length() > 255) {

			throw new BusinessException(
					"O nome deve possuir no máximo 255 caracteres."
			);
		}

		funcionarioVo.setNome(nome);
	}

	private long validarCodigo(String codigo) {

		if (codigo == null || codigo.trim().isEmpty()) {

			throw new BusinessException(
					"O código do funcionário é obrigatório."
			);
		}

		try {

			long id = Long.parseLong(codigo.trim());

			if (id <= 0) {
				throw new BusinessException(
						"O código do funcionário deve ser maior que zero."
				);
			}

			return id;

		} catch (NumberFormatException e) {

			throw new BusinessException(
					"Informe um código numérico válido."
			);
		}
	}

}
