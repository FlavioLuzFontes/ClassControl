/**
 * Objeto de Acesso a Dados (DAO) para a entidade Aluno e Matrícula.
 * Gerencia a inserção, consulta, atualização e exclusão nas tabelas 'aluno' e 'matricula'.
 */
package classcontrol.dao;

import classcontrol.model.Aluno;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO {

    /**
     * Obtém o ID da turma pelo nome.
     */
    private int obterIdTurmaPorNome(Connection conn, String nomeTurma) throws SQLException {
        String sql = "SELECT idTurma FROM turma WHERE nomeTurma = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeTurma);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idTurma");
                }
            }
        }
        return 1; // Padrão caso não localize
    }

    /**
     * Lista todos os alunos vinculados com as respectivas turmas ativas.
     */
    public List<Aluno> listarTodos() {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT a.idAluno, a.nome, a.dataNascimento, a.telefone AS rmRa, t.nomeTurma "
                   + "FROM aluno a "
                   + "LEFT JOIN matricula m ON a.idAluno = m.idAluno "
                   + "LEFT JOIN turma t ON m.idTurma = t.idTurma "
                   + "ORDER BY a.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("idAluno");
                String nome = rs.getString("nome");
                Date dataNasc = rs.getDate("dataNascimento");
                String rmRa = rs.getString("rmRa");
                String turma = rs.getString("nomeTurma");
                if (turma == null) {
                    turma = "Sem Turma";
                }

                Aluno a = new Aluno(id, nome, rmRa != null ? rmRa : "", dataNasc, turma);
                lista.add(a);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar alunos: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Insere um novo aluno e cria automaticamente o registo de matrícula associado à turma.
     */
    public boolean inserir(Aluno aluno) {
        String sqlAluno = "INSERT INTO aluno (nome, dataNascimento, endereco, telefone, situacao) VALUES (?, ?, ?, ?, 'Ativo')";
        String sqlMatricula = "INSERT INTO matricula (idAluno, idTurma, dataMatricula, matriculaSituacao) VALUES (?, ?, CURDATE(), 'Ativa')";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false); // Transação garantida

            int novoIdAluno = -1;
            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, aluno.getNome());
                stmt.setDate(2, new Date(aluno.getDataNascimento().getTime()));
                stmt.setString(3, "Endereço Institucional");
                stmt.setString(4, aluno.getRmRa()); // Persiste RM/RA

                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        novoIdAluno = rs.getInt(1);
                        aluno.setIdAluno(novoIdAluno);
                    }
                }
            }

            if (novoIdAluno != -1) {
                int idTurma = obterIdTurmaPorNome(conn, aluno.getTurma());
                try (PreparedStatement stmtMat = conn.prepareStatement(sqlMatricula)) {
                    stmtMat.setInt(1, novoIdAluno);
                    stmtMat.setInt(2, idTurma);
                    stmtMat.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir aluno/matrícula: " + e.getMessage());
            return false;
        }
    }

    /**
     * Atualiza dados do aluno e a respetiva turma na matrícula.
     */
    public boolean atualizar(Aluno aluno) {
        String sqlAluno = "UPDATE aluno SET nome = ?, dataNascimento = ?, telefone = ? WHERE idAluno = ?";
        String sqlMatricula = "UPDATE matricula SET idTurma = ? WHERE idAluno = ?";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno)) {
                stmt.setString(1, aluno.getNome());
                stmt.setDate(2, new Date(aluno.getDataNascimento().getTime()));
                stmt.setString(3, aluno.getRmRa());
                stmt.setInt(4, aluno.getIdAluno());
                stmt.executeUpdate();
            }

            int idTurma = obterIdTurmaPorNome(conn, aluno.getTurma());
            try (PreparedStatement stmtMat = conn.prepareStatement(sqlMatricula)) {
                stmtMat.setInt(1, idTurma);
                stmtMat.setInt(2, aluno.getIdAluno());
                stmtMat.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar aluno: " + e.getMessage());
            return false;
        }
    }

    /**
     * Remove a matrícula e o aluno correspondente.
     */
    public boolean excluir(int idAluno) {
        String sqlMatricula = "DELETE FROM matricula WHERE idAluno = ?";
        String sqlAluno = "DELETE FROM aluno WHERE idAluno = ?";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlMatricula)) {
                stmt.setInt(1, idAluno);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno)) {
                stmt.setInt(1, idAluno);
                stmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao excluir aluno: " + e.getMessage());
            return false;
        }
    }
}