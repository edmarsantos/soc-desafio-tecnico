<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%@ taglib prefix="s" uri="/struts-tags" %>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <title>
        <s:text name="label.titulo.pagina.relatorio"/>
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/css/bootstrap.min.css">

</head>

<body class="bg-secondary">

<div class="container">

    <%@ include file="/WEB-INF/jsp/menu.jspf" %>

    <!-- Mensagens de erro -->

    <s:if test="hasActionErrors()">

        <div class="alert alert-danger mt-3" role="alert">

            <s:actionerror/>

        </div>

    </s:if>

    <!-- Mensagens informativas -->

    <s:if test="hasActionMessages()">

        <div class="alert alert-info mt-3" role="alert">

            <s:actionmessage/>

        </div>

    </s:if>

    <!-- Filtros do relatório -->

    <div class="card mt-4 mb-3">

        <div class="card-header text-center">

            <h5 class="mb-0">

                <s:text name="label.titulo.pagina.relatorio"/>

            </h5>

        </div>

        <div class="card-body">

            <s:form action="pesquisarRelatorioCompromissos"
                    method="post"
                    theme="simple">

                <div class="row g-3 align-items-end">

                    <div class="col-md-4">

                        <label for="dataInicial"
                               class="form-label">

                            <s:text name="label.data.inicial"/>

                        </label>

                        <s:textfield
                                id="dataInicial"
                                name="filtrar.dataInicial"
                                type="date"
                                cssClass="form-control"/>

                    </div>

                    <div class="col-md-4">

                        <label for="dataFinal"
                               class="form-label">

                            <s:text name="label.data.final"/>

                        </label>

                        <s:textfield
                                id="dataFinal"
                                name="filtrar.dataFinal"
                                type="date"
                                cssClass="form-control"/>

                    </div>

                    <div class="col-md-4">

                        <button type="submit"
                                class="btn btn-primary">

                            <s:text name="label.pesquisar"/>

                        </button>

                        <s:url action="abrirRelatorioCompromissos"
                               var="limparRelatorio"
                               includeParams="none"/>

                        <a href="${limparRelatorio}"
                           class="btn btn-secondary">

                            <s:text name="label.limpar"/>

                        </a>

                    </div>

                </div>

            </s:form>

        </div>

    </div>

    <!-- Resultado da pesquisa -->

    <s:if test="pesquisado">

        <div class="card mb-3">

            <div class="card-header">

                <strong>

                    <s:text name="label.total.compromissos"/>:

                    <s:property value="totalCompromissos"/>

                </strong>

            </div>

            <s:if test="totalCompromissos > 0">

                <!-- Exportação do relatório -->

                <div class="p-3 d-flex justify-content-end">

                    <s:form action="exportarRelatorioCompromissos"
                            method="post"
                            theme="simple">

                        <s:hidden name="filtrar.dataInicial"
                                  id="exportarDataInicial"/>

                        <s:hidden name="filtrar.dataFinal"
                                  id="exportarDataFinal"/>

                        <button type="submit"
                                class="btn btn-success">

                            <s:text name="label.exportar.excel"/>

                        </button>

                    </s:form>

                </div>

                <div class="table-responsive">

                    <table class="table table-light table-striped
                                  align-middle mb-0">

                        <thead>

                        <tr>

                            <th>
                                <s:text name="label.codigo.funcionario"/>
                            </th>

                            <th>
                                <s:text name="label.nome.funcionario"/>
                            </th>

                            <th>
                                <s:text name="label.codigo.agenda"/>
                            </th>

                            <th>
                                <s:text name="label.nome.agenda"/>
                            </th>

                            <th>
                                <s:text name="label.data"/>
                            </th>

                            <th>
                                <s:text name="label.horario"/>
                            </th>

                        </tr>

                        </thead>

                        <tbody>

                        <s:iterator value="compromissos">

                            <tr>

                                <td>
                                    <s:property value="idFuncionario"
                                                escapeHtml="true"/>
                                </td>

                                <td>
                                    <s:property value="nomeFuncionario"
                                                escapeHtml="true"/>
                                </td>

                                <td>
                                    <s:property value="idAgenda"
                                                escapeHtml="true"/>
                                </td>

                                <td>
                                    <s:property value="nomeAgenda"
                                                escapeHtml="true"/>
                                </td>

                                <td>
                                    <s:property value="dataFormatada"
                                                escapeHtml="true"/>
                                </td>

                                <td>
                                    <s:property value="horarioFormatado"
                                                escapeHtml="true"/>
                                </td>

                            </tr>

                        </s:iterator>

                        </tbody>

                    </table>

                </div>

            </s:if>

        </div>

    </s:if>

</div>

<script src="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/js/bootstrap.bundle.min.js">
</script>

</body>

</html>