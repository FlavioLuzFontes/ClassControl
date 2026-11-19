/**
 * Objeto de Acesso a Dados (DAO) para o registro de Conteúdos da Aula.
 * Persiste e recupera anotações pedagógicas e BNCC na tabela 'conteudoAula'.
 */
package classcontrol.dao;

import classcontrol.model.RegistroAula;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConteudoAulaDAO {

    private int obterIdTurmaPorNome(Connection conn, String nomeTurma) throws SQLException {
        String sql = "SELECT idTurma FROM turma WHERE nomeTurma = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeTurma);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("idTurma");
            }
        }
        return 1;
    }

    private int obterIdPeriodoPadrao(Connection conn) throws SQLException {
        String sql = "SELECT idPeriodoLetivo FROM periodoLetivo LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt("idPeriodoLetivo");
        }
        return 1;
    }

    private int obterIdUsuarioPadrao(Connection conn) throws SQLException {
        String sql = "SELECT idUsuario FROM usuario LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt("idUsuario");
        }
        return 1;
    }

    public List<RegistroAula> listarTodos() {
        List<RegistroAula> lista = new ArrayList<>();
        String sql = "SELECT c.idConteudoAula, t.nomeTurma, s.serie AS ciclo, c.dataAula, "
                   + "u.nome AS professor, c.descricaoConteudo, c.recursosUtilizados "
                   + "FROM conteudoAula c "
                   + "JOIN turma t ON c.idTurma = t.idTurma "
                   + "LEFT JOIN serie s ON t.idSerie = s.idSerie "
                   + "JOIN usuario u ON c.idUsuario = u.idUsuario "
                   + "ORDER BY c.dataAula DESC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("idConteudoAula");
                String turma = rs.getString("nomeTurma");
                String ciclo = rs.getString("ciclo");
                Date dataSql = rs.getDate("dataAula");
                LocalDate data = dataSql != null ? dataSql.toLocalDate() : LocalDate.now();
                String prof = rs.getString("professor");
                String desc = rs.getString("descricaoConteudo");
                String recursos = rs.getString("recursosUtilizados");

                lista.add(new RegistroAula(id, turma, ciclo != null ? ciclo : "", data, 
                        "Polivalente", prof, "1ª, 2ª", desc, recursos, desc, ""));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar conteúdos de aula: " + e.getMessage());
        }
        return lista;
    }

    public boolean salvarOuAtualizar(RegistroAula reg) {
        String sqlDelete = "DELETE FROM conteudoAula WHERE idTurma = ? AND dataAula = ?";
        String sqlInsert = "INSERT INTO conteudoAula (idTurma, idUsuario, idPeriodoLetivo, dataAula, descricaoConteudo, recursosUtilizados) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            int idTurma = obterIdTurmaPorNome(conn, reg.getTurma());
            int idPeriodo = obterIdPeriodoPadrao(conn);
            int idUsuario = obterIdUsuarioPadrao(conn);
            Date dataSql = Date.valueOf(reg.getDataAula());

            // Remove registro anterior do mesmo dia e turma para atualizar
            try (PreparedStatement stmtDel = conn.prepareStatement(sqlDelete)) {
                stmtDel.setInt(1, idTurma);
                stmtDel.setDate(2, dataSql);
                stmtDel.executeUpdate();
            }

            try (PreparedStatement stmtIns = conn.prepareStatement(sqlInsert)) {
                stmtIns.setInt(1, idTurma);
                stmtIns.setInt(2, idUsuario);
                stmtIns.setInt(3, idPeriodo);
                stmtIns.setDate(4, dataSql);
                stmtIns.setString(5, reg.getConteudosTrabalhados() + " | BNCC: " + reg.getObjetivosBNCC());
                stmtIns.setString(6, reg.getRecursosUtilizados());
                stmtIns.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar conteúdo de aula: " + e.getMessage());
            return false;
        }
    }
}