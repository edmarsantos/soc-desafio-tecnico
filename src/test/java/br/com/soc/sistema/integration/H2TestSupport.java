package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

import br.com.soc.sistema.dao.FuncionarioDao;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.vo.CompromissoVo;

abstract class H2TestSupport {

    static final int MANHA = 1;
    static final int TARDE = 2;
    static final int AMBOS = 3;

    static final LocalDate DATA = LocalDate.of(2024, 3, 15);
    static final LocalTime OITO_HORAS = LocalTime.of(8, 0);
    static final LocalTime DEZESSEIS_HORAS = LocalTime.of(16, 0);

    private static final String FUNCIONARIO = "funcionario";
    private static final String AGENDA = "agenda";
    private static final String COMPROMISSO = "compromisso";
    private static final List<String> TABELAS =
            Arrays.asList(FUNCIONARIO, AGENDA, COMPROMISSO);

    private static final String URL =
            "jdbc:h2:mem:avaliacao;"
                    + "DB_CLOSE_DELAY=-1;"
                    + "DATABASE_TO_UPPER=false;"
                    + "IFEXISTS=TRUE";

    private final String marcador = UUID.randomUUID().toString();

    private final Map<String, Set<Long>> idsRegistrados = new HashMap<>();

    private Map<String, Map<Long, List<Object>>> estadoInicial;

    @BeforeEach
    void inicializarBancoERegistrarEstado() throws SQLException {

        new FuncionarioDao().close();

        estadoInicial = lerEstadoCompleto();
    }

    @AfterEach
    void removerDadosDoTesteEConferirEstado() throws SQLException {

        if (estadoInicial == null) {
            return;
        }

        Map<String, Map<Long, List<Object>>> estadoFinal = lerEstadoCompleto();
        List<String> naoReconhecidos = descreverNaoReconhecidos(estadoFinal);

        for (long id : idsCriados(COMPROMISSO, estadoFinal)) {

            executar("DELETE FROM compromisso WHERE rowid = ?", id);
        }

        for (long id : idsCriados(FUNCIONARIO, estadoFinal)) {

            executar(
                    "DELETE FROM funcionario WHERE rowid = ? AND NOT EXISTS "
                            + "(SELECT 1 FROM compromisso WHERE id_funcionario = ?)",
                    id,
                    id
            );
        }

        for (long id : idsCriados(AGENDA, estadoFinal)) {

            executar(
                    "DELETE FROM agenda WHERE rowid = ? AND NOT EXISTS "
                            + "(SELECT 1 FROM compromisso WHERE id_agenda = ?)",
                    id,
                    id
            );
        }

        Map<String, Map<Long, List<Object>>> estadoAposLimpeza =
                lerEstadoCompleto();

        assertAll(
                () -> assertEquals(estadoInicial, estadoAposLimpeza),
                () -> assertEquals(Collections.emptyList(), naoReconhecidos)
        );
    }

    String nomeUnico(String prefixo) {

        return prefixo + " " + marcador;
    }

    long inserirFuncionario(String nome) throws SQLException {

        return inserir(
                FUNCIONARIO,
                "INSERT INTO funcionario (nm_funcionario) VALUES (?)",
                nome
        );
    }

    long inserirAgenda(String nome, Integer periodo) throws SQLException {

        return inserir(
                AGENDA,
                "INSERT INTO agenda (nm_agenda, periodo_disponivel) VALUES (?, ?)",
                nome,
                periodo
        );
    }

    long inserirCompromisso(
            Long idFuncionario,
            Long idAgenda,
            LocalDate data,
            LocalTime horario) throws SQLException {

        return inserir(
                COMPROMISSO,
                "INSERT INTO compromisso "
                        + "(id_funcionario, id_agenda, dt_compromisso, hr_compromisso) "
                        + "VALUES (?, ?, ?, ?)",
                idFuncionario,
                idAgenda,
                data,
                horario
        );
    }

    long idDeFuncionarioInexistente() throws SQLException {

        long id = inserirFuncionario(nomeUnico("Removido"));
        executar("DELETE FROM funcionario WHERE rowid = ?", id);
        assertFalse(existeFuncionario(id));

        return id;
    }

