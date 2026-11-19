/**
 * Modelo de dados de vínculo de matrícula.
 * Representa a inscrição formal do aluno no ano letivo corrente, ligando o estudante à sua respectiva série/turma.
 */

package classcontrol.model;

import java.util.Date;

public class Matricula {

//ATRIBUTOS
    private int idMatricula;
    private Date dataIngresso;
    private Date dataSaida;
    private String situacao;
    
 //CONSTRUTOR VAZIO

    public Matricula() {
    }
    
// CONSTRUTOR COMPLETO

    public Matricula(int idMatricula, Date dataIngresso, Date dataSaida, String situacao) {
        this.idMatricula = idMatricula;
        this.dataIngresso = dataIngresso;
        this.dataSaida = dataSaida;
        this.situacao = situacao;
    }

    
//GETTER AND SETTER

    public int getIdMatricula() {
        return idMatricula;
    }

    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
    }

    public Date getDataIngresso() {
        return dataIngresso;
    }

    public void setDataIngresso(Date dataIngresso) {
        this.dataIngresso = dataIngresso;
    }

    public Date getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(Date dataSaida) {
        this.dataSaida = dataSaida;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
    

// TO STRING

    @Override
    public String toString() {
        return "Matricula{" + "idMatricula=" + idMatricula + ", dataIngresso=" + dataIngresso + ", dataSaida=" + dataSaida + ", situacao=" + situacao + '}';
    }
    
    
}
