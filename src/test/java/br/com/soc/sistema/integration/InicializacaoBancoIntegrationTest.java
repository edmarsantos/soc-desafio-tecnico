package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class InicializacaoBancoIntegrationTest {

    @TempDir
    Path pasta;

    @ParameterizedTest
    @ValueSource(strings = {"funcionario", "agenda"})
    void pesquisaPorIdInvalidoNaoDeveInicializarOBanco(String modulo)
            throws Exception {

        Path saida = pasta.resolve("saida.txt");
        ProcessBuilder jvm = new ProcessBuilder(
                Paths.get(System.getProperty("java.home"), "bin", "java").toString(),
                InicializacaoBancoVerificador.class.getName(),
                modulo
        );
        jvm.environment().put("CLASSPATH", System.getProperty("java.class.path"));
        jvm.redirectErrorStream(true);
        jvm.redirectOutput(saida.toFile());

        Process processo = jvm.start();

        try {
            assertTrue(processo.waitFor(60, TimeUnit.SECONDS));
        } finally {
            processo.destroyForcibly().waitFor();
        }

        String texto = new String(Files.readAllBytes(saida));

        assertEquals(
                Arrays.asList(
                        "inicio=false",
                        "rejeitados=8",
                        "aposInvalidos=false",
                        "aposValido=true"
                ),
                Arrays.asList(texto.trim().split("\\R")),
                texto
        );
        assertEquals(0, processo.exitValue());
    }
}
