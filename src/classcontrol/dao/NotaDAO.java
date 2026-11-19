/**
 * Objeto de Acesso a Dados (DAO) para Avaliações e Lançamento de Notas.
 * Realiza operações de registro e leitura nas tabelas 'nota' e 'atividadeAvaliativa'.
 */
package classcontrol.dao;

import classcontrol.model.Nota;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NotaDAO {

    private int obterIdMatriculaPorNome(Connection conn, String nomeAluno) throws SQLException {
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

    private int obterIdAtividadePadrao(Connection conn) throws SQLException {
        String sql = "SELECT idAtividadeAvaliativa FROM atividadeAvaliativa LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt("idAtividadeAvaliativa");
        }
        return 1;
    }

    public List<Nota> listarTodas() {
        List<Nota> lista = new ArrayList<>();
        String sql = "SELECT n.idNota, a.nome AS nomeAluno, a.telefone AS rmRa, t.nomeTurma, "
                   + "at.descricao AS descAtividade, at.dataAplicacao, n.nota "
                   + "FROM nota n "
                   + "JOIN matricula m ON n.idMatricula = m.idMatricula "
                   + "JOIN aluno a ON m.idAluno = a.idAluno "
                   + "JOIN turma t ON m.idTurma = t.idTurma "
                   + "JOIN atividadeAvaliativa at ON n.idAtividadeAvaliativa = at.idAtividadeAvaliativa "
                   + "ORDER BY a.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            int ordem = 1;
            while (rs.next()) {
                int id = rs.getInt("idNota");
                String aluno = rs.getString("nomeAluno");
                String rm = rs.getString("rmRa");
                String turma = rs.getString("nomeTurma");
                String desc = rs.getString("descAtividade");
                Date dataSql = rs.getDate("dataAplicacao");
                LocalDate data = dataSql != null ? dataSql.toLocalDate() : LocalDate.now();
                double valorNota = rs.getDouble("nota");

                lista.add(new Nota(id, String.format("%02d", ordem++), rm != null ? rm : "", 
                        aluno, turma, data, "Prova", desc, valorNota, "", false));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar notas: " + e.getMessage());
        }
        return lista;
    }

    public boolean salvarNotas(List<Nota> listaNotas) {
        String sql = "INSERT INTO nota (idMatricula, idAtividadeAvaliativa, nota) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nota = VALUES(nota)";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            int idAtividade = obterIdAtividadePadrao(conn);

            for (Nota n : listaNotas) {
                if (n.getNota() >= 0.0) {
                    int idMatricula = obterIdMatriculaPorNome(conn, n.getNomeAluno());
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setInt(1, idMatricula);
                        stmt.setInt(2, idAtividade);
                        stmt.setDouble(3, n.getNota());
                        stmt.executeUpdate();
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar notas: " + e.getMessage());
            return false;
        }
    }
}