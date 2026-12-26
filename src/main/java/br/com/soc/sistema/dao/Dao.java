package br.com.soc.sistema.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import br.com.soc.sistema.exception.TechnicalException;

public abstract class Dao implements AutoCloseable {

	private static final String URL =
			"jdbc:h2:mem:avaliacao;"
					+ "DB_CLOSE_DELAY=-1;"
					+ "DATABASE_TO_UPPER=false;";

	private static final String SCRIPT_INICIALIZACAO =
			"INIT=runscript from "
					+ "'classpath:CRIA_TABELAS_E_INSERE_REGISTROS_INICIAIS.sql';";

	private static boolean bancoInicializado = false;

	private Connection con;
	private boolean encerrado = false;

	public Dao() {
		inicializarBanco();
	}

	private static synchronized void inicializarBanco() {

		if (bancoInicializado) {
			return;
		}

		try {
			Class.forName("org.h2.Driver");

			try (Connection conexao =
						 DriverManager.getConnection(
								 URL + SCRIPT_INICIALIZACAO)) {

			}

			bancoInicializado = true;

		} catch (ClassNotFoundException | SQLException e) {

			throw new TechnicalException("Não foi possível inicializar o banco de dados.",e);
		}
	}

	protected Connection getConexao() throws SQLException {

		if (encerrado) {
			throw new SQLException("O DAO já foi encerrado.");
		}

		if (con == null || con.isClosed()) {
			con = DriverManager.getConnection(URL);
		}

		return con;
	}

	@Override
	public void close() {

		if (encerrado) {
			return;
		}

		try {

			if (con != null && !con.isClosed()) {
				con.close();
			}

			con = null;
			encerrado = true;

		} catch (SQLException e) {

			throw new TechnicalException("Não foi possível encerrar a conexão.",e);
		}
	}
}