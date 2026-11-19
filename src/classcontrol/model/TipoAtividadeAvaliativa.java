/**
 * Modelo/Enum que categoriza os instrumentos avaliativos.
 * Classifica a atividade (ex.: Prova Escrita, Trabalho em Grupo, Seminário, Participação Contínua).
 */

package classcontrol.model;


public class TipoAtividadeAvaliativa {
    // ATRIBUTOS
    private int idTipoAtividadeAvaliativa;
    private String descricao;
    
    // CONSTRUTOR VAZIO

    public TipoAtividadeAvaliativa() {
    }
    
    // CONSTRUTOR COMPLETO

    public TipoAtividadeAvaliativa(int idTipoAtividade, String descricao) {
        this.idTipoAtividadeAvaliativa = idTipoAtividadeAvaliativa;
        this.descricao = descricao;
    }
    
    
    // GETTER AND SETTER

    public int getIdTipoAtividade() {
        return idTipoAtividadeAvaliativa;
    }

    public void setIdTipoAtividadeAvaliativa(int idTipoAtividadeAvaliativa) {
        this.idTipoAtividadeAvaliativa = idTipoAtividadeAvaliativa;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    
    // TO STRING

    @Override
    public String toString() {
        return "TipoAtividadeAvaliativa{" + "idTipoAtividadeAvaliativa=" + idTipoAtividadeAvaliativa + ", descricao=" + descricao + '}';
    }
    
    
    
    
}
