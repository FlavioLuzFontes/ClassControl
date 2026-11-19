/**
 * Modelo de dados dos bimestres/trimestres e ano letivo.
 * Define as datas de início e término de cada etapa letiva da escola, governando a divisão do calendário escolar.
 */
package classcontrol.model;

import java.util.Date;

public class PeriodoLetivo {
    // ATRIBUTOS
    private int idPeriodoLetivo;
    private int anoLetivo;
    private String periodo;
    private Date dataInicio;
    private Date dataFim;
    private String situacao;
    
    //CONSTRUTOR VAZIO

    public PeriodoLetivo() {
    }
    
    
    //CONSTRUTOR COMPLETO 

    public PeriodoLetivo(int idPeriodoLetivo, int anoLetivo, String periodo, Date dataInicio, Date dataFim, String situacao) {
        this.idPeriodoLetivo = idPeriodoLetivo;
        this.anoLetivo = anoLetivo;
        this.periodo = periodo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.situacao = situacao;
    }
    
    
    // GETTER AND SETTER

    public int getIdPeriodoLetivo() {
        return idPeriodoLetivo;
    }

    public void setIdPeriodoLetivo(int idPeriodoLetivo) {
        this.idPeriodoLetivo = idPeriodoLetivo;
    }

    public int getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(int anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public Date getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(Date dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Date getDataFim() {
        return dataFim;
    }

    public void setDataFim(Date dataFim) {
        this.dataFim = dataFim;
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
        return "PeriodoLetivo{" + "idPeriodoLetivo=" + idPeriodoLetivo + ", anoLetivo=" + anoLetivo + ", periodo=" + periodo + ", dataInicio=" + dataInicio + ", dataFim=" + dataFim + ", situacao=" + situacao + '}';
    }
    
}
