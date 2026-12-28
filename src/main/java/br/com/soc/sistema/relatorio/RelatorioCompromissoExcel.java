package br.com.soc.sistema.relatorio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import br.com.soc.sistema.vo.CompromissoVo;

public class RelatorioCompromissoExcel {

    private static final String[] CABECALHOS = {
            "Código do Funcionário",
            "Nome do Funcionário",
            "Código da Agenda",
            "Nome da Agenda",
            "Data",
            "Horário"
    };

    public byte[] gerar(List<CompromissoVo> compromissos)
            throws IOException {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Sheet planilha =
                    workbook.createSheet("Compromissos");

            CellStyle estiloCabecalho =
                    criarEstiloCabecalho(workbook);

            CellStyle estiloData =
                    workbook.createCellStyle();

            estiloData.setDataFormat(
                    workbook.createDataFormat()
                            .getFormat("dd/mm/yyyy")
            );

            CellStyle estiloHorario =
                    workbook.createCellStyle();

            estiloHorario.setDataFormat(
                    workbook.createDataFormat()
                            .getFormat("hh:mm:ss")
            );

            criarCabecalho(planilha, estiloCabecalho);

            int numeroLinha = 1;

            for (CompromissoVo compromisso : compromissos) {

                Row linha = planilha.createRow(numeroLinha++);

                linha.createCell(0).setCellValue(
                        compromisso.getIdFuncionario()
                );

                linha.createCell(1).setCellValue(
                        compromisso.getNomeFuncionario()
                );

                linha.createCell(2).setCellValue(
                        compromisso.getIdAgenda()
                );

                linha.createCell(3).setCellValue(
                        compromisso.getNomeAgenda()
                );

                Cell celulaData = linha.createCell(4);

                celulaData.setCellValue(
                        compromisso.getData()
                );

                celulaData.setCellStyle(estiloData);

                Cell celulaHorario = linha.createCell(5);

                celulaHorario.setCellValue(
                        compromisso.getHorario().toNanoOfDay()
                                / 86_400_000_000_000.0
                );

                celulaHorario.setCellStyle(estiloHorario);
            }

            ajustarColunas(planilha);

            planilha.createFreezePane(0, 1);

            workbook.write(output);

            return output.toByteArray();
        }
    }

    private void criarCabecalho(
            Sheet planilha,
            CellStyle estilo) {

        Row linha = planilha.createRow(0);

        for (int i = 0; i < CABECALHOS.length; i++) {

            Cell celula = linha.createCell(i);

            celula.setCellValue(CABECALHOS[i]);
            celula.setCellStyle(estilo);
        }
    }

    private CellStyle criarEstiloCabecalho(
            Workbook workbook) {

        Font fonte = workbook.createFont();

        fonte.setBold(true);
        fonte.setColor(IndexedColors.WHITE.getIndex());

        CellStyle estilo = workbook.createCellStyle();

        estilo.setFont(fonte);

        estilo.setFillForegroundColor(
                IndexedColors.DARK_BLUE.getIndex()
        );

        estilo.setFillPattern(
                FillPatternType.SOLID_FOREGROUND
        );

        return estilo;
    }

    private void ajustarColunas(Sheet planilha) {

        planilha.setColumnWidth(0, 25 * 256);
        planilha.setColumnWidth(1, 40 * 256);
        planilha.setColumnWidth(2, 22 * 256);
        planilha.setColumnWidth(3, 40 * 256);
        planilha.setColumnWidth(4, 15 * 256);
        planilha.setColumnWidth(5, 15 * 256);
    }
}