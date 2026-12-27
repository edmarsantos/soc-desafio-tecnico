<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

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

            <s:form action="filtrarCompromissos"
                    method="post">

                <div class="card">

                    <div class="card-body">

                        <div class="row align-items-end g-2">

                            <div class="col-md-4">

                                <label for="opcaoBusca"
                                       class="form-label">

                                    <strong>
                                        <s:text name="label.buscar.por"/>
                                    </strong>

                                </label>

                                <s:select
                                        id="opcaoBusca"
                                        cssClass="form-select"
                                        name="filtrar.opcoesCombo"
                                        list="listaOpcoesCombo"
                                        listKey="codigo"
                                        listValue="descricao"
                                        headerKey=""
                                        headerValue="%{getText('label.escolha')}"
                                        value="filtrar.opcoesCombo"/>

                            </div>

                            <div class="col-md-4"
                                 id="grupoCodigo">

                                <label for="valorBusca"
                                       class="form-label">

                                    <s:text name="label.codigo"/>

                                </label>

                                <s:textfield
                                        id="valorBusca"
                                        cssClass="form-control"
                                        name="filtrar.valorBusca"/>

                            </div>

                            <!-- Pesquisa por periodo -->

                            <div class="col-md-3 d-none"
                                 id="grupoDataInicial">

                                <label for="dataInicial"
                                       class="form-label">

                                    <s:text name="label.data.inicial"/>

                                </label>

                                <s:textfield
                                        id="dataInicial"
                                        type="date"
                                        cssClass="form-control"
                                        name="filtrar.dataInicial"/>

                            </div>

                            <div class="col-md-3 d-none"
                                 id="grupoDataFinal">

                                <label for="dataFinal"
                                       class="form-label">

                                    <s:text name="label.data.final"/>

                                </label>

                                <s:textfield
                                        id="dataFinal"
                                        type="date"
                                        cssClass="form-control"
                                        name="filtrar.dataFinal"/>

                            </div>

                            <div class="col-md-2">

                                <button type="submit"
                                        class="btn btn-primary w-100">

                                    <s:text name="label.pesquisar"/>

                                </button>

                            </div>

                        </div>

                    </div>

                </div>

            </s:form>

        </div>

    </div>

    <div class="row">

        <div class="table-responsive p-0">

            <table class="table table-light table-striped align-middle">

                <thead>

                    <tr>

                        <th>
                            <s:text name="label.id"/>
                        </th>

                        <th>
                            <s:text name="label.funcionario"/>
                        </th>

                        <th>
                            <s:text name="label.agenda"/>
                        </th>

                        <th>
                            <s:text name="label.data"/>
                        </th>

                        <th>
                            <s:text name="label.horario"/>
                        </th>

                        <th class="text-end">
                            <s:text name="label.acao"/>
                        </th>

                    </tr>

                </thead>

                <tbody>

                    <s:iterator value="compromissos"
                                var="compromisso">

                        <tr>

                            <td>
                                <s:property
                                        value="#compromisso.rowid"
                                        escapeHtml="true"/>
                            </td>

                            <td>
                                <s:property
                                        value="#compromisso.nomeFuncionario"
                                        escapeHtml="true"/>
                            </td>

                            <td>
                                <s:property
                                        value="#compromisso.nomeAgenda"
                                        escapeHtml="true"/>
                            </td>

                            <td>
                                <s:property
                                        value="#compromisso.dataFormatada"
                                        escapeHtml="true"/>
                            </td>

                            <td>
                                <s:property
                                        value="#compromisso.horarioFormatado"
                                        escapeHtml="true"/>
                            </td>

                            <td class="text-end">

                                <s:url action="editarCompromissos"
                                       var="editar"
                                       includeParams="none">

                                    <s:param name="compromissoVo.rowid"
                                             value="#compromisso.rowid"/>

                                </s:url>

                                <a href="${editar}"
                                   class="btn btn-warning text-white">

                                    <s:text name="label.editar"/>

                                </a>

                                <button type="button"
                                        class="btn btn-danger"
                                        data-bs-toggle="modal"
                                        data-bs-target="#confirmarExclusao"
                                        data-compromisso-id="<s:property value='#compromisso.rowid' escapeHtml='true'/>">

                                    <s:text name="label.excluir"/>

                                </button>

                            </td>

                        </tr>

                    </s:iterator>

                </tbody>

                <tfoot class="table-secondary">

                    <tr>

                        <td colspan="6">

                            <s:url action="novoCompromissos"
                                   var="novo"
                                   includeParams="none"/>

                            <a href="${novo}"
                               class="btn btn-success">

                                <s:text name="label.novo"/>

                            </a>

                            <s:url action="todosCompromissos"
                                   var="listarTodos"
                                   includeParams="none"/>

                            <a href="${listarTodos}"
                               class="btn btn-secondary">

                                <s:text name="label.listar.todos"/>

                            </a>

                        </td>

                    </tr>

                </tfoot>

            </table>

        </div>

    </div>

