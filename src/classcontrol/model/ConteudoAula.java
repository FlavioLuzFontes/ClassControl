/**
 * Modelo de dados pedagógico.
 * Estrutura os tópicos programáticos, habilidades BNCC e temas que compõem o plano de aula do professor.
 */

package classcontrol.model;

import java.util.Date;

public class ConteudoAula {
    
    //ATRIBUTOS
    private int idConteudoAula;
    private Date dataAula;
    private String descricaoConteudo;
    private String recursosUtilizados;
    private String observacoes;
    
    //CONSTRUTOR VAZIO

    public ConteudoAula() {
    }
    
    
    //CONSTRUTOR COMPLETO

    public ConteudoAula(int idConteudoAula, Date dataAula, String descricaoConteudo, String recursosUtilizados, String observacoes) {
        this.idConteudoAula = idConteudoAula;
        this.dataAula = dataAula;
        this.descricaoConteudo = descricaoConteudo;
        this.recursosUtilizados = recursosUtilizados;
        this.observacoes = observacoes;
    }
    
    
    // GETTER AND SETTER

    public int getIdConteudoAula() {
        return idConteudoAula;
    }

    public void setIdConteudoAula(int idConteudoAula) {
        this.idConteudoAula = idConteudoAula;
    }

    public Date getDataAula() {
        return dataAula;
    }

    public void setDataAula(Date dataAula) {
        this.dataAula = dataAula;
    }

    public String getDescricaoConteudo() {
        return descricaoConteudo;
    }

    public void setDescricaoConteudo(String descricaoConteudo) {
        this.descricaoConteudo = descricaoConteudo;
    }

    public String getRecursosUtilizados() {
        return recursosUtilizados;
    }

    public void setRecursosUtilizados(String recursosUtilizados) {
        this.recursosUtilizados = recursosUtilizados;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
    
    
    // TO STRING

    @Override
    public String toString() {
        return "ConteudoAula{" + "idConteudoAula=" + idConteudoAula + ", dataAula=" + dataAula + ", descricaoConteudo=" + descricaoConteudo + ", recursosUtilizados=" + recursosUtilizados + ", observacoes=" + observacoes + '}';
    }
    
    
}
