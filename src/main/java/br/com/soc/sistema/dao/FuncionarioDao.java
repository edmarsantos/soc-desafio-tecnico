package br.com.soc.sistema.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.vo.FuncionarioVo;
import br.com.soc.sistema.exception.TechnicalException;

public class FuncionarioDao extends Dao {

	public void insertFuncionario(FuncionarioVo funcionarioVo) {

		StringBuilder query = new StringBuilder(
				"INSERT INTO funcionario (nm_funcionario) values (?)"
		);

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString())) {

			int i = 1;

			ps.setString(i++, funcionarioVo.getNome());
			ps.executeUpdate();

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível cadastrar o funcionário.", e
			);
		}
	}

	public int updateFuncionario(long codigo, String nome) {

		StringBuilder query = new StringBuilder(
				"UPDATE funcionario SET nm_funcionario = ? "
		).append("WHERE rowid = ?");

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString())) {

			int i = 1;

			ps.setString(i++, nome);
			ps.setLong(i++, codigo);

			return ps.executeUpdate();

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível atualizar o funcionário.", e
			);
		}
	}

	public int deleteFuncionario(long codigo) {

		StringBuilder query = new StringBuilder(
				"DELETE FROM funcionario WHERE rowid = ?"
		);

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString())) {

			ps.setLong(1, codigo);

			return ps.executeUpdate();

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível excluir o funcionário.", e
			);
		}
	}

	public List<FuncionarioVo> findAllFuncionarios() {

		StringBuilder query = new StringBuilder(
				"SELECT rowid id, nm_funcionario nome FROM funcionario"
		);

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString());

		     ResultSet rs = ps.executeQuery()) {

			List<FuncionarioVo> funcionarios = new ArrayList<>();

			while (rs.next()) {

				FuncionarioVo vo = new FuncionarioVo();

				vo.setRowid(rs.getString("id"));
				vo.setNome(rs.getString("nome"));

				funcionarios.add(vo);
			}

			return funcionarios;

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível listar os funcionários.", e
			);
		}
	}

	public List<FuncionarioVo> findAllByNome(String nome) {

		StringBuilder query = new StringBuilder(
				"SELECT rowid id, nm_funcionario nome FROM funcionario "
		).append("WHERE lower(nm_funcionario) like lower(?)");

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString())) {

			ps.setString(1, "%" + nome + "%");

			try (ResultSet rs = ps.executeQuery()) {

				List<FuncionarioVo> funcionarios = new ArrayList<>();

				while (rs.next()) {

					FuncionarioVo vo = new FuncionarioVo();

					vo.setRowid(rs.getString("id"));
					vo.setNome(rs.getString("nome"));

					funcionarios.add(vo);
				}

				return funcionarios;
			}

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível pesquisar funcionários por nome.", e
			);
		}
	}

	public FuncionarioVo findByCodigo(long codigo) {

		StringBuilder query = new StringBuilder(
				"SELECT rowid id, nm_funcionario nome FROM funcionario "
		).append("WHERE rowid = ?");

		try (PreparedStatement ps =
					 getConexao().prepareStatement(query.toString())) {

			ps.setLong(1, codigo);

			try (ResultSet rs = ps.executeQuery()) {

				FuncionarioVo vo = null;

				while (rs.next()) {

					vo = new FuncionarioVo();

					vo.setRowid(rs.getString("id"));
					vo.setNome(rs.getString("nome"));
				}

				return vo;
			}

		} catch (SQLException e) {

			throw new TechnicalException(
					"Não foi possível consultar o funcionário pelo código.", e
			);
		}
	}
}