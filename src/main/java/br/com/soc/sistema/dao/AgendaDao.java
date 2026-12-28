package br.com.soc.sistema.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import br.com.soc.sistema.exception.RegistroVinculadoException;

import br.com.soc.sistema.exception.TechnicalException;
import br.com.soc.sistema.vo.AgendaVo;

public class AgendaDao extends Dao {

    public void insertAgenda(AgendaVo agendaVo) {

        StringBuilder query = new StringBuilder(
                "INSERT INTO agenda (nm_agenda, periodo_disponivel) "
        ).append("VALUES (?, ?)");

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query.toString())) {

            int i = 1;

            ps.setString(i++, agendaVo.getNome());
            ps.setInt(i++, agendaVo.getPeriodoDisponivel());

            ps.executeUpdate();

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível cadastrar a agenda.", e
            );
        }
    }

    public int updateAgenda(long codigo,
                            String nome,
                            int periodoDisponivel) {

        StringBuilder query = new StringBuilder(
                "UPDATE agenda SET nm_agenda = ?, "
        ).append("periodo_disponivel = ? ")
                .append("WHERE rowid = ?");

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query.toString())) {

            int i = 1;

            ps.setString(i++, nome);
            ps.setInt(i++, periodoDisponivel);
            ps.setLong(i++, codigo);

            return ps.executeUpdate();

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível atualizar a agenda.", e
            );
        }
    }

    public int deleteAgenda(long codigo) {

        String query =
                "DELETE FROM agenda WHERE rowid = ?";

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query)) {

            ps.setLong(1, codigo);

            return ps.executeUpdate();

        } catch (SQLException e) {

            if ("23503".equals(e.getSQLState())) {

                throw new RegistroVinculadoException(
                        "A agenda possui registros vinculados.",
                        e
                );
            }

            throw new TechnicalException(
                    "Não foi possível excluir a agenda.", e
            );
        }
    }

    public List<AgendaVo> findAllAgendas() {

        StringBuilder query = new StringBuilder(
                "SELECT rowid id, nm_agenda nome, "
        ).append("periodo_disponivel FROM agenda ")
                .append("ORDER BY rowid");

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query.toString());

             ResultSet rs = ps.executeQuery()) {

            List<AgendaVo> agendas = new ArrayList<>();

            while (rs.next()) {

                agendas.add(mapearAgenda(rs));
            }

            return agendas;

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível listar as agendas.", e
            );
        }
    }

    public List<AgendaVo> findAllByNome(String nome) {

        StringBuilder query = new StringBuilder(
                "SELECT rowid id, nm_agenda nome, "
        ).append("periodo_disponivel FROM agenda ")
                .append("WHERE lower(nm_agenda) LIKE lower(?) ")
                .append("ORDER BY rowid");

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query.toString())) {

            ps.setString(1, "%" + nome + "%");

            try (ResultSet rs = ps.executeQuery()) {

                List<AgendaVo> agendas = new ArrayList<>();

                while (rs.next()) {

                    agendas.add(mapearAgenda(rs));
                }

                return agendas;
            }

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível pesquisar agendas por nome.", e
            );
        }
    }

    public AgendaVo findByCodigo(long codigo) {

        StringBuilder query = new StringBuilder(
                "SELECT rowid id, nm_agenda nome, "
        ).append("periodo_disponivel FROM agenda ")
                .append("WHERE rowid = ?");

        try (PreparedStatement ps =
                     getConexao().prepareStatement(query.toString())) {

            ps.setLong(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearAgenda(rs);
                }

                return null;
            }

        } catch (SQLException e) {

            throw new TechnicalException(
                    "Não foi possível consultar a agenda pelo código.", e
            );
        }
    }

    private AgendaVo mapearAgenda(ResultSet rs)
            throws SQLException {

        AgendaVo agendaVo = new AgendaVo();

        agendaVo.setRowid(rs.getString("id"));
        agendaVo.setNome(rs.getString("nome"));
        agendaVo.setPeriodoDisponivel(
                rs.getInt("periodo_disponivel")
        );

        return agendaVo;
    }

}
