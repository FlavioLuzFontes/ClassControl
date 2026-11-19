/**
 * Modelo de dados para registros avaliativos.
 * Guarda o vínculo entre o aluno, a turma, a data da avaliação, o tipo de atividade e a nota obtida.
 */

package classcontrol.model;

import java.time.LocalDate;

public class Nota {

    // ATRIBUTOS ORIGINAIS
    private int idNota;
    private double nota;

    // ATRIBUTOS COMPLEMENTARES PARA A TABELA DE LANÇAMENTO
    private String ordem;
    private String matricula;
    private String nomeAluno;
    private String turma;
    private LocalDate dataAvaliacao;
    private String tipoAvaliacao;
    private String descricaoAvaliacao;
    private String observacoes;
    private boolean bloqueado; // Usado para alunos com matrícula bloqueada/trancada

    // CONSTRUTOR VAZIO ORIGINAL
    public Nota() {
    }

    // CONSTRUTOR COMPLETO ORIGINAL
    public Nota(int idNota, double nota) {
        this.idNota = idNota;
        this.nota = nota;
    }

    // CONSTRUTOR COMPLETO PARA A TELA DE LANÇAMENTO DE NOTAS
    public Nota(int idNota, String ordem, String matricula, String nomeAluno, String turma,
                LocalDate dataAvaliacao, String tipoAvaliacao, String descricaoAvaliacao,
                double nota, String observacoes, boolean bloqueado) {
        this.idNota = idNota;
        this.ordem = ordem;
        this.matricula = matricula;
        this.nomeAluno = nomeAluno;
        this.turma = turma;
        this.dataAvaliacao = dataAvaliacao;
        this.tipoAvaliacao = tipoAvaliacao;
        this.descricaoAvaliacao = descricaoAvaliacao;
        this.nota = nota;
        this.observacoes = observacoes != null ? observacoes : "";
        this.bloqueado = bloqueado;
    }

    // GETTERS E SETTERS ORIGINAIS
    public int getIdNota() {
        return idNota;
    }

    public void setIdNota(int idNota) {
        this.idNota = idNota;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }

    // GETTERS E SETTERS COMPLEMENTARES
    public String getOrdem() {
        return ordem;
    }

    public void setOrdem(String ordem) {
        this.ordem = ordem;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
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

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }

    public String getTipoAvaliacao() {
        return tipoAvaliacao;
    }

    public void setTipoAvaliacao(String tipoAvaliacao) {
        this.tipoAvaliacao = tipoAvaliacao;
    }

    public String getDescricaoAvaliacao() {
        return descricaoAvaliacao;
    }

    public void setDescricaoAvaliacao(String descricaoAvaliacao) {
        this.descricaoAvaliacao = descricaoAvaliacao;
    }

    public String getObservacoes() {
        return observacoes != null ? observacoes : "";
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    // Método auxiliar para formatar a nota na tabela (ex: 8,5 ou ícone 🔒)
    public String getNotaFormatada() {
        if (bloqueado) {
            return "🔒";
        }
        if (nota < 0.0) {
            return ""; // Representa sem nota lançada
        }
        return String.format("%.1f", nota).replace('.', ',');
    }

    // TO STRING ORIGINAL + COMPLEMENTOS
    @Override
    public String toString() {
        return "Nota{" + "idNota=" + idNota + ", aluno=" + nomeAluno + ", nota=" + nota + ", obs=" + observacoes + '}';
    }
}