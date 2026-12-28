package br.com.soc.sistema.business;

import java.util.ArrayList;
import java.util.List;

import br.com.soc.sistema.dao.AgendaDao;
import br.com.soc.sistema.exception.BusinessException;
import br.com.soc.sistema.infra.OpcoesComboBuscar;
import br.com.soc.sistema.infra.PeriodoDisponivel;
import br.com.soc.sistema.vo.AgendaVo;
import br.com.soc.sistema.exception.RegistroVinculadoException;
import br.com.soc.sistema.dao.CompromissoDao;
import br.com.soc.sistema.vo.CompromissoVo;
import br.com.soc.sistema.infra.OperacoesIntegradas;

public class AgendaBusiness {
    public List<AgendaVo> trazerTodasAsAgendas() {

        try (AgendaDao dao = new AgendaDao()) {

            return dao.findAllAgendas();
        }
    }

    public void salvarAgenda(AgendaVo agendaVo) {

        validarNome(agendaVo);
        validarPeriodoDisponivel(agendaVo);

        try (AgendaDao dao = new AgendaDao()) {

            dao.insertAgenda(agendaVo);
        }
    }

    private void atualizarAgendaInterno(AgendaVo agendaVo) {

        validarNome(agendaVo);
        validarPeriodoDisponivel(agendaVo);

        long codigo = validarCodigo(agendaVo.getRowid());

        validarCompromissosVinculados(
                codigo,
                agendaVo.getPeriodoDisponivel()
        );

        try (AgendaDao dao = new AgendaDao()) {

            int registrosAfetados = dao.updateAgenda(
                    codigo,
                    agendaVo.getNome(),
                    agendaVo.getPeriodoDisponivel()
            );

            if (registrosAfetados == 0) {

                throw new BusinessException(
                        "Agenda não encontrada."
                );
            }
        }
    }

    public void atualizarAgenda(AgendaVo agendaVo) {

        OperacoesIntegradas.executar(
                () -> atualizarAgendaInterno(agendaVo)
        );
    }

    private void excluirAgendaInterno(String codigo) {

        long id = validarCodigo(codigo);

        try (AgendaDao dao = new AgendaDao()) {

            int registrosAfetados = dao.deleteAgenda(id);

            if (registrosAfetados == 0) {

                throw new BusinessException(
                        "Agenda não encontrada."
                );
            }

        } catch (RegistroVinculadoException e) {

            throw new BusinessException(
                    "Não é possível excluir a agenda, "
                            + "pois existem compromissos vinculados."
            );
        }
    }

    public void excluirAgenda(String codigo) {

        OperacoesIntegradas.executar(
                () -> excluirAgendaInterno(codigo)
        );
    }

    public AgendaVo buscarAgendaPor(String codigo) {

        long id = validarCodigo(codigo);

        try (AgendaDao dao = new AgendaDao()) {

            return dao.findByCodigo(id);
        }
    }

    public List<AgendaVo> filtrarAgendas(
            OpcoesComboBuscar opcao,
            String valorBusca) {

        List<AgendaVo> agendas = new ArrayList<>();

        if (opcao == null) {

            throw new BusinessException(
                    "Selecione uma opção de pesquisa."
            );
        }

        if (valorBusca == null || valorBusca.trim().isEmpty()) {

            throw new BusinessException(
                    "Informe um valor para pesquisa."
            );
        }

        valorBusca = valorBusca.trim();

        try (AgendaDao dao = new AgendaDao()) {

            switch (opcao) {

                case ID:

                    long codigo = validarCodigo(valorBusca);

                    AgendaVo agenda = dao.findByCodigo(codigo);

                    if (agenda != null) {

                        agendas.add(agenda);
                    }

                    break;

                case NOME:

                    agendas.addAll(
                            dao.findAllByNome(valorBusca)
                    );

                    break;
            }
        }

        return agendas;
    }

    private void validarNome(AgendaVo agendaVo) {

        if (agendaVo == null ||
                agendaVo.getNome() == null ||
                agendaVo.getNome().trim().isEmpty()) {

            throw new BusinessException(
                    "O nome da agenda é obrigatório."
            );
        }

        String nome = agendaVo.getNome().trim();

        if (nome.length() > 255) {

            throw new BusinessException(
                    "O nome deve possuir no máximo 255 caracteres."
            );
        }

        agendaVo.setNome(nome);
    }

    private long validarCodigo(String codigo) {

        if (codigo == null || codigo.trim().isEmpty()) {

            throw new BusinessException(
                    "O código da agenda é obrigatório."
            );
        }

        try {

            long id = Long.parseLong(codigo.trim());

            if (id <= 0) {

                throw new BusinessException(
                        "O código da agenda deve ser maior que zero."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new BusinessException(
                    "Informe um código numérico válido."
            );
        }
    }

    private void validarPeriodoDisponivel(AgendaVo agendaVo) {

        PeriodoDisponivel.buscarPor(
                agendaVo.getPeriodoDisponivel()
        );
    }

    private void validarCompromissosVinculados(
            long codigoAgenda,
            Integer novoPeriodo) {

        PeriodoDisponivel periodo =
                PeriodoDisponivel.buscarPor(novoPeriodo);

        if (periodo == PeriodoDisponivel.AMBOS) {
            return;
        }

        try (CompromissoDao dao = new CompromissoDao()) {

            List<CompromissoVo> compromissos =
                    dao.findAllByAgenda(codigoAgenda);

            for (CompromissoVo compromisso : compromissos) {

                if (!periodo.permiteHorario(
                        compromisso.getHorario())) {

                    throw new BusinessException(
                            "Não é possível alterar o período "
                                    + "da agenda, pois existem compromissos "
                                    + "incompatíveis com a nova disponibilidade."
                    );
                }
            }
        }
    }
}
