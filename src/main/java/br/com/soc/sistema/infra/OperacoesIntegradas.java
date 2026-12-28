package br.com.soc.sistema.infra;

public final class OperacoesIntegradas {

    private static final Object MONITOR = new Object();

    private OperacoesIntegradas() {
    }

    public static void executar(Runnable operacao) {

        synchronized (MONITOR) {

            operacao.run();
        }
    }
}
