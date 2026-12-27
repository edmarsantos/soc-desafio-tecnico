<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ taglib prefix="s" uri="/struts-tags" %>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <title>
        <s:text name="label.titulo.pagina.cadastro"/>
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/css/bootstrap.min.css">

</head>

<body class="bg-secondary">

<div class="container">

    <s:if test="hasActionErrors()">

        <div class="alert alert-danger mt-3"
             role="alert">

            <s:actionerror/>

        </div>

    </s:if>

    <s:if test="hasFieldErrors()">

        <div class="alert alert-danger mt-3"
             role="alert">

            <s:fielderror/>

        </div>

    </s:if>

    <s:if test="edicao">

        <s:set var="acaoFormulario"
               value="'atualizarCompromissos'"/>

    </s:if>

    <s:else>

        <s:set var="acaoFormulario"
               value="'novoCompromissos'"/>

    </s:else>

    <s:form action="%{#acaoFormulario}"
            method="post">

        <div class="card mt-5">

            <div class="card-header">

                <div class="row">

                    <div class="col-sm-5">

                        <s:url action="todosCompromissos"
                               var="todos"
                               includeParams="none"/>

                        <a href="${todos}"
                           class="btn btn-success">

                            <s:text name="label.menu.compromissos"/>

                        </a>

                    </div>

                    <div class="col-sm">

                        <h5 class="card-title">

                            <s:if test="edicao">

                                <s:text name="label.titulo.pagina.edicao"/>

                            </s:if>

                            <s:else>

                                <s:text name="label.titulo.pagina.nova"/>

                            </s:else>

                        </h5>

                    </div>

                </div>

            </div>

            <div class="card-body">

                <div class="row align-items-center">

                    <label for="id"
                           class="col-sm-2 col-form-label">

                        <s:text name="label.codigo"/>:

                    </label>

                    <div class="col-sm-2">

                        <s:textfield
                                id="id"
                                cssClass="form-control"
                                name="compromissoVo.rowid"
                                readonly="true"/>

                    </div>

                </div>

                <div class="row align-items-center mt-3">

                    <label for="funcionario"
                           class="col-sm-2 col-form-label">

                        <s:text name="label.funcionario"/>:

                    </label>

                    <div class="col-sm-5">

                        <s:select
                                id="funcionario"
                                cssClass="form-select"
                                name="compromissoVo.idFuncionario"
                                list="listaFuncionarios"
                                listKey="rowid"
                                listValue="nome"
                                headerKey=""
                                headerValue="%{getText('label.selecione.funcionario')}"
                                value="compromissoVo.idFuncionario"/>

                    </div>

                </div>

                <div class="row align-items-center mt-3">

                    <label for="agenda"
                           class="col-sm-2 col-form-label">

                        <s:text name="label.agenda"/>:

                    </label>

                    <div class="col-sm-5">

                        <s:select
                                id="agenda"
                                cssClass="form-select"
                                name="compromissoVo.idAgenda"
                                list="listaAgendas"
                                listKey="rowid"
                                listValue="nome"
                                headerKey=""
                                headerValue="%{getText('label.selecione.agenda')}"
                                value="compromissoVo.idAgenda"/>

                    </div>

                </div>

                <div class="row align-items-center mt-3">

                    <label for="data"
                           class="col-sm-2 col-form-label">

                        <s:text name="label.data"/>:

                    </label>

                    <div class="col-sm-3">

                        <s:textfield
                                id="data"
                                type="date"
                                cssClass="form-control"
                                name="dataFormulario"/>

                    </div>

                </div>

                <div class="row align-items-center mt-3">

                    <label for="horario"
                           class="col-sm-2 col-form-label">

                        <s:text name="label.horario"/>:

                    </label>

                    <div class="col-sm-3">

                        <s:textfield
                                id="horario"
                                type="time"
                                step="1"
                                cssClass="form-control"
                                name="horarioFormulario"/>

                    </div>

                </div>

            </div>

            <div class="card-footer">

                <div class="form-row">

                    <button type="submit"
                            class="btn btn-primary col-sm-4 offset-sm-1">

                        <s:text name="label.salvar"/>

                    </button>

                    <s:if test="edicao">

                        <s:url action="editarCompromissos"
                               var="limparFormulario"
                               includeParams="none">

                            <s:param name="compromissoVo.rowid"
                                     value="compromissoVo.rowid"/>

                        </s:url>

                    </s:if>

                    <s:else>

                        <s:url action="novoCompromissos"
                               var="limparFormulario"
                               includeParams="none"/>

                    </s:else>

                    <a href="${limparFormulario}"
                       class="btn btn-secondary col-sm-4 offset-sm-2">

                        <s:text name="label.limpar.formulario"/>

                    </a>

                </div>

            </div>

        </div>

    </s:form>

</div>

<script src="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/js/bootstrap.bundle.min.js">
</script>

</body>

</html>