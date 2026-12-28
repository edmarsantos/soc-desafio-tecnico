package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import br.com.soc.sistema.soap.WebServiceFuncionarios;
import br.com.soc.sistema.soap.WebServiceFuncionariosImpl;

class WebServiceFuncionariosContratoTest {

    private static final Path WEB_INF = Paths.get("src/main/webapp/WEB-INF");
    private static final String NS_JAXWS =
            "http://java.sun.com/xml/ns/jax-ws/ri/runtime";
    private static final String NS_WEB = "http://xmlns.jcp.org/xml/ns/javaee";

    @Test
    void interfaceDevePublicarServicoNoEstiloRpcLiteral() {

        WebService servico =
                WebServiceFuncionarios.class.getAnnotation(WebService.class);
        SOAPBinding binding =
                WebServiceFuncionarios.class.getAnnotation(SOAPBinding.class);

        assertNotNull(servico);
        assertEquals("", servico.name());
        assertEquals("", servico.targetNamespace());
        assertNotNull(binding);
        assertEquals(SOAPBinding.Style.RPC, binding.style());
        assertEquals(SOAPBinding.Use.LITERAL, binding.use());
    }

    @Test
    void interfaceDevePublicarSomenteAOperacaoBuscarFuncionario() {

        Method[] operacoes = WebServiceFuncionarios.class.getMethods();

        assertEquals(1, operacoes.length);

        Method operacao = operacoes[0];
        WebMethod anotacao = operacao.getAnnotation(WebMethod.class);

        assertEquals("buscarFuncionario", operacao.getName());
        assertEquals(
                Collections.singletonList(String.class),
                Arrays.asList(operacao.getParameterTypes())
        );
        assertEquals(String.class, operacao.getReturnType());
        assertNotNull(anotacao);
        assertFalse(anotacao.exclude());
        assertEquals("", anotacao.operationName());
        assertEquals(0, operacao.getParameterAnnotations()[0].length);
    }

    @Test
    void implementacaoDeveReferenciarAInterfaceDoServico() {

        WebService servico =
                WebServiceFuncionariosImpl.class.getAnnotation(WebService.class);

        assertTrue(WebServiceFuncionarios.class
                .isAssignableFrom(WebServiceFuncionariosImpl.class));
        assertNotNull(servico);
        assertEquals(
                "br.com.soc.sistema.soap.WebServiceFuncionarios",
                servico.endpointInterface()
        );
        assertEquals("", servico.serviceName());
        assertEquals("", servico.portName());
        assertEquals("", servico.targetNamespace());
    }

    @Test
    void sunJaxwsDevePublicarOEndpointEmSoap() throws Exception {

        List<Element> endpoints =
                elementos(lerXml("sun-jaxws.xml"), NS_JAXWS, "endpoint");

        assertEquals(1, endpoints.size());

        Element endpoint = endpoints.get(0);

        assertEquals("WebServiceFuncionariosImpl", endpoint.getAttribute("name"));
        assertEquals(
                "br.com.soc.sistema.soap.WebServiceFuncionariosImpl",
                endpoint.getAttribute("implementation")
        );
        assertEquals("/soap", endpoint.getAttribute("url-pattern"));
    }

    @Test
    void webXmlDeveRegistrarListenerEServletDoJaxWs() throws Exception {

        Document web = lerXml("web.xml");

        assertTrue(textos(web, "listener", "listener-class").contains(
                "com.sun.xml.ws.transport.http.servlet.WSServletContextListener"));
        assertEquals(
                Collections.singletonList(
                        "com.sun.xml.ws.transport.http.servlet.WSServlet"),
                textosDoNome(web, "servlet", "servlet-name", "soap", "servlet-class")
        );
        assertEquals(
                Collections.singletonList("/soap"),
                textosDoNome(web, "servlet-mapping", "servlet-name", "soap", "url-pattern")
        );
    }

    @Test
    void filtroDoStrutsNaoDeveInterceptarOEndpointSoap() throws Exception {

        Document web = lerXml("web.xml");

        assertEquals(
                Collections.singletonList("struts2"),
                textos(web, "filter-mapping", "filter-name")
        );
        assertEquals(
                Collections.singletonList("*.action"),
                textos(web, "filter-mapping", "url-pattern")
        );
        assertTrue(textos(web, "filter-mapping", "servlet-name").isEmpty());
    }

    private static Document lerXml(String arquivo) throws Exception {

        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        fabrica.setNamespaceAware(true);
        fabrica.setExpandEntityReferences(false);
        fabrica.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl", true);
        fabrica.setFeature(
                "http://xml.org/sax/features/external-general-entities", false);
        fabrica.setFeature(
                "http://xml.org/sax/features/external-parameter-entities", false);
        fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        try (InputStream entrada = Files.newInputStream(WEB_INF.resolve(arquivo))) {

            return fabrica.newDocumentBuilder().parse(entrada);
        }
    }

    private static List<String> textos(Document web, String pai, String filho) {

        List<String> textos = new ArrayList<>();

        for (Element elemento : elementos(web, NS_WEB, pai)) {

            textos.addAll(textosDosFilhos(elemento, filho));
        }

        return textos;
    }

    private static List<String> textosDoNome(
            Document web,
            String pai,
            String campoNome,
            String nome,
            String filho) {

        List<String> textos = new ArrayList<>();

        for (Element elemento : elementos(web, NS_WEB, pai)) {

            if (textosDosFilhos(elemento, campoNome).contains(nome)) {

                textos.addAll(textosDosFilhos(elemento, filho));
            }
        }

        return textos;
    }

    private static List<String> textosDosFilhos(Element pai, String filho) {

        List<String> textos = new ArrayList<>();

        for (Element elemento : converter(pai.getElementsByTagNameNS(NS_WEB, filho))) {

            textos.add(elemento.getTextContent().trim());
        }

        return textos;
    }

    private static List<Element> elementos(
            Document documento,
            String namespace,
            String nome) {

        return converter(documento.getElementsByTagNameNS(namespace, nome));
    }

    private static List<Element> converter(NodeList nos) {

        List<Element> elementos = new ArrayList<>();

        for (int i = 0; i < nos.getLength(); i++) {

            elementos.add((Element) nos.item(i));
        }

        return elementos;
    }
}
