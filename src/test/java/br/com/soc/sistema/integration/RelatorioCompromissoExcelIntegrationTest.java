package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.soc.sistema.action.RelatorioCompromissoAction;
import br.com.soc.sistema.business.CompromissoBusiness;

class RelatorioCompromissoExcelIntegrationTest
        extends RelatorioCompromissoTestSupport {

    private static final double SEGUNDOS_DO_DIA = 86_400.0;
    private static final double UM_MILISSEGUNDO_EM_DIAS = 1.0 / 86_400_000;

    private static final List<String> CABECALHO = Arrays.asList(
            "Código do Funcionário",
            "Nome do Funcionário",
            "Código da Agenda",
            "Nome da Agenda",
            "Data",
            "Horário"
    );

    @Test
    void deveExportarDadosIguaisAosDoBancoEDoModeloSemPesquisaAnterior()
            throws IOException, SQLException {

        RelatorioCompromissoAction action = novaAction(INICIO, FIM);

        assertEquals("excel", action.exportarExcel());

        assertTrue(action.isPesquisado());
        assertEquals(5, action.getTotalCompromissos());
        assertFalse(action.hasActionErrors());
        assertFalse(action.hasActionMessages());
        assertEquals(linhasDoPeriodo(), linhasDoBanco(
                registroB, registroC, registroD, registroE, registroF));
        assertEquals(linhasDoPeriodo(), linhasDoModelo(action.getCompromissos()));
        assertEquals(semCodigoDoCompromisso(linhasDoPeriodo()), lerPlanilha(action));
    }

    @Test
    void deveExportarDataEHorarioComTiposEFormatosNativosDoExcel()
            throws IOException {

        RelatorioCompromissoAction action = novaAction(INICIO, INICIO);
        action.exportarExcel();

        try (InputStream arquivo = action.getArquivoExcel();
             XSSFWorkbook workbook = new XSSFWorkbook(arquivo)) {

            Row linha = workbook.getSheetAt(0).getRow(2);
            Cell data = linha.getCell(4);
            Cell horario = linha.getCell(5);

            for (int coluna = 0; coluna < 4; coluna++) {

                assertEquals(CellType.STRING, linha.getCell(coluna).getCellType());
            }

            assertEquals(CellType.NUMERIC, data.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(data));
            assertEquals("dd/mm/yyyy", data.getCellStyle().getDataFormatString());
            assertEquals(CellType.NUMERIC, horario.getCellType());
            assertEquals("hh:mm:ss", horario.getCellStyle().getDataFormatString());
            assertEquals(
                    14 / 24.0,
                    horario.getNumericCellValue(),
                    UM_MILISSEGUNDO_EM_DIAS
            );
        }
    }

    @Test
    void naoDeveGerarArquivoParaPeriodoSemCompromissos() throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();
        RelatorioCompromissoAction action =
                novaAction(INICIO_SEM_REGISTROS, FIM_SEM_REGISTROS);

        assertEquals("success", action.exportarExcel());

        assertTrue(action.isPesquisado());
        assertSemCompromissosNemArquivo(action);
        assertFalse(action.hasActionErrors());
        assertEquals(
                Collections.singletonList(SEM_REGISTROS),
                textos(action.getActionMessages())
        );
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    @ParameterizedTest(name = "[{index}] de {0} até {1}: {2}")
    @MethodSource("filtrosInvalidos")
    void naoDeveGerarArquivoComFiltroInvalido(
            String dataInicial,
            String dataFinal,
            String mensagem) throws SQLException {

        assertExportacaoRejeitada(novaAction(dataInicial, dataFinal), mensagem);
    }

    @Test
    void naoDeveGerarArquivoComFiltroNulo() throws SQLException {

        RelatorioCompromissoAction action = new RelatorioCompromissoAction();
        action.setFiltrar(null);

        assertExportacaoRejeitada(action, FILTRO_NAO_INFORMADO);
    }

    @ParameterizedTest(name = "nova exportação de {0} até {1}")
    @CsvSource({
            "2027-01-07, 2027-01-05",
            "2027-02-01, 2027-02-28"
    })
    void deveDescartarArquivoAnteriorQuandoNovaExportacaoNaoGerarArquivo(
            String dataInicial,
            String dataFinal) {

        RelatorioCompromissoAction action = novaAction(INICIO, FIM);
        assertEquals("excel", action.exportarExcel());
        assertNotNull(action.getArquivoExcel());

        definirPeriodo(action, dataInicial, dataFinal);

        assertEquals("success", action.exportarExcel());
        assertSemCompromissosNemArquivo(action);
    }

    @Test
    void deveExportarEstadoAtualizadoAposInclusaoAlteracaoEExclusao()
            throws IOException, SQLException {

        CompromissoBusiness business = new CompromissoBusiness();
        String nomeNova = nomeUnico("Audiometria");
        long nova = inserirAgenda(nomeNova, AMBOS);
        assertEquals(
                semCodigoDoCompromisso(linhasDoPeriodo()),
                exportar(INICIO, FIM)
        );

        business.salvarCompromisso(compromissoVo(
                null, maria, nova, LocalDate.of(2027, 1, 6), LocalTime.of(7, 45)));
        business.atualizarCompromisso(compromissoVo(
                registroB, joao, manha,
                LocalDate.of(2027, 1, 5), LocalTime.of(11, 59, 59)));
        business.excluirCompromisso(String.valueOf(registroD));

        long incluido = idsDeCompromissosDaAgenda(nova).get(0);
        assertEquals(
                semCodigoDoCompromisso(Arrays.asList(
                        linha(registroB, joao, nomeJoao, manha, nomeManha,
                                "2027-01-05", "11:59:59"),
                        linhaC(),
                        linha(incluido, maria, nomeMaria, nova, nomeNova,
                                "2027-01-06", "07:45:00"),
                        linhaE(),
                        linhaF()
                )),
                exportar(INICIO, FIM)
        );
    }

    @Test
    void exportacoesRepetidasDevemSerIguaisENaoAlterarOBanco()
            throws IOException, SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();

        List<List<Object>> primeira = exportar(INICIO, FIM);
        List<List<Object>> segunda = exportar(INICIO, FIM);

        assertEquals(semCodigoDoCompromisso(linhasDoPeriodo()), primeira);
        assertEquals(primeira, segunda);
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    private void assertExportacaoRejeitada(
            RelatorioCompromissoAction action,
            String mensagem) throws SQLException {

        List<List<Object>> estadoAnterior = estadoDoBanco();

        assertEquals("success", action.exportarExcel());

        assertFalse(action.isPesquisado());
        assertSemCompromissosNemArquivo(action);
        assertEquals(
                Collections.singletonList(mensagem),
                textos(action.getActionErrors())
        );
        assertEquals(estadoAnterior, estadoDoBanco());
    }

    private static void assertSemCompromissosNemArquivo(
            RelatorioCompromissoAction action) {

        assertTrue(action.getCompromissos().isEmpty());
        assertEquals(0, action.getTotalCompromissos());
        assertNull(action.getArquivoExcel());
    }

    private static List<List<Object>> exportar(
            String dataInicial,
            String dataFinal) throws IOException {

        RelatorioCompromissoAction action = novaAction(dataInicial, dataFinal);
        assertEquals("excel", action.exportarExcel());

        return lerPlanilha(action);
    }

    private static List<List<Object>> lerPlanilha(
            RelatorioCompromissoAction action) throws IOException {

        try (InputStream arquivo = action.getArquivoExcel();
             XSSFWorkbook workbook = new XSSFWorkbook(arquivo)) {

            assertEquals(1, workbook.getNumberOfSheets());

            XSSFSheet planilha = workbook.getSheetAt(0);
            assertEquals("Compromissos", planilha.getSheetName());
            assertEquals(CABECALHO, lerCabecalho(planilha.getRow(0)));
            assertEquals(
                    planilha.getLastRowNum() + 1,
                    planilha.getPhysicalNumberOfRows()
            );

            List<List<Object>> linhas = new ArrayList<>();

            for (int i = 1; i <= planilha.getLastRowNum(); i++) {

                linhas.add(lerLinha(planilha.getRow(i)));
            }

            return linhas;
        }
    }

    private static List<String> lerCabecalho(Row linha) {

        List<String> textos = new ArrayList<>();
        linha.forEach(celula -> textos.add(celula.getStringCellValue()));

        return textos;
    }

    private static List<Object> lerLinha(Row linha) {

        assertEquals(6, linha.getLastCellNum());

        return Arrays.asList(
                linha.getCell(0).getStringCellValue(),
                linha.getCell(1).getStringCellValue(),
                linha.getCell(2).getStringCellValue(),
                linha.getCell(3).getStringCellValue(),
                linha.getCell(4).getLocalDateTimeCellValue().toLocalDate(),
                lerHorario(linha.getCell(5))
        );
    }

    private static LocalTime lerHorario(Cell celula) {

        double fracao = celula.getNumericCellValue();
        long segundos = Math.round(fracao * SEGUNDOS_DO_DIA);

        assertEquals(segundos / SEGUNDOS_DO_DIA, fracao, UM_MILISSEGUNDO_EM_DIAS);

        return LocalTime.ofSecondOfDay(segundos);
    }

    private static List<List<Object>> semCodigoDoCompromisso(
            List<List<Object>> linhas) {

        return linhas.stream()
                .map(linha -> linha.subList(1, linha.size()))
                .collect(Collectors.toList());
    }
}
