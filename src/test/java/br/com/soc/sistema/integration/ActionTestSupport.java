package br.com.soc.sistema.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.ServletActionContext;
import org.junit.jupiter.api.AfterEach;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

abstract class ActionTestSupport extends H2TestSupport {

    @AfterEach
    void removerContextoDoStruts() {

        ActionContext.setContext(null);
    }

    static void simularRequisicao(String metodoHttp) {

        HttpServletRequest requisicao = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, metodo, argumentos) -> {

                    if ("getMethod".equals(metodo.getName())) {
                        return metodoHttp;
                    }

                    throw new UnsupportedOperationException(metodo.getName());
                }
        );

        ActionContext.setContext(new ActionContext(new HashMap<>()));
        ServletActionContext.setRequest(requisicao);
    }

    static void simularNomeDaAction(String nome) {

        ActionContext contexto = new ActionContext(new HashMap<>());
        contexto.setName(nome);
        ActionContext.setContext(contexto);
    }

    static void assertSemMensagens(ActionSupport action) {

        assertFalse(action.hasActionErrors());
        assertFalse(action.hasActionMessages());
    }

    static void assertSomenteErro(String mensagem, ActionSupport action) {

        assertEquals(
                Collections.singletonList(mensagem),
                new ArrayList<>(action.getActionErrors())
        );
        assertFalse(action.hasActionMessages());
    }

    static void assertSomenteAviso(String mensagem, ActionSupport action) {

        assertEquals(
                Collections.singletonList(mensagem),
                new ArrayList<>(action.getActionMessages())
        );
        assertFalse(action.hasActionErrors());
    }

    List<List<Object>> estadoDoBanco() throws SQLException {

        List<List<Object>> estado = new ArrayList<>();

        estado.addAll(consultar("SELECT * FROM funcionario ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM agenda ORDER BY rowid"));
        estado.addAll(consultar("SELECT * FROM compromisso ORDER BY rowid"));

        return estado;
    }
}