</div>

<div class="modal fade"
     id="confirmarExclusao"
     data-bs-backdrop="static"
     data-bs-keyboard="false"
     tabindex="-1"
     aria-labelledby="staticBackdropLabel"
     aria-hidden="true">

    <div class="modal-dialog">

        <div class="modal-content">

            <div class="modal-header">

                <h5 class="modal-title"
                    id="staticBackdropLabel">

                    <s:text name="label.modal.titulo"/>

                </h5>

                <button type="button"
                        class="btn-close"
                        data-bs-dismiss="modal"
                        aria-label="Close">

                </button>

            </div>

            <div class="modal-body">

                <s:text name="label.modal.corpo"/>

            </div>

            <div class="modal-footer">

                <button type="button"
                        class="btn btn-secondary"
                        data-bs-dismiss="modal">

                    <s:text name="label.nao"/>

                </button>

                <s:form action="excluirCompromissos"
                        method="post">

                    <input type="hidden"
                           id="compromissoExcluirId"
                           name="compromissoVo.rowid"/>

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

<script src="${pageContext.request.contextPath}/webjars/bootstrap/5.1.3/js/bootstrap.bundle.min.js">
</script>

<script>

    const opcaoBusca =
        document.getElementById('opcaoBusca');

    const grupoCodigo =
        document.getElementById('grupoCodigo');

    const grupoDataInicial =
        document.getElementById('grupoDataInicial');

    const grupoDataFinal =
        document.getElementById('grupoDataFinal');

    const valorBusca =
        document.getElementById('valorBusca');

    const dataInicial =
        document.getElementById('dataInicial');

    const dataFinal =
        document.getElementById('dataFinal');

    function atualizarCamposPesquisa() {

        const pesquisarPorPeriodo =
            opcaoBusca.value === '4';

        grupoCodigo.classList.toggle(
            'd-none',
            pesquisarPorPeriodo
        );

        grupoDataInicial.classList.toggle(
            'd-none',
            !pesquisarPorPeriodo
        );

        grupoDataFinal.classList.toggle(
            'd-none',
            !pesquisarPorPeriodo
        );

        valorBusca.disabled = pesquisarPorPeriodo;

        dataInicial.disabled = !pesquisarPorPeriodo;

        dataFinal.disabled = !pesquisarPorPeriodo;
    }

    opcaoBusca.addEventListener(
        'change',
        atualizarCamposPesquisa
    );

    atualizarCamposPesquisa();

    const modalExclusao =
        document.getElementById('confirmarExclusao');

    modalExclusao.addEventListener(
        'show.bs.modal',
        function (event) {

            const botao = event.relatedTarget;

            const codigo = botao
                ? botao.getAttribute('data-compromisso-id')
                : '';

            document.getElementById(
                'compromissoExcluirId'
            ).value = codigo || '';

            document.getElementById(
                'excluir'
            ).disabled = !codigo;
        }
    );

</script>

</body>

</html>