    long idDeAgendaInexistente() throws SQLException {

        long id = inserirAgenda(nomeUnico("Removida"), AMBOS);
        executar("DELETE FROM agenda WHERE rowid = ?", id);
        assertFalse(existeAgenda(id));

        return id;
    }

    long idDeCompromissoInexistente(long idFuncionario, long idAgenda)
            throws SQLException {

        long id = inserirCompromisso(idFuncionario, idAgenda, DATA, OITO_HORAS);
        executar("DELETE FROM compromisso WHERE rowid = ?", id);
        assertFalse(existeCompromisso(id));

        return id;
    }

    List<Long> idsDeFuncionariosComNome(String nome) throws SQLException {

        return consultarIds(
                "SELECT rowid FROM funcionario WHERE nm_funcionario = ?", nome
        );
    }

    List<Long> idsDeAgendasComNome(String nome) throws SQLException {

        return consultarIds("SELECT rowid FROM agenda WHERE nm_agenda = ?", nome);
    }

    List<Long> idsDeCompromissosDoFuncionario(long id) throws SQLException {

        return consultarIds(
                "SELECT rowid FROM compromisso WHERE id_funcionario = ? ORDER BY rowid",
                id
        );
    }

    List<Long> idsDeCompromissosDaAgenda(long id) throws SQLException {

        return consultarIds(
                "SELECT rowid FROM compromisso WHERE id_agenda = ? ORDER BY rowid",
                id
        );
    }

    boolean existeFuncionario(long id) throws SQLException {

        return !consultar("SELECT rowid FROM funcionario WHERE rowid = ?", id).isEmpty();
    }

    boolean existeAgenda(long id) throws SQLException {

        return !consultar("SELECT rowid FROM agenda WHERE rowid = ?", id).isEmpty();
    }

    boolean existeCompromisso(long id) throws SQLException {

        return !consultar("SELECT rowid FROM compromisso WHERE rowid = ?", id).isEmpty();
    }

    void assertFuncionarioPersistido(long id, String nome) throws SQLException {

        assertEquals(
                linhaUnica(nome),
                consultar("SELECT nm_funcionario FROM funcionario WHERE rowid = ?", id)
        );
    }

    void assertAgendaPersistida(long id, String nome, int periodo)
            throws SQLException {

        assertEquals(
                linhaUnica(nome, periodo),
                consultar(
                        "SELECT nm_agenda, periodo_disponivel FROM agenda WHERE rowid = ?",
                        id
                )
        );
    }

    void assertCompromissoPersistido(
            long id,
            long idFuncionario,
            long idAgenda,
            LocalDate data,
            LocalTime horario) throws SQLException {

        assertEquals(
                linhaUnica(
                        idFuncionario,
                        idAgenda,
                        Date.valueOf(data),
                        Time.valueOf(horario)
                ),
                consultar(
                        "SELECT id_funcionario, id_agenda, dt_compromisso, "
                                + "hr_compromisso FROM compromisso WHERE rowid = ?",
                        id
                )
        );
    }

    List<List<Object>> consultar(String sql, Object... parametros)
            throws SQLException {

        try (Connection conexao = abrirConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            preencher(ps, parametros);

            try (ResultSet rs = ps.executeQuery()) {

                List<List<Object>> linhas = new ArrayList<>();

                while (rs.next()) {

                    List<Object> linha = new ArrayList<>();

                    for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {

                        linha.add(rs.getObject(i));
                    }

                    linhas.add(linha);
                }

                return linhas;
            }
        }
    }

    int executar(String sql, Object... parametros) throws SQLException {

        try (Connection conexao = abrirConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            preencher(ps, parametros);

            return ps.executeUpdate();
        }
    }

    static Connection abrirConexao() throws SQLException {

        return DriverManager.getConnection(URL);
    }

