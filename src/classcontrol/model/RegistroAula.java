/**
 * Modelo de dados que documenta o conteúdo pedagógico ministrado.
 * Contém a data da aula, componente curricular, número de aulas dadas, descrição do conteúdo e objetivos BNCC.
 */

package classcontrol.model;

import java.time.LocalDate;

public class RegistroAula{
    private int idRegistro;
    private String turma;
    private String ciclo;
    private LocalDate dataAula;
    private String disciplina;
    private String professor;
    private String aulasSelecionadas;
    private String objetivosBNCC;
    private String recursosUtilizados;
    private String conteudosTrabalhados;
    private String observacoes;
    
    public RegistroAula(){
    }
    
    public RegistroAula(int idRegistro, String turma, String ciclo, LocalDate dataAula, String disciplina,
            String professor, String aulasSelecionadas, String objetivosBNCC, String recursosUtilizados, String conteudosTrabalhados,
            String observacoes) {
        this.idRegistro = idRegistro;
        this.turma = turma;
        this.ciclo = ciclo;
        this.dataAula = dataAula;
        this.disciplina = disciplina;
        this.professor = professor;
        this.aulasSelecionadas = aulasSelecionadas;
        this.objetivosBNCC = objetivosBNCC;
        this.recursosUtilizados = recursosUtilizados;
        this.conteudosTrabalhados = conteudosTrabalhados;
        this.observacoes = observacoes;
    }
     
    public int getIdRegistro(){ return idRegistro;}
    public void setIdRegistro(int idRegistro){ this.idRegistro = idRegistro;}

    public String getTurma() {
        return turma;
    }

    public void setTurma(String turma) {
        this.turma = turma;
    }

    public String getCiclo() {
        return ciclo;
    }

    public void setCiclo(String ciclo) {
        this.ciclo = ciclo;
    }

    public LocalDate getDataAula() {
        return dataAula;
    }

    public void setDataAula(LocalDate dataAula) {
        this.dataAula = dataAula;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public String getProfessor() {
        return professor;
    }

    public void setProfessor(String professor) {
        this.professor = professor;
    }

    public String getAulasSelecionadas() {
        return aulasSelecionadas;
    }

    public void setAulasSelecionadas(String aulasSelecionadas) {
        this.aulasSelecionadas = aulasSelecionadas;
    }

    public String getObjetivosBNCC() {
        return objetivosBNCC;
    }

    public void setObjetivosBNCC(String objetivosBNCC) {
        this.objetivosBNCC = objetivosBNCC;
    }

    public String getRecursosUtilizados() {
        return recursosUtilizados;
    }

    public void setRecursosUtilizados(String recursosUtilizados) {
        this.recursosUtilizados = recursosUtilizados;
    }

    public String getConteudosTrabalhados() {
        return conteudosTrabalhados;
    }

    public void setConteudosTrabalhados(String conteudosTrabalhados) {
        this.conteudosTrabalhados = conteudosTrabalhados;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}