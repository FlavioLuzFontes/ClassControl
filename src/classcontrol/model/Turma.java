/**
 * Modelo de dados que representa uma Turma escolar.
 * Armazena informações como código, nome/ano, ciclo, período letivo e docentes vinculados.
 */

package classcontrol.model;

public class Turma {

    private int idTurma;
    private String nomeTurma;
    private String sala;       // Utilizado para Ciclo
    private String horario;    // Utilizado para Período
    private String professoresVinculados; // Ex: "Maria de Fátima (Polivalente); Carlos (Matemática)"

    // CONSTRUTOR VAZIO
    public Turma() {
    }

    // CONSTRUTOR COMPLETO
    public Turma(int idTurma, String nomeTurma, String sala, String horario) {
        this.idTurma = idTurma;
        this.nomeTurma = nomeTurma;
        this.sala = sala;
        this.horario = horario;
        this.professoresVinculados = "";
    }

    public Turma(int idTurma, String nomeTurma, String sala, String horario, String professoresVinculados) {
        this.idTurma = idTurma;
        this.nomeTurma = nomeTurma;
        this.sala = sala;
        this.horario = horario;
        this.professoresVinculados = professoresVinculados;
    }

    // GETTERS E SETTERS
    public int getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(int idTurma) {
        this.idTurma = idTurma;
    }

    public String getNomeTurma() {
        return nomeTurma;
    }

    public void setNomeTurma(String nomeTurma) {
        this.nomeTurma = nomeTurma;
    }

    public String getSala() {
        return sala;
    }

    public void setSala(String sala) {
        this.sala = sala;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getProfessoresVinculados() {
        return professoresVinculados != null ? professoresVinculados : "";
    }

    public void setProfessoresVinculados(String professoresVinculados) {
        this.professoresVinculados = professoresVinculados;
    }

    @Override
    public String toString() {
        return "Turma{" + "idTurma=" + idTurma + ", nomeTurma=" + nomeTurma + 
               ", sala=" + sala + ", horario=" + horario + 
               ", professores=" + professoresVinculados + '}';
    }
}