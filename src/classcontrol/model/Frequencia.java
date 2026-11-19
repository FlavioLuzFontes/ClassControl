/**
 * Modelo de dados para controle de presenças e faltas.
 * Registra o comparecimento ou ausência do aluno em determinada data e turma.
 */

package classcontrol.model;

import java.util.Date;

public class Frequencia {

    // ATRIBUTOS ORIGINAIS
    private int idFrequencia;
    private Date dataAula;
    private boolean presenca;
    private String observacoes;

    // ATRIBUTOS COMPLEMENTARES PARA A CHAMADA / TURMA
    private String ordem;        // "01", "02", etc.
    private String nomeAluno;
    private String turma;

    // CONSTRUTOR VAZIO
    public Frequencia() {
    }

    // CONSTRUTOR ORIGINAL
    public Frequencia(int idFrequencia, Date dataAula, boolean presenca, String observacoes) {
        this.idFrequencia = idFrequencia;
        this.dataAula = dataAula;
        this.presenca = presenca;
        this.observacoes = observacoes;
    }

    // CONSTRUTOR COMPLETO PARA A TELA DE CHAMADA
    public Frequencia(int idFrequencia, String ordem, String nomeAluno, String turma, Date dataAula, boolean presenca, String observacoes) {
        this.idFrequencia = idFrequencia;
        this.ordem = ordem;
        this.nomeAluno = nomeAluno;
        this.turma = turma;
        this.dataAula = dataAula;
        this.presenca = presenca;
        this.observacoes = observacoes;
    }

    // GETTERS E SETTERS ORIGINAIS
    public int getIdFrequencia() {
        return idFrequencia;
    }

    public void setIdFrequencia(int idFrequencia) {
        this.idFrequencia = idFrequencia;
    }

    public Date getDataAula() {
        return dataAula;
    }

    public void setDataAula(Date dataAula) {
        this.dataAula = dataAula;
    }

    public boolean isPresenca() {
        return presenca;
    }

    public void setPresenca(boolean presenca) {
        this.presenca = presenca;
    }

    public String getObservacoes() {
        return observacoes != null ? observacoes : "";
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    // GETTERS E SETTERS DOS CAMPOS COMPLEMENTARES
    public String getOrdem() {
        return ordem;
    }

    public void setOrdem(String ordem) {
        this.ordem = ordem;
    }

    public String getNomeAluno() {
        return nomeAluno;
    }

    public void setNomeAluno(String nomeAluno) {
        this.nomeAluno = nomeAluno;
    }

    public String getTurma() {
        return turma;
    }

    public void setTurma(String turma) {
        this.turma = turma;
    }

    @Override
    public String toString() {
        return "Frequencia{" + "idFrequencia=" + idFrequencia + ", ordem=" + ordem + ", aluno=" + nomeAluno + ", dataAula=" + dataAula + ", presenca=" + presenca + ", observacoes=" + observacoes + '}';
    }
}