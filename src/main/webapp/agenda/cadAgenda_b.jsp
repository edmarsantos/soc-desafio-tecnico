<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <title>
        <s:text name="label.titulo.pagina.consulta"/>
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/css/bootstrap.min.css">

</head>

<body class="bg-secondary">

<div class="container">
 <%@ include file="/WEB-INF/jsp/menu.jspf" %>
    <s:if test="hasActionErrors()">

        <div class="alert alert-danger mt-3" role="alert">
            <s:actionerror/>
        </div>

    </s:if>

    <s:if test="hasFieldErrors()">

        <div class="alert alert-danger mt-3" role="alert">
            <s:fielderror/>
        </div>

    </s:if>

    <s:if test="hasActionMessages()">

        <div class="alert alert-info mt-3" role="alert">
            <s:actionmessage/>
        </div>

    </s:if>

    <div class="row mt-5 mb-2">

        <div class="col-sm p-0">

            <s:form action="filtrarAgendas" method="post">

                <div class="input-group">

                    <span class="input-group-text">
                        <strong>
                            <s:text name="label.buscar.por"/>
                        </strong>
                    </span>

                    <s:select
                            cssClass="form-select"
                            name="filtrar.opcoesCombo"
                            list="listaOpcoesCombo"
                            listKey="codigo"
                            listValue="descricao"
                            headerKey=""
                            headerValue="%{getText('label.escolha')}"
                            value="filtrar.opcoesCombo"/>

                    <s:textfield
                            cssClass="form-control"
                            id="valorBusca"
                            name="filtrar.valorBusca"/>

                    <button class="btn btn-primary"
                            type="submit">

                        <s:text name="label.pesquisar"/>

                    </button>

                </div>

            </s:form>

        </div>

    </div>

    <div class="row">

        <table class="table table-light table-striped align-middle">

            <thead>

                <tr>

                    <th>
                        <s:text name="label.id"/>
                    </th>

                    <th>
                        <s:text name="label.nome"/>
                    </th>

                    <th>
                        <s:text name="label.periodo.disponivel"/>
                    </th>

                    <th class="text-end">
                        <s:text name="label.acao"/>
                    </th>

                </tr>

            </thead>

            <tbody>

                <s:iterator value="agendas" var="agenda">

                    <tr>

                        <td>
                            <s:property value="#agenda.rowid"
                                        escapeHtml="true"/>
                        </td>

                        <td>
                            <s:property value="#agenda.nome"
                                        escapeHtml="true"/>
                        </td>

                        <td>
                            <s:property
                                    value="descricoesPeriodos[#agenda.periodoDisponivel]"
                                    escapeHtml="true"/>
                        </td>

                        <td class="text-end">

                            <s:url action="editarAgendas"
                                   var="editar"
                                   includeParams="none">

                                <s:param name="agendaVo.rowid"
                                         value="#agenda.rowid"/>

                            </s:url>

                            <a href="${editar}"
                               class="btn btn-warning text-white">

                                <s:text name="label.editar"/>

                            </a>

                            <button type="button"
                                    class="btn btn-danger"
                                    data-bs-toggle="modal"
                                    data-bs-target="#confirmarExclusao"
                                    data-agenda-id="<s:property value='#agenda.rowid' escapeHtml='true'/>">

                                <s:text name="label.excluir"/>

                            </button>

                        </td>

                    </tr>

                </s:iterator>

            </tbody>

            <tfoot class="table-secondary">

                <tr>

                    <td colspan="4">

                        <s:url action="novoAgendas"
                               var="novo"
                               includeParams="none"/>

                        <a href="${novo}"
                           class="btn btn-success">

                            <s:text name="label.novo"/>

                        </a>

                    </td>

                </tr>

            </tfoot>

        </table>

    </div>

</div>

<!-- Modal de confirmacao de exclusao -->

<div class="modal fade"
     id="confirmarExclusao"
     data-bs-backdrop="static"
     data-bs-keyboard="false"
     tabindex="-1"
     aria-labelledby="staticBackdropLabel"
     aria-hidden="true">

    <div class="modal-dialog" role="document">

        <div class="modal-content">

            <div class="modal-header">

                <h5 class="modal-title" id="staticBackdropLabel">

                    <s:text name="label.modal.titulo"/>

                </h5>

                <button type="button"
                        class="btn-close"
                        data-bs-dismiss="modal"
                        aria-label="Close">
                </button>

            </div>

            <div class="modal-body">

                <span>
                    <s:text name="label.modal.corpo"/>
                </span>

            </div>

            <div class="modal-footer">

                <button type="button"
                        class="btn btn-secondary"
                        data-bs-dismiss="modal">

                    <s:text name="label.nao"/>

                </button>

                <s:form action="excluirAgendas"
                        method="post">

                    <input type="hidden"
                           id="agendaExcluirId"
                           name="agendaVo.rowid"/>

                    <button type="submit"
                            id="excluir"
                            class="btn btn-primary"
                            style="width: 75px;"
                            disabled>

                        <s:text name="label.sim"/>

                    </button>

                </s:form>

            </div>

        </div>

    </div>

</div>

<script src="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/js/bootstrap.bundle.min.js"></script>

<script>

    const modalExclusao =
        document.getElementById('confirmarExclusao');

    modalExclusao.addEventListener('show.bs.modal', function (event) {

        const botao = event.relatedTarget;

        const codigo = botao
            ? botao.getAttribute('data-agenda-id')
            : '';

        document.getElementById('agendaExcluirId').value =
            codigo || '';

        document.getElementById('excluir').disabled =
            !codigo;

    });

</script>

</body>

</html>