    static CompromissoVo compromissoVo(
            Long id,
            long idFuncionario,
            long idAgenda,
            LocalDate data,
            LocalTime horario) {

        return new CompromissoVo(
                id == null ? null : String.valueOf(id),
                String.valueOf(idFuncionario),
                String.valueOf(idAgenda),
                data,
                horario
        );
    }

    static List<Long> idsDosCompromissos(List<CompromissoVo> compromissos) {

        return compromissos.stream()
                .map(compromisso -> Long.valueOf(compromisso.getRowid()))
                .collect(Collectors.toList());
    }

    static void assertErroDeNegocio(String mensagem, Executable operacao) {

        BusinessException erro = assertThrows(BusinessException.class, operacao);

        assertEquals(mensagem, erro.getMessage());
    }

    static void assertViolacao(
            String sqlState,
            String identificador,
            Executable operacao) {

        SQLException erro = assertThrows(SQLException.class, operacao);

        assertEquals(sqlState, erro.getSQLState());
        assertTrue(
                erro.getMessage().contains(identificador),
                erro.getMessage()
        );
    }

    private long inserir(String tabela, String sql, Object... parametros)
            throws SQLException {

        try (Connection conexao = abrirConexao();
             PreparedStatement ps = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencher(ps, parametros);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {

                assertTrue(chaves.next());

                long id = chaves.getLong(1);
                registrados(tabela).add(id);

                return id;
            }
        }
    }

    private List<Long> consultarIds(String sql, Object parametro)
            throws SQLException {

        return consultar(sql, parametro).stream()
                .map(linha -> (Long) linha.get(0))
                .collect(Collectors.toList());
    }

    private Set<Long> idsCriados(
            String tabela,
            Map<String, Map<Long, List<Object>>> estadoFinal) {

        Set<Long> ids = new TreeSet<>(estadoFinal.get(tabela).keySet());
        ids.addAll(registrados(tabela));
        ids.removeAll(estadoInicial.get(tabela).keySet());

        return ids;
    }

    private List<String> descreverNaoReconhecidos(
            Map<String, Map<Long, List<Object>>> estadoFinal) {

        List<String> naoReconhecidos = new ArrayList<>();

        for (String tabela : TABELAS) {

            for (long id : idsCriados(tabela, estadoFinal)) {

                List<Object> linha = estadoFinal.get(tabela).get(id);

                if (linha != null
                        && !registrados(tabela).contains(id)
                        && !pertenceAoTeste(tabela, linha, estadoFinal)) {

                    naoReconhecidos.add(tabela + " " + linha);
                }
            }
        }

        return naoReconhecidos;
    }

    private boolean pertenceAoTeste(
            String tabela,
            List<Object> linha,
            Map<String, Map<Long, List<Object>>> estadoFinal) {

        if (COMPROMISSO.equals(tabela)) {

            return idsCriados(FUNCIONARIO, estadoFinal).contains(linha.get(1))
                    && idsCriados(AGENDA, estadoFinal).contains(linha.get(2));
        }

        return String.valueOf(linha.get(1)).contains(marcador);
    }

    private Set<Long> registrados(String tabela) {

        return idsRegistrados.computeIfAbsent(tabela, chave -> new TreeSet<>());
    }

    private Map<String, Map<Long, List<Object>>> lerEstadoCompleto()
            throws SQLException {

        Map<String, Map<Long, List<Object>>> estado = new LinkedHashMap<>();

        for (String tabela : TABELAS) {

            Map<Long, List<Object>> linhas = new LinkedHashMap<>();

            for (List<Object> linha : consultar(
                    "SELECT * FROM " + tabela + " ORDER BY rowid")) {

                linhas.put((Long) linha.get(0), linha);
            }

            estado.put(tabela, linhas);
        }

        return estado;
    }

    private static List<List<Object>> linhaUnica(Object... valores) {

        List<List<Object>> linhas = new ArrayList<>();
        linhas.add(Arrays.asList(valores));

        return linhas;
    }

    private static void preencher(PreparedStatement ps, Object... parametros)
            throws SQLException {

        for (int i = 0; i < parametros.length; i++) {

            ps.setObject(i + 1, parametros[i]);
        }
    }
}
