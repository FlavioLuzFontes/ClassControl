/**
 * Objeto de Acesso a Dados (DAO) para a Chamada / Frequência Escolar.
 * Realiza operações de registro e leitura na tabela 'frequencia'.
 */
package classcontrol.dao;

import classcontrol.model.Frequencia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class FrequenciaDAO {

    private int obterIdMatriculaPorNomeEAluno(Connection conn, String nomeAluno) throws SQLException {
        String sql = "SELECT m.idMatricula FROM matricula m "
                   + "JOIN aluno a ON m.idAluno = a.idAluno "
                   + "WHERE a.nome = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeAluno);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("idMatricula");
            }
        }
        return 1;
    }

    private int obterIdConteudoAulaPadrao(Connection conn) throws SQLException {
        String sql = "SELECT idConteudoAula FROM conteudoAula LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt("idConteudoAula");
        }
        return 1;
    }

    public List<Frequencia> listarTodas() {
        List<Frequencia> lista = new ArrayList<>();
        String sql = "SELECT f.idFrequencia, a.nome AS nomeAluno, t.nomeTurma, c.dataAula, f.presenca, f.observacoes "
                   + "FROM frequencia f "
                   + "JOIN matricula m ON f.idMatricula = m.idMatricula "
                   + "JOIN aluno a ON m.idAluno = a.idAluno "
                   + "JOIN turma t ON m.idTurma = t.idTurma "
                   + "JOIN conteudoAula c ON f.idConteudoAula = c.idConteudoAula "
                   + "ORDER BY c.dataAula DESC, a.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            int ordem = 1;
            while (rs.next()) {
                int id = rs.getInt("idFrequencia");
                String aluno = rs.getString("nomeAluno");
                String turma = rs.getString("nomeTurma");
                Date data = rs.getDate("dataAula");
                boolean presenca = rs.getBoolean("presenca");
                String obs = rs.getString("observacoes");

                lista.add(new Frequencia(id, String.format("%02d", ordem++), aluno, turma, data, presenca, obs != null ? obs : ""));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar frequência: " + e.getMessage());
        }
        return lista;
    }

    public boolean salvarChamada(List<Frequencia> itens, String nomeTurma, java.util.Date dataAula) {
        String sqlInsert = "INSERT INTO frequencia (idConteudoAula, idMatricula, presenca, observacoes) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            int idConteudo = obterIdConteudoAulaPadrao(conn);

            for (Frequencia f : itens) {
                int idMatricula = obterIdMatriculaPorNomeEAluno(conn, f.getNomeAluno());
                try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                    stmt.setInt(1, idConteudo);
                    stmt.setInt(2, idMatricula);
                    stmt.setBoolean(3, f.isPresenca());
                    stmt.setString(4, f.getObservacoes());
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar lista de frequência: " + e.getMessage());
            return false;
        }
    }
}