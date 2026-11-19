/**
 * Modelo de associação entre Usuário (Docente) e Turma.
 * Representa a tabela associativa que vincula quais professores lecionam em quais turmas e suas disciplinas correspondentes.
 */

package classcontrol.model;


public class UsuarioHasTurma {

    // ATRIBUTOS
    private int idUsuario;
    private int idTurma;
    
    // CONSTRUTOR VAZIO

    public UsuarioHasTurma() {
    }
    
    
    // CONSTRUTOR COMPLETO 

    public UsuarioHasTurma(int idUsuario, int idTurma) {
        this.idUsuario = idUsuario;
        this.idTurma = idTurma;
    }
    
    
    // GUETTER AND SETTER

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(int idTurma) {
        this.idTurma = idTurma;
    }
    
    
    
    // TO STRING

    @Override
    public String toString() {
        return "UsuarioHasTurma{" + "idUsuario=" + idUsuario + ", idTurma=" + idTurma + '}';
    }
    
    
}
