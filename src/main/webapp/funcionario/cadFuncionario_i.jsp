<%@ page language="java" contentType="text/html; charset=UTF-8"  pageEncoding="UTF8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
	<head>
		<meta charset="UTF8">
		<title><s:text name="label.titulo.pagina.cadastro"/></title>
		<link rel='stylesheet' href='webjars/bootstrap/5.1.3/css/bootstrap.min.css'>
	</head>
	<body class="bg-secondary">

        <div class="container">

            <s:if test="hasActionErrors()">
                <div class="alert alert-danger mt-3" role="alert">
                    <s:actionerror/>
                </div>
            </s:if>

            <s:if test="edicao">
                <s:set var="acaoFormulario"
                       value="'atualizarFuncionarios'"/>
            </s:if>

            <s:else>
                <s:set var="acaoFormulario"
                       value="'novoFuncionarios'"/>
            </s:else>

            <s:form action="%{#acaoFormulario}" method="post">

                <div class="card mt-5">
					<div class="card-header">
						<div class="row">
							<div class="col-sm-5">
								<s:url action="todosFuncionarios" var="todos"/>
								<a href="${todos}" class="btn btn-success" >Funcionários</a>
							</div>
							
							<div class="col-sm">
								<h5 class="card-title">

                                    <s:if test="edicao">
                                        Editar Funcionário
                                    </s:if>

                                    <s:else>
                                        Novo Funcionário
                                    </s:else>

                                </h5>
							</div>
						</div>
					</div>
					
					<div class="card-body">
						<div class="row align-items-center">
							<label for="id" class="col-sm-1 col-form-label text-center">
								Código:
							</label>	

							<div class="col-sm-2">
								<s:textfield cssClass="form-control" id="id" name="funcionarioVo.rowid" readonly="true"/>							
							</div>	
						</div>
						
						<div class="row align-items-center mt-3">
							<label for="nome" class="col-sm-1 col-form-label text-center">
								Nome:
							</label>	

							<div class="col-sm-5">
								<s:textfield cssClass="form-control" id="nome" name="funcionarioVo.nome"/>							
							</div>	
						</div>
					</div>

					<div class="card-footer">

                        <div class="form-row">

                            <button type="submit"
                                    class="btn btn-primary col-sm-4 offset-sm-1">
                                Salvar
                            </button>

                            <s:if test="edicao">

                                <s:url action="editarFuncionarios"
                                       var="limparFormulario"
                                       includeParams="none">

                                    <s:param name="funcionarioVo.rowid"
                                             value="funcionarioVo.rowid"/>

                                </s:url>

                            </s:if>

                            <s:else>

                                <s:url action="novoFuncionarios"
                                       var="limparFormulario"
                                       includeParams="none"/>

                            </s:else>

                            <a href="${limparFormulario}"
                               class="btn btn-secondary col-sm-4 offset-sm-2">
                                Limpar Formulário
                            </a>

                        </div>

                    </div>
				</div>
			</s:form>			
		</div>
		
		<script src="webjars/bootstrap/5.1.3/js/bootstrap.bundle.min.js"></script>
	</body>
</html>