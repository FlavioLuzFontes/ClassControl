/**
 * Objeto de transferência de dados (DTO) para a tabela de Boletim.
 * Unifica em uma única linha o nome do aluno, suas 3 notas, média calculada, percentual de frequência e situação final.
 */

package classcontrol.model;

public class ItemBoletim {
    private String aluno;
    private double nota1;
    private double nota2;
    private double nota3;
    private double media;
    private double frequencia;
    private String situacao;

    public ItemBoletim(String aluno, double nota1, double nota2, double nota3, double media, double frequencia, String situacao) {
        this.aluno = aluno;
        this.nota1 = nota1;
        this.nota2 = nota2;
        this.nota3 = nota3;
        this.media = media;
        this.frequencia = frequencia;
        this.situacao = situacao;
    }

    public String getAluno() { return aluno; }
    public double getNota1() { return nota1; }
    public double getNota2() { return nota2; }
    public double getNota3() { return nota3; }
    public double getMedia() { return media; }
    public double getFrequencia() { return frequencia; }
    public String getSituacao() { return situacao; }
}