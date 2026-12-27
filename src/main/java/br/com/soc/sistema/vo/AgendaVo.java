package br.com.soc.sistema.vo;

public class AgendaVo {

    private String rowid;
    private String nome;
    private Integer periodoDisponivel;

    public AgendaVo() {
    }

    public AgendaVo(String rowid,
                    String nome,
                    Integer periodoDisponivel) {

        this.rowid = rowid;
        this.nome = nome;
        this.periodoDisponivel = periodoDisponivel;
    }

    public String getRowid() {
        return rowid;
    }

    public void setRowid(String rowid) {
        this.rowid = rowid;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getPeriodoDisponivel() {
        return periodoDisponivel;
    }

    public void setPeriodoDisponivel(Integer periodoDisponivel) {
        this.periodoDisponivel = periodoDisponivel;
    }

    @Override
    public String toString() {
        return "AgendaVo [rowid=" + rowid
                + ", nome=" + nome
                + ", periodoDisponivel=" + periodoDisponivel
                + "]";
    }
}
