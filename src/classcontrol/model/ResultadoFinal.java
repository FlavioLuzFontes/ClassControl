/**
 * Modelo de dados para o fechamento anual do estudante.
 * Armazena a média acumulada dos períodos, total de faltas do ano e o veredito final (aprovado, reprovado ou em conselho).
 */

package classcontrol.model;


public class ResultadoFinal {
        
    //ATRIBUTOS
    private int idResultadoFinal;
    private int anoLetivo;
    private double mediaFinal;
    private double frequenciaFinal;
    private  String situacaoFinal;
    
    
    // CONSTRUTOR VAZIO

    public ResultadoFinal() {
    }
    
    // CONSTRUTOR COMPLETO

    public ResultadoFinal(int idResultadoFinal, int anoLetivo, double mediaFinal, double frequenciaFinal, String situacaoFinal) {
        this.idResultadoFinal = idResultadoFinal;
        this.anoLetivo = anoLetivo;
        this.mediaFinal = mediaFinal;
        this.frequenciaFinal = frequenciaFinal;
        this.situacaoFinal = situacaoFinal;
    }
    
    
    
    // GETTER AND SETTER

    public int getIdResultadoFinal() {
        return idResultadoFinal;
    }

    public void setIdResultadoFinal(int idResultadoFinal) {
        this.idResultadoFinal = idResultadoFinal;
    }

    public int getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(int anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public double getMediaFinal() {
        return mediaFinal;
    }

    public void setMediaFinal(double mediaFinal) {
        this.mediaFinal = mediaFinal;
    }

    public double getFrequenciaFinal() {
        return frequenciaFinal;
    }

    public void setFrequenciaFinal(double frequenciaFinal) {
        this.frequenciaFinal = frequenciaFinal;
    }

    public String getSituacaoFinal() {
        return situacaoFinal;
    }

    public void setSituacaoFinal(String situacaoFinal) {
        this.situacaoFinal = situacaoFinal;
    }
    
    // TO STRING

    @Override
    public String toString() {
        return "ResultadoFinal{" + "idResultadoFinal=" + idResultadoFinal + ", anoLetivo=" + anoLetivo + ", mediaFinal=" + mediaFinal + ", frequenciaFinal=" + frequenciaFinal + ", situacaoFinal=" + situacaoFinal + '}';
    }
    
}
