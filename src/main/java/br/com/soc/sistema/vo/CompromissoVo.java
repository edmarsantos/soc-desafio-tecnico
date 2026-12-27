package br.com.soc.sistema.vo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class CompromissoVo {

    private String rowid;

    private String idFuncionario;
    private String idAgenda;

    private LocalDate data;
    private LocalTime horario;

    private String nomeFuncionario;
    private String nomeAgenda;

    public CompromissoVo() {
    }

    public CompromissoVo(String rowid,
                         String idFuncionario,
                         String idAgenda,
                         LocalDate data,
                         LocalTime horario) {

        this.rowid = rowid;
        this.idFuncionario = idFuncionario;
        this.idAgenda = idAgenda;
        this.data = data;
        this.horario = horario;
    }

    public String getRowid() {
        return rowid;
    }

    public void setRowid(String rowid) {
        this.rowid = rowid;
    }

    public String getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(String idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public String getIdAgenda() {
        return idAgenda;
    }

    public void setIdAgenda(String idAgenda) {
        this.idAgenda = idAgenda;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getNomeFuncionario() {
        return nomeFuncionario;
    }

    public void setNomeFuncionario(String nomeFuncionario) {
        this.nomeFuncionario = nomeFuncionario;
    }

    public String getNomeAgenda() {
        return nomeAgenda;
    }

    public void setNomeAgenda(String nomeAgenda) {
        this.nomeAgenda = nomeAgenda;
    }

    @Override
    public String toString() {

        return "CompromissoVo [rowid=" + rowid
                + ", idFuncionario=" + idFuncionario
                + ", idAgenda=" + idAgenda
                + ", data=" + data
                + ", horario=" + horario
                + ", nomeFuncionario=" + nomeFuncionario
                + ", nomeAgenda=" + nomeAgenda
                + "]";
    }

    public String getDataFormatada() {

        if (data == null) {
            return "";
        }

        return data.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        );
    }

    public String getHorarioFormatado() {

        if (horario == null) {
            return "";
        }

        return horario.format(
                DateTimeFormatter.ofPattern("HH:mm:ss")
        );
    }
}
