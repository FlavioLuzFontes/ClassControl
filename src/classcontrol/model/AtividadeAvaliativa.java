/**
 * Modelo de dados que representa uma avaliação formal.
 * Armazena título, peso, pontuação máxima, período e critérios da atividade avaliativa aplicada à turma.
 */

package classcontrol.model;

import java.util.Date;

public class AtividadeAvaliativa {
    // ATRIBUTOS
    
    private int idAtividade;
    private String descricao;
    private Date dataAplicacao;
    private double peso;
    
    // CONSTRUTOR VAZIO

    public AtividadeAvaliativa() {
    }
    
    // CONSTRUTOR COMPELTO

    public AtividadeAvaliativa(int idAtividade, String descricao, Date dataAplicacao, double peso) {
        this.idAtividade = idAtividade;
        this.descricao = descricao;
        this.dataAplicacao = dataAplicacao;
        this.peso = peso;
    }
    
    
    // GETTER AND SETTER

    public int getIdAtividade() {
        return idAtividade;
    }

    public void setIdAtividade(int idAtividade) {
        this.idAtividade = idAtividade;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Date getDataAplicacao() {
        return dataAplicacao;
    }

    public void setDataAplicacao(Date dataAplicacao) {
        this.dataAplicacao = dataAplicacao;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }
    
    
    
    // TO STRING

    @Override
    public String toString() {
        return "AtividadeAvaliativa{" + "idAtividade=" + idAtividade + ", descricao=" + descricao + ", dataAplicacao=" + dataAplicacao + ", peso=" + peso + '}';
    }
    
    
}
