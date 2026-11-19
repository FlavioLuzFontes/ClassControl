/**
 * Modelo de dados que representa a etapa de ensino (ex.: 1º Ano, Pré II, 5º Ano).
 * Organiza a grade curricular, o ciclo correspondente e serve de base para a formação das turmas.
 */

package classcontrol.model;


public class Serie {
    
//ATRIBUTOS
    private int idSerie;
    private String serie;
    
//CONSTRUTOR VAZIO

    public Serie() {
    }
    
// CONSTRUTO COMPLETO

    public Serie(int idSerie, String serie) {
        this.idSerie = idSerie;
        this.serie = serie;
    }


// GETTER AND SETTER

    public int getIdSerie() {
        return idSerie;
    }

    public void setIdSerie(int idSerie) {
        this.idSerie = idSerie;
    }

    public String getDescricao() {
        return serie;
    }

    public void setDescricao(String descricao) {
        this.serie = serie;
    }

    
//TO STRING

    @Override
    public String toString() {
        return "Serie{" + "idSerie=" + idSerie + ", serie=" + serie + '}';
    }
    
    
}
