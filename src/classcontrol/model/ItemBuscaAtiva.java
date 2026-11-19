/**
 * Objeto de transferência de dados (DTO) para a tabela de Busca Ativa do Diário.
 * Armazena o resumo de alunos com frequência crítica (abaixo de 75%), exibindo nome, total de faltas e índice percentual.
 */

package classcontrol.model;

public class ItemBuscaAtiva {
    private String aluno;
    private double frequencia;
    private int faltas;

    public ItemBuscaAtiva(String aluno, double frequencia, int faltas) {
        this.aluno = aluno;
        this.frequencia = frequencia;
        this.faltas = faltas;
    }

    public String getAluno() { return aluno; }
    public double getFrequencia() { return frequencia; }
    public int getFaltas() { return faltas; }
}