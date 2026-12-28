/**
 * Objeto de Acesso a Dados (DAO) para a entidade Aluno e Matrícula.
 * Gerencia a inserção, consulta multi-escola/por docente, atualização e exclusão nas tabelas 'aluno' e 'matricula'.
 */
package classcontrol.dao;

import classcontrol.model.Aluno;
import classcontrol.model.SessaoUsuario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO {

    private int obterIdTurmaPorNome(Connection conn, String nomeTurma) throws SQLException {
        boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();
        String sql = isSuperAdmin
                ? "SELECT idTurma FROM turma WHERE nomeTurma = ? LIMIT 1"
                : "SELECT idTurma FROM turma WHERE nomeTurma = ? AND idEscola = ? LIMIT 1";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeTurma);
            if (!isSuperAdmin) {
                stmt.setInt(2, SessaoUsuario.getIdEscolaLogada());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idTurma");
                }
            }
        }
        return -1;
    }

    public boolean rmJaExiste(String rmRa, int idAlunoIgnorar) {
        if (rmRa == null || rmRa.trim().isEmpty()) {
            return false;
        }
        boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();
        String sql = isSuperAdmin
                ? "SELECT 1 FROM aluno WHERE telefone = ? AND idAluno <> ? LIMIT 1"
                : "SELECT 1 FROM aluno a "
                    + "INNER JOIN matricula m ON a.idAluno = m.idAluno "
                    + "INNER JOIN turma t ON m.idTurma = t.idTurma "
                    + "WHERE a.telefone = ? AND a.idAluno <> ? AND t.idEscola = ? LIMIT 1";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rmRa.trim());
            stmt.setInt(2, idAlunoIgnorar);
            if (!isSuperAdmin) {
                stmt.setInt(3, SessaoUsuario.getIdEscolaLogada());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar RM/RA duplicado: " + e.getMessage());
            return false;
        }
    }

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
                lista.add(mapearAluno(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar alunos: " + e.getMessage());
        }
        return lista;
    }

    public List<Aluno> listarPorEscola(int idEscola) {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT a.idAluno, a.nome, a.dataNascimento, a.telefone AS rmRa, t.nomeTurma "
                   + "FROM aluno a "
                   + "INNER JOIN matricula m ON a.idAluno = m.idAluno "
                   + "INNER JOIN turma t ON m.idTurma = t.idTurma "
                   + "WHERE t.idEscola = ? "
                   + "ORDER BY a.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEscola);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAluno(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar alunos por escola: " + e.getMessage());
        }
        return lista;
    }

    public List<Aluno> listarPorProfessor(int idUsuario) {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT a.idAluno, a.nome, a.dataNascimento, a.telefone AS rmRa, t.nomeTurma "
                   + "FROM aluno a "
                   + "INNER JOIN matricula m ON a.idAluno = m.idAluno "
                   + "INNER JOIN turma t ON m.idTurma = t.idTurma "
                   + "INNER JOIN usuario_has_turma uht ON t.idTurma = uht.idTurma "
                   + "WHERE uht.idUsuario = ? "
                   + "ORDER BY a.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAluno(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar alunos do professor: " + e.getMessage());
        }
        return lista;
    }

    private Aluno mapearAluno(ResultSet rs) throws SQLException {
        int id = rs.getInt("idAluno");
        String nome = rs.getString("nome");
        Date dataNasc = rs.getDate("dataNascimento");
        String rmRa = rs.getString("rmRa");
        String turma = rs.getString("nomeTurma");
        if (turma == null) {
            turma = "Sem Turma";
        }
        return new Aluno(id, nome, rmRa != null ? rmRa : "", dataNasc, turma);
    }

    public boolean inserir(Aluno aluno) {
        if (rmJaExiste(aluno.getRmRa(), 0)) {
            System.err.println("Já existe um aluno cadastrado com o RM/RA: " + aluno.getRmRa());
            return false;
        }

        String sqlAluno = "INSERT INTO aluno (nome, dataNascimento, endereco, telefone, situacao) VALUES (?, ?, ?, ?, 'Ativo')";
        String sqlMatricula = "INSERT INTO matricula (idAluno, idTurma, dataMatricula, matriculaSituacao) VALUES (?, ?, CURDATE(), 'Ativa')";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);

            int idTurma = obterIdTurmaPorNome(conn, aluno.getTurma());
            if (idTurma <= 0) {
                conn.rollback();
                System.err.println("Turma não encontrada na unidade logada: " + aluno.getTurma());
                return false;
            }

            int novoIdAluno = -1;
            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, aluno.getNome());
                stmt.setDate(2, new Date(aluno.getDataNascimento().getTime()));
                stmt.setString(3, "Endereço Institucional");
                stmt.setString(4, aluno.getRmRa());

                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        novoIdAluno = rs.getInt(1);
                        aluno.setIdAluno(novoIdAluno);
                    }
                }
            }

            if (novoIdAluno != -1) {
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

    public boolean atualizar(Aluno aluno) {
        if (rmJaExiste(aluno.getRmRa(), aluno.getIdAluno())) {
            System.err.println("Já existe outro aluno cadastrado com o RM/RA: " + aluno.getRmRa());
            return false;
        }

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
            if (idTurma > 0) {
                try (PreparedStatement stmtMat = conn.prepareStatement(sqlMatricula)) {
                    stmtMat.setInt(1, idTurma);
                    stmtMat.setInt(2, aluno.getIdAluno());
                    stmtMat.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar aluno: " + e.getMessage());
            return false;
        }
    }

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