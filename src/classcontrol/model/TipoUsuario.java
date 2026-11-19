/**
 * Modelo/Enum de perfis e permissões do sistema.
 * Define o nível de acesso e atribuições do usuário na aplicação (ex.: Administrador, Coordenador, Professor, Secretaria).
 */

package classcontrol.model;


public class TipoUsuario {
//ATRIBUTOS
 private int idTipoUsuario;
    private String descricao;

    // CONSTRUTOR VAZIO

    public TipoUsuario() {
    }

// CONSTRUTOR COMPLETO

    public TipoUsuario(int idTipoUsuario, String descricao) {
        this.idTipoUsuario = idTipoUsuario;
        this.descricao = descricao;
    }

// GETTER AND SETTERS

    public int getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(int idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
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
        return "TipoUsuario{" + "idTipoUsuario=" + idTipoUsuario + ", descricao=" + descricao + '}';
    }
    
    
    
}    
