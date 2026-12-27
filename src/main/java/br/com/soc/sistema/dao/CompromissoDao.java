package br.com.soc.sistema.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.exception.TechnicalException;
import br.com.soc.sistema.vo.CompromissoVo;

public class CompromissoDao extends Dao {

    private static final String SELECT_COMPROMISSOS =
            "SELECT c.rowid id, " +
                    "c.id_funcionario, " +
                    "c.id_agenda, " +
                    "f.nm_funcionario nome_funcionario, " +
                    "a.nm_agenda nome_agenda, " +
                    "c.dt_compromisso, " +
                    "c.hr_compromisso " +
                    "FROM compromisso c " +
                    "INNER JOIN funcionario f " +
                    "ON f.rowid = c.id_funcionario " +
                    "INNER JOIN agenda a " +
                    "ON a.rowid = c.id_agenda ";

    private static final String ORDER_BY =
            "ORDER BY c.dt_compromisso, " +
                    "c.hr_compromisso, c.rowid";

    public void insertCompromisso(
            long idFuncionario,
            long idAgenda,
            LocalDate data,
            LocalTime horario) {

        String query =
                "INSERT INTO compromisso " +
                        "(id_funcionario, id_agenda, " +
                        "dt_compromisso, hr_compromisso) " +
                        "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            int i = 1;

            ps.setLong(i++, idFuncionario);
            ps.setLong(i++, idAgenda);
            ps.setObject(i++, data);
            ps.setObject(i++, horario);

            ps.executeUpdate();

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível cadastrar o compromisso.", e
            );
        }
    }

    public int updateCompromisso(
            long codigo,
            long idFuncionario,
            long idAgenda,
            LocalDate data,
            LocalTime horario) {

        String query =
                "UPDATE compromisso SET " +
                        "id_funcionario = ?, " +
                        "id_agenda = ?, " +
                        "dt_compromisso = ?, " +
                        "hr_compromisso = ? " +
                        "WHERE rowid = ?";

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            int i = 1;

            ps.setLong(i++, idFuncionario);
            ps.setLong(i++, idAgenda);
            ps.setObject(i++, data);
            ps.setObject(i++, horario);
            ps.setLong(i++, codigo);

            return ps.executeUpdate();

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível atualizar o compromisso.", e
            );
        }
    }

    public int deleteCompromisso(long codigo) {

        String query =
                "DELETE FROM compromisso WHERE rowid = ?";

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setLong(1, codigo);

            return ps.executeUpdate();

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível excluir o compromisso.", e
            );
        }
    }

    public List<CompromissoVo> findAllCompromissos() {

        String query =
                SELECT_COMPROMISSOS + ORDER_BY;

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            return listarCompromissos(ps);

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível listar os compromissos.", e
            );
        }
    }

    public CompromissoVo findByCodigo(long codigo) {

        String query =
                SELECT_COMPROMISSOS +
                        "WHERE c.rowid = ?";

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setLong(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearCompromisso(rs);
                }

                return null;
            }

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível consultar o compromisso.", e
            );
        }
    }

    public List<CompromissoVo> findAllByFuncionario(
            long idFuncionario) {

        String query =
                SELECT_COMPROMISSOS +
                        "WHERE c.id_funcionario = ? " +
                        ORDER_BY;

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setLong(1, idFuncionario);

            return listarCompromissos(ps);

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível pesquisar compromissos do funcionário.", e
            );
        }
    }

    public List<CompromissoVo> findAllByAgenda(
            long idAgenda) {

        String query =
                SELECT_COMPROMISSOS +
                        "WHERE c.id_agenda = ? " +
                        ORDER_BY;

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setLong(1, idAgenda);

            return listarCompromissos(ps);

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível pesquisar compromissos da agenda.", e
            );
        }
    }

    public List<CompromissoVo> findAllByPeriodo(
            LocalDate dataInicial,
            LocalDate dataFinal) {

        String query =
                SELECT_COMPROMISSOS +
                        "WHERE c.dt_compromisso BETWEEN ? AND ? " +
                        ORDER_BY;

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setObject(1, dataInicial);
            ps.setObject(2, dataFinal);

            return listarCompromissos(ps);

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível pesquisar compromissos por período.", e
            );
        }
    }

    private List<CompromissoVo> listarCompromissos(
            PreparedStatement ps) throws SQLException {

        List<CompromissoVo> compromissos =
                new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                compromissos.add(
                        mapearCompromisso(rs)
                );
            }
        }

        return compromissos;
    }

    private CompromissoVo mapearCompromisso(
            ResultSet rs) throws SQLException {

        CompromissoVo vo = new CompromissoVo();

        vo.setRowid(rs.getString("id"));

        vo.setIdFuncionario(
                rs.getString("id_funcionario")
        );

        vo.setIdAgenda(
                rs.getString("id_agenda")
        );

        vo.setNomeFuncionario(
                rs.getString("nome_funcionario")
        );

        vo.setNomeAgenda(
                rs.getString("nome_agenda")
        );

        vo.setData(
                rs.getObject("dt_compromisso", LocalDate.class)
        );

        vo.setHorario(
                rs.getObject("hr_compromisso", LocalTime.class)
        );

        return vo;
    }
}
