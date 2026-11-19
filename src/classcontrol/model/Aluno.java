/**
 * Modelo de dados que representa o Aluno.
 * Armazena identificador, nome completo, número de matrícula (RM/RA), data de nascimento e turma vinculada.
 */

package classcontrol.model;

import java.util.Date;

public class Aluno {

    private int idAluno;
    private String nome;
    private String rmRa;
    private Date dataNascimento;
    private String turma; // <-- Atributo necessário para filtrar por turma

    public Aluno() {
    }

    public Aluno(int idAluno, String nome, String rmRa, Date dataNascimento) {
        this.idAluno = idAluno;
        this.nome = nome;
        this.rmRa = rmRa;
        this.dataNascimento = dataNascimento;
        this.turma = "";
    }

    public Aluno(int idAluno, String nome, String rmRa, Date dataNascimento, String turma) {
        this.idAluno = idAluno;
        this.nome = nome;
        this.rmRa = rmRa;
        this.dataNascimento = dataNascimento;
        this.turma = turma;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(int idAluno) {
        this.idAluno = idAluno;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRmRa() {
        return rmRa;
    }

    public void setRmRa(String rmRa) {
        this.rmRa = rmRa;
    }

    public Date getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(Date dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getTurma() {
        return turma != null ? turma : "";
    }

    public void setTurma(String turma) {
        this.turma = turma;
    }

    @Override
    public String toString() {
        return "Aluno{" + "idAluno=" + idAluno + ", nome=" + nome + ", rmRa=" + rmRa + ", turma=" + turma + '}';
    }
}