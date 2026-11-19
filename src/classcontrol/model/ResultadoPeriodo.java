/**
 * Modelo de dados dos bimestres/trimestres e ano letivo.
 * Define as datas de início e término de cada etapa letiva da escola, governando a divisão do calendário escolar.
 */

package classcontrol.model;


public class ResultadoPeriodo {

    //ATRIBUTOS
    
    private int idResultadoPeriodo;
    private double mediaPeriodo;
    private double frequenciaPeriodo;
    private  String situacaoPeriodo;
    
    // CONSTRUTOR VAZIO

    public ResultadoPeriodo() {
    }
    
    
    // CONSTRUTOR COMPELTO

    public ResultadoPeriodo(int idResultadoPeriodo, double mediaPeriodo, double frequenciaPeriodo, String situacaoPeriodo) {
        this.idResultadoPeriodo = idResultadoPeriodo;
        this.mediaPeriodo = mediaPeriodo;
        this.frequenciaPeriodo = frequenciaPeriodo;
        this.situacaoPeriodo = situacaoPeriodo;
    }
    
    
    
    // GETTER AND SETTER

    public int getIdResultadoPeriodo() {
        return idResultadoPeriodo;
    }

    public void setIdResultadoPeriodo(int idResultadoPeriodo) {
        this.idResultadoPeriodo = idResultadoPeriodo;
    }

    public double getMediaPeriodo() {
        return mediaPeriodo;
    }

    public void setMediaPeriodo(double mediaPeriodo) {
        this.mediaPeriodo = mediaPeriodo;
    }

    public double getFrequenciaPeriodo() {
        return frequenciaPeriodo;
    }

    public void setFrequenciaPeriodo(double frequenciaPeriodo) {
        this.frequenciaPeriodo = frequenciaPeriodo;
    }

    public String getSituacaoPeriodo() {
        return situacaoPeriodo;
    }

    public void setSituacaoPeriodo(String situacaoPeriodo) {
        this.situacaoPeriodo = situacaoPeriodo;
    }
    
    
    // TO STRING

    @Override
    public String toString() {
        return "ResultadoPeriodo{" + "idResultadoPeriodo=" + idResultadoPeriodo + ", mediaPeriodo=" + mediaPeriodo + ", frequenciaPeriodo=" + frequenciaPeriodo + ", situacaoPeriodo=" + situacaoPeriodo + '}';
    }
    
    
    
}
