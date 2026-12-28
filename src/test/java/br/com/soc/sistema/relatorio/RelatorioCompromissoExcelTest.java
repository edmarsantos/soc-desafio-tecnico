package br.com.soc.sistema.relatorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.PaneInformation;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.com.soc.sistema.vo.CompromissoVo;

class RelatorioCompromissoExcelTest {

    private static final double UM_MILISSEGUNDO_EM_DIAS = 1.0 / 86_400_000;

    private final RelatorioCompromissoExcel relatorio =
            new RelatorioCompromissoExcel();

    @Test
    void deveGerarPlanilhaUnicaComCabecalhoEUmaLinhaPorRegistro()
            throws IOException {

        List<CompromissoVo> compromissos = Arrays.asList(
                compromisso("1", "João", "10", "Clínico"),
                compromisso("2", "Maria", "20", "Audiometria"),
                compromisso("3", "José", "30", "Raio X")
        );

        try (XSSFWorkbook workbook = gerarEAbrir(compromissos)) {

            assertEquals(1, workbook.getNumberOfSheets());
            assertEquals("Compromissos", workbook.getSheetName(0));

            XSSFSheet planilha = workbook.getSheetAt(0);

            assertEquals(4, planilha.getPhysicalNumberOfRows());
            assertCabecalho(planilha);
        }
    }

    @Test
    void devePreencherColunasNaOrdemDosRegistrosPreservandoAcentos()
            throws IOException {

        List<CompromissoVo> compromissos = Arrays.asList(
                compromisso("7", "João Conceição", "12", "Avaliação Clínica"),
                compromisso("3", "Ângela Müller", "5", "Saúde Ocupacional – Manhã")
        );

        try (XSSFWorkbook workbook = gerarEAbrir(compromissos)) {

            XSSFSheet planilha = workbook.getSheetAt(0);

            assertTextos(planilha.getRow(1),
                    "7", "João Conceição", "12", "Avaliação Clínica");
            assertTextos(planilha.getRow(2),
                    "3", "Ângela Müller", "5", "Saúde Ocupacional – Manhã");
        }
    }

    @ParameterizedTest
    @CsvSource({
            "2024-03-05, 05/03/2024",
            "2024-02-29, 29/02/2024",
            "2023-12-31, 31/12/2023"
    })
    void deveArmazenarDataEmFormatoNativoDoExcel(
            LocalDate data,
            String textoExibido) throws IOException {

        CompromissoVo compromisso = compromisso("1", "João", "10", "Clínico");
        compromisso.setData(data);

        try (XSSFWorkbook workbook =
                     gerarEAbrir(Collections.singletonList(compromisso))) {

            Cell celula = workbook.getSheetAt(0).getRow(1).getCell(4);

            assertEquals(CellType.NUMERIC, celula.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(celula));
            assertEquals(data.atStartOfDay(), celula.getLocalDateTimeCellValue());
            assertEquals("dd/mm/yyyy", celula.getCellStyle().getDataFormatString());
            assertEquals(textoExibido, textoExibido(celula));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "00:00:00, 0",
            "08:30:15, 30615",
            "12:00:00, 43200",
            "23:59:59, 86399"
    })
    void deveArmazenarHorarioComoFracaoDoDia(
            String horario,
            int segundosDoDia) throws IOException {

        CompromissoVo compromisso = compromisso("1", "João", "10", "Clínico");
        compromisso.setHorario(LocalTime.parse(horario));

        try (XSSFWorkbook workbook =
                     gerarEAbrir(Collections.singletonList(compromisso))) {

            Cell celula = workbook.getSheetAt(0).getRow(1).getCell(5);

            assertEquals(CellType.NUMERIC, celula.getCellType());
            assertEquals(
                    segundosDoDia / 86_400.0,
                    celula.getNumericCellValue(),
                    UM_MILISSEGUNDO_EM_DIAS
            );
            assertEquals("hh:mm:ss", celula.getCellStyle().getDataFormatString());
            assertEquals(horario, textoExibido(celula));
        }
    }

    @Test
    void deveCongelarSomenteALinhaDoCabecalho() throws IOException {

        List<CompromissoVo> compromissos = Collections.singletonList(
                compromisso("1", "João", "10", "Clínico")
        );

        try (XSSFWorkbook workbook = gerarEAbrir(compromissos)) {

            PaneInformation painel =
                    workbook.getSheetAt(0).getPaneInformation();

            assertNotNull(painel);
            assertTrue(painel.isFreezePane());
            assertEquals(1, painel.getHorizontalSplitPosition());
            assertEquals(0, painel.getVerticalSplitPosition());
        }
    }

    @Test
    void deveGerarSomenteCabecalhoParaListaVazia() throws IOException {

        try (XSSFWorkbook workbook =
                     gerarEAbrir(Collections.<CompromissoVo>emptyList())) {

            XSSFSheet planilha = workbook.getSheetAt(0);

            assertEquals(1, planilha.getPhysicalNumberOfRows());
            assertCabecalho(planilha);
        }
    }

    private XSSFWorkbook gerarEAbrir(List<CompromissoVo> compromissos)
            throws IOException {

        byte[] arquivo = relatorio.gerar(compromissos);

        try (ByteArrayInputStream entrada = new ByteArrayInputStream(arquivo)) {

            return new XSSFWorkbook(entrada);
        }
    }

    private static void assertCabecalho(XSSFSheet planilha) {

        assertTextos(
                planilha.getRow(0),
                "Código do Funcionário",
                "Nome do Funcionário",
                "Código da Agenda",
                "Nome da Agenda",
                "Data",
                "Horário"
        );
        assertEquals(6, planilha.getRow(0).getLastCellNum());
    }

    private static void assertTextos(Row linha, String... esperados) {

        for (int i = 0; i < esperados.length; i++) {

            assertEquals(esperados[i], linha.getCell(i).getStringCellValue());
        }
    }

    private static String textoExibido(Cell celula) {

        return new DataFormatter(new Locale("pt", "BR"))
                .formatCellValue(celula);
    }

    private static CompromissoVo compromisso(
            String idFuncionario,
            String nomeFuncionario,
            String idAgenda,
            String nomeAgenda) {

        CompromissoVo compromisso = new CompromissoVo(
                "1",
                idFuncionario,
                idAgenda,
                LocalDate.of(2024, 3, 15),
                LocalTime.of(8, 0)
        );
        compromisso.setNomeFuncionario(nomeFuncionario);
        compromisso.setNomeAgenda(nomeAgenda);

        return compromisso;
    }
}
