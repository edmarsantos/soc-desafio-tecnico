package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.InputStream;
import java.io.StringReader;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import br.com.soc.sistema.action.RelatorioCompromissoAction;

class RelatorioCompromissoStrutsIntegrationTest {

    private static final String JSP = "/relatorio/relatorioCompromisso.jsp";

    private Document struts;

    @BeforeEach
    void lerConfiguracaoSemAcessarDtdExterna() throws Exception {

        DocumentBuilder leitor =
                DocumentBuilderFactory.newInstance().newDocumentBuilder();
        leitor.setEntityResolver(
                (publicId, systemId) -> new InputSource(new StringReader("")));

        try (InputStream arquivo =
                     RelatorioCompromissoAction.class.getResourceAsStream("/struts.xml")) {

            struts = leitor.parse(arquivo);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "abrirRelatorioCompromissos, abrir",
            "pesquisarRelatorioCompromissos, pesquisar",
            "exportarRelatorioCompromissos, exportarExcel"
    })
    void deveMapearMetodoEPaginaDoRelatorio(String nome, String metodo)
            throws XPathExpressionException {

        String action = "//action[@name='" + nome + "']";

        assertEquals("1", valor("count(" + action + ")"));
        assertEquals(
                RelatorioCompromissoAction.class.getName(),
                valor(action + "/@class")
        );
        assertEquals(metodo, valor(action + "/@method"));
        assertEquals(JSP, valor(action + "/result[@name='success']"));
        assertEquals(JSP, valor(action + "/result[@name='input']"));
    }

    @Test
    void deveConfigurarDownloadDoArquivoExcel()
            throws XPathExpressionException {

        String resultado = "//action[@name='exportarRelatorioCompromissos']"
                + "/result[@name='excel']";

        assertEquals("stream", valor(resultado + "/@type"));
        assertEquals("arquivoExcel", parametro(resultado, "inputName"));
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                parametro(resultado, "contentType")
        );
        assertEquals(
                "attachment;filename=\"relatorio-compromissos.xlsx\"",
                parametro(resultado, "contentDisposition")
        );
        assertEquals("false", parametro(resultado, "allowCaching"));
    }

    private String parametro(String resultado, String nome)
            throws XPathExpressionException {

        return valor(resultado + "/param[@name='" + nome + "']");
    }

    private String valor(String expressao) throws XPathExpressionException {

        return XPathFactory.newInstance()
                .newXPath()
                .evaluate("normalize-space(" + expressao + ")", struts);
    }
}
