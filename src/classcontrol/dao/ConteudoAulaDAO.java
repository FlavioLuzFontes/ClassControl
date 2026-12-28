/**
 * Objeto de Acesso a Dados (DAO) para o registro de Conteúdos da Aula.
 * Persiste e recupera anotações pedagógicas e BNCC na tabela 'conteudoAula'.
 */
package classcontrol.dao;

import classcontrol.model.RegistroAula;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Usuario;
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

    private int obterIdPeriodoPadrao(Connection conn) {
        String sql = "SELECT idPeriodoLetivo FROM periodoLetivo LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("idPeriodoLetivo");
            }
        } catch (SQLException ex) {
            // Caso a tabela periodoLetivo ainda não exista no schema, usa 1 como padrão
        }
        return 1;
    }

    private int obterIdUsuarioParaRegistro(Connection conn, String nomeProfessor) {
        if (nomeProfessor != null && !nomeProfessor.trim().isEmpty()) {
            String sql = "SELECT idUsuario FROM usuario WHERE nome LIKE ? LIMIT 1";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, "%" + nomeProfessor.trim() + "%");
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("idUsuario");
                    }
                }
            } catch (SQLException ex) {
                // Fallback para o usuário logado
            }
        }

        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado != null && logado.getIdUsuario() > 0) {
            return logado.getIdUsuario();
        }

        try (PreparedStatement stmt = conn.prepareStatement("SELECT idUsuario FROM usuario LIMIT 1");
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("idUsuario");
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao obter usuário padrão: " + ex.getMessage());
        }
        return 1;
    }

    public List<RegistroAula> listarTodos() {
        List<RegistroAula> lista = new ArrayList<>();
        boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        boolean isProfessor = !isSuperAdmin && logado != null && logado.getTipoUsuario() != null
                && logado.getTipoUsuario().getDescricao().toLowerCase().contains("professor");

        String sql;
        if (isSuperAdmin) {
            sql = "SELECT c.idConteudoAula, t.nomeTurma, s.serie AS ciclo, c.dataAula, "
                + "u.nome AS professor, c.descricaoConteudo, c.recursosUtilizados "
                + "FROM conteudoAula c "
                + "JOIN turma t ON c.idTurma = t.idTurma "
                + "LEFT JOIN serie s ON t.idSerie = s.idSerie "
                + "JOIN usuario u ON c.idUsuario = u.idUsuario "
                + "ORDER BY c.dataAula DESC";
        } else if (isProfessor) {
            sql = "SELECT DISTINCT c.idConteudoAula, t.nomeTurma, s.serie AS ciclo, c.dataAula, "
                + "u.nome AS professor, c.descricaoConteudo, c.recursosUtilizados "
                + "FROM conteudoAula c "
                + "JOIN turma t ON c.idTurma = t.idTurma "
                + "JOIN usuario_has_turma ut ON t.idTurma = ut.idTurma "
                + "LEFT JOIN serie s ON t.idSerie = s.idSerie "
                + "JOIN usuario u ON c.idUsuario = u.idUsuario "
                + "WHERE ut.idUsuario = ? "
                + "ORDER BY c.dataAula DESC";
        } else {
            sql = "SELECT c.idConteudoAula, t.nomeTurma, s.serie AS ciclo, c.dataAula, "
                + "u.nome AS professor, c.descricaoConteudo, c.recursosUtilizados "
                + "FROM conteudoAula c "
                + "JOIN turma t ON c.idTurma = t.idTurma "
                + "LEFT JOIN serie s ON t.idSerie = s.idSerie "
                + "JOIN usuario u ON c.idUsuario = u.idUsuario "
                + "WHERE t.idEscola = ? "
                + "ORDER BY c.dataAula DESC";
        }

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (isProfessor) {
                stmt.setInt(1, logado.getIdUsuario());
            } else if (!isSuperAdmin) {
                stmt.setInt(1, SessaoUsuario.getIdEscolaLogada());
            }

            try (ResultSet rs = stmt.executeQuery()) {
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
            if (idTurma <= 0) {
                System.err.println("Erro ao salvar conteúdo: turma não localizada na escola logada.");
                return false;
            }

            int idPeriodo = obterIdPeriodoPadrao(conn);
            int idUsuario = obterIdUsuarioParaRegistro(conn, reg.getProfessor());
            Date dataSql = Date.valueOf(reg.getDataAula());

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