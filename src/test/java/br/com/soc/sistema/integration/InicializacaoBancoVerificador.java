package br.com.soc.sistema.integration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import br.com.soc.sistema.business.AgendaBusiness;
import br.com.soc.sistema.business.FuncionarioBusiness;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.filter.FuncionarioFilter;
import br.com.soc.sistema.infra.OpcoesComboBuscar;

final class InicializacaoBancoVerificador {

    private static final int BANCO_INEXISTENTE = 90146;
    private static final List<String> CODIGOS_INVALIDOS = Arrays.asList(
            null, "", "   ", "abc", "1.5", "0", "-1", "9223372036854775808");

    private InicializacaoBancoVerificador() {
    }

    public static void main(String[] args) throws SQLException {

        Consumer<String> pesquisa = "agenda".equals(args[0])
                ? InicializacaoBancoVerificador::pesquisarAgenda
                : InicializacaoBancoVerificador::pesquisarFuncionario;

        System.out.println("inicio=" + bancoExiste());

        int rejeitados = 0;

        for (String codigo : CODIGOS_INVALIDOS) {

            try {
                pesquisa.accept(codigo);
            } catch (BusinessException e) {
                rejeitados++;
            }
        }

        System.out.println("rejeitados=" + rejeitados);
        System.out.println("aposInvalidos=" + bancoExiste());

        pesquisa.accept("1");

        System.out.println("aposValido=" + bancoExiste());
    }

    private static void pesquisarFuncionario(String codigo) {

        new FuncionarioBusiness().filtrarFuncionarios(
                FuncionarioFilter.builder()
                        .setOpcoesCombo("1")
                        .setValorBusca(codigo)
        );
    }

    private static void pesquisarAgenda(String codigo) {

        new AgendaBusiness().filtrarAgendas(OpcoesComboBuscar.ID, codigo);
    }

    private static boolean bancoExiste() throws SQLException {

        try (Connection conexao = H2TestSupport.abrirConexao()) {

            return conexao.isValid(1);

        } catch (SQLException e) {

            if (e.getErrorCode() == BANCO_INEXISTENTE) {
                return false;
            }

            throw e;
        }
    }
}
