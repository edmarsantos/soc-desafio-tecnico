package br.com.soc.sistema.integration;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.Arguments;

import br.com.soc.sistema.action.RelatorioCompromissoAction;
import br.com.soc.sistema.vo.CompromissoVo;

abstract class RelatorioCompromissoTestSupport extends H2TestSupport {

    static final String INICIO = "2027-01-05";
    static final String FIM = "2027-01-07";
    static final String INICIO_SEM_REGISTROS = "2027-02-01";
    static final String FIM_SEM_REGISTROS = "2027-02-28";

    static final String SEM_REGISTROS =
            "Nenhum compromisso encontrado para o período informado.";
    static final String FILTRO_NAO_INFORMADO =
            "Informe o período do relatório.";

    String nomeJoao;
    String nomeMaria;
    String nomeJose;
    String nomeManha;
    String nomeTarde;
    String nomeIntegral;

    long joao;
    long maria;
    long jose;
    long manha;
    long tarde;
    long integral;

    long registroB;
    long registroC;
    long registroD;
    long registroE;
    long registroF;

    @BeforeEach
    void criarCenarioDeReferencia() throws SQLException {

        nomeJoao = nomeUnico("João Conceição");
        nomeMaria = nomeUnico("Maria");
        nomeJose = nomeUnico("José");
        nomeManha = nomeUnico("Avaliação Clínica Manhã");
        nomeTarde = nomeUnico("Agenda Tarde");
        nomeIntegral = nomeUnico("Agenda Integral");

        joao = inserirFuncionario(nomeJoao);
        maria = inserirFuncionario(nomeMaria);
        jose = inserirFuncionario(nomeJose);
        manha = inserirAgenda(nomeManha, MANHA);
        tarde = inserirAgenda(nomeTarde, TARDE);
        integral = inserirAgenda(nomeIntegral, AMBOS);

        registroF = inserir(maria, tarde, "2027-01-07", "16:00:00");
        inserir(jose, integral, "2027-01-08", "09:00:00");
        registroD = inserir(jose, integral, "2027-01-06", "10:00:00");
        registroC = inserir(maria, tarde, "2027-01-05", "14:00:00");
        inserir(joao, manha, "2027-01-04", "08:00:00");
        registroE = inserir(joao, integral, "2027-01-07", "12:00:00");
        registroB = inserir(joao, manha, "2027-01-05", "08:00:00");
    }

    static Stream<Arguments> filtrosInvalidos() {

        String semInicial = "A data inicial é obrigatória.";
        String semFinal = "A data final é obrigatória.";
        String inicialInvalida = "Informe uma data inicial válida.";
        String finalInvalida = "Informe uma data final válida.";

        return Stream.of(
                Arguments.of(null, FIM, semInicial),
                Arguments.of("", FIM, semInicial),
                Arguments.of("   ", FIM, semInicial),
                Arguments.of(INICIO, null, semFinal),
                Arguments.of(INICIO, "", semFinal),
                Arguments.of(INICIO, "   ", semFinal),
                Arguments.of(null, null, semInicial),
                Arguments.of(FIM, INICIO,
                        "A data inicial não pode ser superior à data final."),
                Arguments.of("05/01/2027", FIM, inicialInvalida),
                Arguments.of(INICIO, "07/01/2027", finalInvalida),
                Arguments.of("2027-02-29", "2027-03-01", inicialInvalida),
                Arguments.of(INICIO, "2027-02-29", finalInvalida)
        );
    }

    long inserir(long idFuncionario, long idAgenda, String data, String horario)
            throws SQLException {

        return inserirCompromisso(
                idFuncionario,
                idAgenda,
                LocalDate.parse(data),
                LocalTime.parse(horario)
        );
    }

    List<Object> linhaB() {

        return linha(registroB, joao, nomeJoao, manha, nomeManha,
                "2027-01-05", "08:00:00");
    }

    List<Object> linhaC() {

        return linha(registroC, maria, nomeMaria, tarde, nomeTarde,
                "2027-01-05", "14:00:00");
    }

    List<Object> linhaD() {

        return linha(registroD, jose, nomeJose, integral, nomeIntegral,
                "2027-01-06", "10:00:00");
    }

    List<Object> linhaE() {

        return linha(registroE, joao, nomeJoao, integral, nomeIntegral,
                "2027-01-07", "12:00:00");
    }

    List<Object> linhaF() {

        return linha(registroF, maria, nomeMaria, tarde, nomeTarde,
                "2027-01-07", "16:00:00");
    }

    List<List<Object>> linhasDoPeriodo() {

        return Arrays.asList(linhaB(), linhaC(), linhaD(), linhaE(), linhaF());
    }

    static List<Object> linha(
            long id,
            long idFuncionario,
            String nomeFuncionario,
            long idAgenda,
            String nomeAgenda,
            String data,
            String horario) {

        return Arrays.<Object>asList(
                String.valueOf(id),
                String.valueOf(idFuncionario),
                nomeFuncionario,
                String.valueOf(idAgenda),
                nomeAgenda,
                LocalDate.parse(data),
                LocalTime.parse(horario)
        );
    }

    static List<List<Object>> linhasDoModelo(List<CompromissoVo> compromissos) {

        return compromissos.stream()
                .map(compromisso -> Arrays.<Object>asList(
                        compromisso.getRowid(),
                        compromisso.getIdFuncionario(),
                        compromisso.getNomeFuncionario(),
                        compromisso.getIdAgenda(),
                        compromisso.getNomeAgenda(),
                        compromisso.getData(),
                        compromisso.getHorario()
                ))
                .collect(Collectors.toList());
    }

    List<List<Object>> linhasDoBanco(long... ids) throws SQLException {

        List<List<Object>> linhas = new ArrayList<>();

        for (long id : ids) {

            List<Object> compromisso = consultar(
                    "SELECT id_funcionario, id_agenda, dt_compromisso, "
                            + "hr_compromisso FROM compromisso WHERE rowid = ?",
                    id
            ).get(0);

            linhas.add(Arrays.asList(
                    String.valueOf(id),
                    String.valueOf(compromisso.get(0)),
                    consultar(
                            "SELECT nm_funcionario FROM funcionario WHERE rowid = ?",
                            compromisso.get(0)
                    ).get(0).get(0),
                    String.valueOf(compromisso.get(1)),
                    consultar(
                            "SELECT nm_agenda FROM agenda WHERE rowid = ?",
                            compromisso.get(1)
                    ).get(0).get(0),
                    ((Date) compromisso.get(2)).toLocalDate(),
                    ((Time) compromisso.get(3)).toLocalTime()
            ));
        }

        return linhas;
    }

    List<List<Object>> estadoDoBanco() throws SQLException {

        List<List<Object>> estado = new ArrayList<>();

        estado.addAll(consultar("SELECT * FROM funcionario ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM agenda ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM compromisso ORDER BY rowid"));

        return estado;
    }

    static RelatorioCompromissoAction novaAction(
            String dataInicial,
            String dataFinal) {

        RelatorioCompromissoAction action = new RelatorioCompromissoAction();
        definirPeriodo(action, dataInicial, dataFinal);

        return action;
    }

    static void definirPeriodo(
            RelatorioCompromissoAction action,
            String dataInicial,
            String dataFinal) {

        action.getFiltrar().setDataInicial(dataInicial);
        action.getFiltrar().setDataFinal(dataFinal);
    }

    static List<String> textos(Collection<String> mensagens) {

        return new ArrayList<>(mensagens);
    }
}
