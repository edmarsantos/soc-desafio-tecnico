package br.com.soc.sistema.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.InputStream;
import java.io.StringReader;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

class StrutsConfiguracaoTest {

    @Test
    void modoDeDesenvolvimentoDeveEstarDesativado() throws Exception {

        DocumentBuilder leitor =
                DocumentBuilderFactory.newInstance().newDocumentBuilder();
        leitor.setEntityResolver(
                (publicId, systemId) -> new InputSource(new StringReader("")));
        XPath xpath = XPathFactory.newInstance().newXPath();
        String constante = "/struts/constant[@name='struts.devMode']";

        try (InputStream arquivo = Action.class.getResourceAsStream("/struts.xml")) {

            Document struts = leitor.parse(arquivo);

            assertEquals("1", xpath.evaluate("count(" + constante + ")", struts));
            assertEquals("false", xpath.evaluate(constante + "/@value", struts));
        }
    }
}
