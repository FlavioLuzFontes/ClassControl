/**
 * Objeto de Acesso a Dados (DAO) para a entidade Turma.
 * Gerencia operações na tabela 'turma' e na associativa 'usuario_has_turma'.
 */
package classcontrol.dao;

import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TurmaDAO {

    private int obterOuCriarIdSerie(Connection conn, String nomeSerie) throws SQLException {
        if (nomeSerie == null || nomeSerie.trim().isEmpty()) {
            nomeSerie = "Geral";
        }

        String sqlSelect = "SELECT idSerie FROM serie WHERE serie = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sqlSelect)) {
            stmt.setString(1, nomeSerie.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idSerie");
                }
            }
        }

        String sqlInsert = "INSERT INTO serie (serie) VALUES (?)";
        try (PreparedStatement stmt = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nomeSerie.trim());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 1;
    }

    private int obterIdUsuarioPorNome(Connection conn, String nomeCompleto) {
        String sql = "SELECT idUsuario FROM usuario WHERE nome LIKE ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + nomeCompleto.trim() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idUsuario");
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter idUsuario: " + e.getMessage());
        }
        return -1;
    }

    public boolean usuarioEstaVinculadoATurma(int idUsuario, String nomeTurma) {
        if (nomeTurma == null || nomeTurma.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM usuario_has_turma ut "
                   + "INNER JOIN turma t ON ut.idTurma = t.idTurma "
                   + "WHERE ut.idUsuario = ? AND t.nomeTurma = ? LIMIT 1";
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            stmt.setString(2, nomeTurma.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar vínculo docente na turma: " + e.getMessage());
            return false;
        }
    }

    public List<Turma> listarTodas() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (!SessaoUsuario.isSuperAdmin() && logado != null && logado.getTipoUsuario() != null) {
            String cargo = logado.getTipoUsuario().getDescricao().toLowerCase();
            if (cargo.contains("professor")) {
                return listarPorProfessor(logado.getIdUsuario());
            }
        }

        List<Turma> lista = new ArrayList<>();
        boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();

        String sqlTurma = isSuperAdmin
                ? "SELECT t.idTurma, t.nomeTurma, s.serie AS ciclo, t.sala, t.horario "
                    + "FROM turma t LEFT JOIN serie s ON t.idSerie = s.idSerie ORDER BY t.idTurma ASC"
                : "SELECT t.idTurma, t.nomeTurma, s.serie AS ciclo, t.sala, t.horario "
                    + "FROM turma t LEFT JOIN serie s ON t.idSerie = s.idSerie "
                    + "WHERE t.idEscola = ? ORDER BY t.idTurma ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmtTurma = conn.prepareStatement(sqlTurma)) {

            if (!isSuperAdmin) {
                stmtTurma.setInt(1, SessaoUsuario.getIdEscolaLogada());
            }

            try (ResultSet rsTurma = stmtTurma.executeQuery()) {
                while (rsTurma.next()) {
                    lista.add(montarTurmaComProfessores(conn, rsTurma));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar turmas: " + e.getMessage());
        }
        return lista;
    }

    public List<Turma> listarPorProfessor(int idUsuario) {
        List<Turma> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT t.idTurma, t.nomeTurma, s.serie AS ciclo, t.sala, t.horario "
                   + "FROM turma t "
                   + "LEFT JOIN serie s ON t.idSerie = s.idSerie "
                   + "INNER JOIN usuario_has_turma ut ON t.idTurma = ut.idTurma "
                   + "WHERE ut.idUsuario = ? "
                   + "ORDER BY t.idTurma ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarTurmaComProfessores(conn, rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar turmas do professor: " + e.getMessage());
        }
        return lista;
    }

    private Turma montarTurmaComProfessores(Connection conn, ResultSet rsTurma) throws SQLException {
        int id = rsTurma.getInt("idTurma");
        String nome = rsTurma.getString("nomeTurma");
        String ciclo = rsTurma.getString("ciclo");
        if (ciclo == null || ciclo.isEmpty()) {
            ciclo = rsTurma.getString("sala");
        }
        String horario = rsTurma.getString("horario");

        String sqlProfs = "SELECT u.nome, COALESCE(ut.disciplina, 'Polivalente') AS disciplina "
                        + "FROM usuario_has_turma ut "
                        + "JOIN usuario u ON ut.idUsuario = u.idUsuario "
                        + "WHERE ut.idTurma = ?";

        List<String> profsDaTurma = new ArrayList<>();
        try (PreparedStatement stmtProfs = conn.prepareStatement(sqlProfs)) {
            stmtProfs.setInt(1, id);
            try (ResultSet rsProfs = stmtProfs.executeQuery()) {
                while (rsProfs.next()) {
                    profsDaTurma.add(rsProfs.getString("nome") + " (" + rsProfs.getString("disciplina") + ")");
                }
            }
        }

        String profsConcatenados = profsDaTurma.isEmpty() ? "" : String.join("; ", profsDaTurma);
        return new Turma(id, nome, ciclo, horario, profsConcatenados);
    }

    public boolean inserir(Turma turma) {
        String sqlInsert = "INSERT INTO turma (idTurma, nomeTurma, idSerie, sala, horario, idEscola) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE turma SET nomeTurma = ?, idSerie = ?, sala = ?, horario = ? WHERE idTurma = ? AND idEscola = ?";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            int idSerie = obterOuCriarIdSerie(conn, turma.getSala());

            try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                stmt.setInt(1, turma.getIdTurma());
                stmt.setString(2, turma.getNomeTurma());
                stmt.setInt(3, idSerie);
                stmt.setString(4, turma.getSala());
                stmt.setString(5, turma.getHorario());
                stmt.setInt(6, SessaoUsuario.getIdEscolaLogada());
                stmt.executeUpdate();
            } catch (SQLException exDup) {
                if (exDup.getMessage() != null && exDup.getMessage().contains("Duplicate entry")) {
                    try (PreparedStatement stmtUp = conn.prepareStatement(sqlUpdate)) {
                        stmtUp.setString(1, turma.getNomeTurma());
                        stmtUp.setInt(2, idSerie);
                        stmtUp.setString(3, turma.getSala());
                        stmtUp.setString(4, turma.getHorario());
                        stmtUp.setInt(5, turma.getIdTurma());
                        stmtUp.setInt(6, SessaoUsuario.getIdEscolaLogada());
                        int linhasAfetadas = stmtUp.executeUpdate();

                        if (linhasAfetadas == 0) {
                            conn.rollback();
                            System.err.println("Código de turma " + turma.getIdTurma() + " já está em uso em outra unidade escolar. Informe outro código.");
                            return false;
                        }
                    }
                } else {
                    conn.rollback();
                    throw exDup;
                }
            }

            salvarVinculosProfessores(conn, turma.getIdTurma(), turma.getProfessoresVinculados());

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir/atualizar turma: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizar(Turma turma) {
        return inserir(turma);
    }

    private void salvarVinculosProfessores(Connection conn, int idTurma, String profsConcatenados) throws SQLException {
        String sqlDelete = "DELETE FROM usuario_has_turma WHERE idTurma = ?";
        try (PreparedStatement stmtDel = conn.prepareStatement(sqlDelete)) {
            stmtDel.setInt(1, idTurma);
            stmtDel.executeUpdate();
        }

        if (profsConcatenados == null || profsConcatenados.trim().isEmpty()) {
            return;
        }

        String sqlInsert = "INSERT IGNORE INTO usuario_has_turma (idUsuario, idTurma, disciplina) VALUES (?, ?, ?)";
        String[] itens = profsConcatenados.split("; ");

        for (String item : itens) {
            String[] partes = item.split("\\(");
            String nomeProf = partes[0].trim();
            String disciplina = (partes.length > 1) ? partes[1].replace(")", "").trim() : "Polivalente";
            int idUsuario = obterIdUsuarioPorNome(conn, nomeProf);

            if (idUsuario > 0) {
                try (PreparedStatement stmtIns = conn.prepareStatement(sqlInsert)) {
                    stmtIns.setInt(1, idUsuario);
                    stmtIns.setInt(2, idTurma);
                    stmtIns.setString(3, disciplina);
                    stmtIns.executeUpdate();
                }
            } else {
                System.err.println("Aviso: Professor '" + nomeProf + "' não encontrado na tabela usuario.");
            }
        }
    }

    public boolean excluir(int idTurma) {
        String sqlVinculos = "DELETE FROM usuario_has_turma WHERE idTurma = ?";
        String sqlTurma = "DELETE FROM turma WHERE idTurma = ?";

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtV = conn.prepareStatement(sqlVinculos)) {
                stmtV.setInt(1, idTurma);
                stmtV.executeUpdate();
            }

            try (PreparedStatement stmtT = conn.prepareStatement(sqlTurma)) {
                stmtT.setInt(1, idTurma);
                stmtT.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao excluir turma: " + e.getMessage());
            return false;
        }
    }
}