package br.com.soc.sistema.exception;

public class RegistroVinculadoException
        extends TechnicalException {

    private static final long serialVersionUID = 1L;

    public RegistroVinculadoException(
            String mensagem,
            Throwable causa) {

        super(mensagem, causa);
    }
}
