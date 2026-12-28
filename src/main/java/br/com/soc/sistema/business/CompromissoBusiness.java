package br.com.soc.sistema.business;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.dao.AgendaDao;
import br.com.soc.sistema.dao.CompromissoDao;
import br.com.soc.sistema.dao.FuncionarioDao;

import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.PeriodoDisponivel;
import br.com.soc.sistema.infra.OperacoesIntegradas;

import br.com.soc.sistema.vo.AgendaVo;
import br.com.soc.sistema.vo.CompromissoVo;
import br.com.soc.sistema.vo.FuncionarioVo;


public class CompromissoBusiness {

    public List<CompromissoVo> trazerTodosOsCompromissos() {

        try (CompromissoDao dao = new CompromissoDao()) {

            return dao.findAllCompromissos();
        }
    }

    private void salvarCompromissoInterno(CompromissoVo compromissoVo) {

        validarCamposObrigatorios(compromissoVo);

        long idFuncionario = validarCodigo(
                compromissoVo.getIdFuncionario(),
                "funcionário"
        );

        long idAgenda = validarCodigo(
                compromissoVo.getIdAgenda(),
                "agenda"
        );

        validarFuncionario(idFuncionario);

        AgendaVo agenda = validarAgenda(idAgenda);

        validarHorarioDisponivel(
                agenda,
                compromissoVo.getHorario()
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            dao.insertCompromisso(
                    idFuncionario,
                    idAgenda,
                    compromissoVo.getData(),
                    compromissoVo.getHorario()
            );
        }
    }

    private void  atualizarCompromissoInterno(
            CompromissoVo compromissoVo) {

        validarCamposObrigatorios(compromissoVo);

        long codigo = validarCodigo(
                compromissoVo.getRowid(),
                "compromisso"
        );

        long idFuncionario = validarCodigo(
                compromissoVo.getIdFuncionario(),
                "funcionário"
        );

        long idAgenda = validarCodigo(
                compromissoVo.getIdAgenda(),
                "agenda"
        );

        validarFuncionario(idFuncionario);

        AgendaVo agenda = validarAgenda(idAgenda);

        validarHorarioDisponivel(
                agenda,
                compromissoVo.getHorario()
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            int registrosAfetados = dao.updateCompromisso(
                    codigo,
                    idFuncionario,
                    idAgenda,
                    compromissoVo.getData(),
                    compromissoVo.getHorario()
            );

            if (registrosAfetados == 0) {

                throw new BusinessException(
                        "Compromisso não encontrado."
                );
            }
        }
    }

    private void excluirCompromissoInterno(String codigo) {

        long id = validarCodigo(
                codigo,
                "compromisso"
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            int registrosAfetados =
                    dao.deleteCompromisso(id);

            if (registrosAfetados == 0) {

                throw new BusinessException(
                        "Compromisso não encontrado."
                );
            }
        }
    }

    public CompromissoVo buscarCompromissoPor(
            String codigo) {

        long id = validarCodigo(
                codigo,
                "compromisso"
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            return dao.findByCodigo(id);
        }
    }

    public List<CompromissoVo> filtrarPorCodigo(
            String codigo) {

        List<CompromissoVo> compromissos =
                new ArrayList<>();

        CompromissoVo compromisso =
                buscarCompromissoPor(codigo);

        if (compromisso != null) {

            compromissos.add(compromisso);
        }

        return compromissos;
    }

    public List<CompromissoVo> filtrarPorFuncionario(
            String codigo) {

        long idFuncionario = validarCodigo(
                codigo,
                "funcionário"
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            return dao.findAllByFuncionario(idFuncionario);
        }
    }

    public List<CompromissoVo> filtrarPorAgenda(
            String codigo) {

        long idAgenda = validarCodigo(
                codigo,
                "agenda"
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            return dao.findAllByAgenda(idAgenda);
        }
    }

    public List<CompromissoVo> filtrarPorPeriodo(
            LocalDate dataInicial,
            LocalDate dataFinal) {

        validarPeriodoPesquisa(
                dataInicial,
                dataFinal
        );

        try (CompromissoDao dao = new CompromissoDao()) {

            return dao.findAllByPeriodo(
                    dataInicial,
                    dataFinal
            );
        }
    }

    private void validarCamposObrigatorios(
            CompromissoVo compromissoVo) {

        if (compromissoVo == null) {

            throw new BusinessException(
                    "Informe os dados do compromisso."
            );
        }

        if (compromissoVo.getData() == null) {

            throw new BusinessException(
                    "A data do compromisso é obrigatória."
            );
        }

        if (compromissoVo.getHorario() == null) {

            throw new BusinessException(
                    "O horário do compromisso é obrigatório."
            );
        }
    }

    private long validarCodigo(
            String codigo,
            String entidade) {

        if (codigo == null ||
                codigo.trim().isEmpty()) {

            throw new BusinessException(
                    "Informe o código de " + entidade + "."
            );
        }

        try {

            long id = Long.parseLong(codigo.trim());

            if (id <= 0) {

                throw new BusinessException(
                        "O código de " + entidade
                                + " deve ser maior que zero."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new BusinessException(
                    "Informe um código numérico válido para "
                            + entidade + "."
            );
        }
    }

    private void validarFuncionario(long idFuncionario) {

        try (FuncionarioDao dao = new FuncionarioDao()) {

            FuncionarioVo funcionario =
                    dao.findByCodigo(idFuncionario);

            if (funcionario == null) {

                throw new BusinessException(
                        "Funcionário não encontrado."
                );
            }
        }
    }

    private AgendaVo validarAgenda(long idAgenda) {

        try (AgendaDao dao = new AgendaDao()) {

            AgendaVo agenda =
                    dao.findByCodigo(idAgenda);

            if (agenda == null) {

                throw new BusinessException(
                        "Agenda não encontrada."
                );
            }

            return agenda;
        }
    }

    private void validarHorarioDisponivel(
            AgendaVo agenda,
            LocalTime horario) {

        PeriodoDisponivel periodo =
                PeriodoDisponivel.buscarPor(
                        agenda.getPeriodoDisponivel()
                );

        if (periodo.permiteHorario(horario)) {
            return;
        }

        switch (periodo) {

            case MANHA:

                throw new BusinessException(
                        "A agenda está disponível somente "
                                + "no período da manhã."
                );

            case TARDE:

                throw new BusinessException(
                        "A agenda está disponível somente "
                                + "no período da tarde."
                );

            default:

                throw new BusinessException(
                        "Horário incompatível com a agenda."
                );
        }
    }

    private void validarPeriodoPesquisa(
            LocalDate dataInicial,
            LocalDate dataFinal) {

        if (dataInicial == null) {

            throw new BusinessException(
                    "A data inicial é obrigatória."
            );
        }

        if (dataFinal == null) {

            throw new BusinessException(
                    "A data final é obrigatória."
            );
        }

        if (dataInicial.isAfter(dataFinal)) {

            throw new BusinessException(
                    "A data inicial não pode ser superior "
                            + "à data final."
            );
        }
    }

    public void salvarCompromisso(CompromissoVo compromissoVo) {

        OperacoesIntegradas.executar(
                () -> salvarCompromissoInterno(compromissoVo)
        );
    }

    public void atualizarCompromisso(CompromissoVo compromissoVo) {

        OperacoesIntegradas.executar(
                () -> atualizarCompromissoInterno(compromissoVo)
        );
    }

    public void excluirCompromisso(String codigo) {

        OperacoesIntegradas.executar(
                () -> excluirCompromissoInterno(codigo)
        );
    }

}
