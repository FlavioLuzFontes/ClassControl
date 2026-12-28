/**
 * Objeto de Acesso a Dados (DAO) para a entidade Usuario.
 * Gerencia o cadastro de docentes e gestores, listagem de professores ativos e autenticação no sistema.
 */
package classcontrol.dao;

import classcontrol.model.Escola;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.TipoUsuario;
import classcontrol.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private int obterIdEscolaPadrao(Connection conn) throws SQLException {
        String sql = "SELECT idEscola FROM escola LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("idEscola");
            }
        }
        return 1;
    }

    // VALIDA SE JÁ EXISTE UM USUÁRIO COM O MESMO LOGIN
    public boolean loginJaExiste(String login, int idUsuarioIgnorar) {
        if (login == null || login.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM usuario WHERE LOWER(login) = LOWER(?) AND idUsuario <> ? LIMIT 1";
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login.trim());
            stmt.setInt(2, idUsuarioIgnorar);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao verificar login duplicado: " + ex.getMessage());
            return false;
        }
    }

    // VALIDA SE O OPERADOR LOGADO TEM PERMISSÃO PARA GERENCIAR O PERFIL ALVO
    public boolean podeGerenciarPerfil(String funcaoAlvo) {
        if (funcaoAlvo == null) {
            return false;
        }
        String alvo = funcaoAlvo.trim();

        if (SessaoUsuario.isSuperAdmin()) {
            return true;
        }

        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado == null || logado.getTipoUsuario() == null) {
            return false;
        }

        String perfilLogado = logado.getTipoUsuario().getDescricao().trim().toLowerCase();

        // Diretor e Oficial Administrativo gerenciam todos os perfis da unidade, exceto Mantenedor
        if (perfilLogado.contains("diretor") || perfilLogado.contains("oficial") || perfilLogado.contains("secretar")) {
            return !alvo.equalsIgnoreCase("Mantenedor") && !alvo.equalsIgnoreCase("Master");
        }

        return false;
    }

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.idUsuario, u.nome, u.login, u.senha, u.situacao, "
                   + "t.idTipoUsuario, t.funcao, e.idEscola, e.nomeFantasia "
                   + "FROM usuario u "
                   + "JOIN tipoUsuario t ON u.idTipoUsuario = t.idTipoUsuario "
                   + "LEFT JOIN escola e ON u.idEscola = e.idEscola "
                   + "ORDER BY u.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao listar usuários: " + ex.getMessage());
        }
        return lista;
    }

    // LISTAR USUÁRIOS DA ESCOLA (OCULTA O MANTENEDOR/MASTER)
    public List<Usuario> listarPorEscola(int idEscola) {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.idUsuario, u.nome, u.login, u.senha, u.situacao, "
                   + "t.idTipoUsuario, t.funcao, e.idEscola, e.nomeFantasia "
                   + "FROM usuario u "
                   + "JOIN tipoUsuario t ON u.idTipoUsuario = t.idTipoUsuario "
                   + "LEFT JOIN escola e ON u.idEscola = e.idEscola "
                   + "WHERE u.idEscola = ? AND LOWER(t.funcao) NOT IN ('mantenedor', 'master') AND u.situacao = 1 "
                   + "ORDER BY u.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEscola);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearUsuario(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao listar usuários da escola: " + ex.getMessage());
        }
        return lista;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        TipoUsuario tipo = new TipoUsuario(
            rs.getInt("idTipoUsuario"),
            rs.getString("funcao")
        );

        Escola escola = new Escola();
        escola.setIdEscola(rs.getInt("idEscola"));
        escola.setNome(rs.getString("nomeFantasia"));

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("idUsuario"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("login"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setAtivo(rs.getInt("situacao") == 1);
        usuario.setTipoUsuario(tipo);
        usuario.setEscola(escola);
        return usuario;
    }

    public List<Usuario> listarProfessoresAtivos() {
        List<Usuario> professores = new ArrayList<>();
        Usuario logado = SessaoUsuario.getUsuarioLogado();

        List<Usuario> base = (SessaoUsuario.isSuperAdmin() || logado == null || logado.getEscola() == null)
                ? listarTodos()
                : listarPorEscola(logado.getEscola().getIdEscola());

        for (Usuario u : base) {
            if (u.isAtivo() && u.getTipoUsuario() != null
                    && u.getTipoUsuario().getDescricao().toLowerCase().contains("professor")) {
                professores.add(u);
            }
        }
        return professores;
    }

    public boolean inserir(Usuario usuario) {
        String funcaoAlvo = (usuario.getTipoUsuario() != null) ? usuario.getTipoUsuario().getDescricao() : null;
        if (!podeGerenciarPerfil(funcaoAlvo)) {
            System.err.println("Acesso negado para cadastrar perfil: " + funcaoAlvo);
            return false;
        }

        if (loginJaExiste(usuario.getEmail(), 0)) {
            System.err.println("Já existe um usuário com este login: " + usuario.getEmail());
            return false;
        }

        String sql = "INSERT INTO usuario (nome, login, senha, idTipoUsuario, situacao, idEscola) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int idEscola = (usuario.getEscola() != null && usuario.getEscola().getIdEscola() > 0)
                    ? usuario.getEscola().getIdEscola()
                    : obterIdEscolaPadrao(conn);

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setInt(4, usuario.getTipoUsuario().getIdTipoUsuario());
            stmt.setInt(5, usuario.isAtivo() ? 1 : 0);
            stmt.setInt(6, idEscola);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setIdUsuario(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao inserir usuário: " + ex.getMessage());
            return false;
        }
    }

    public boolean atualizar(Usuario usuario) {
        String funcaoAlvo = (usuario.getTipoUsuario() != null) ? usuario.getTipoUsuario().getDescricao() : null;
        if (!podeGerenciarPerfil(funcaoAlvo)) {
            System.err.println("Acesso negado para atualizar perfil: " + funcaoAlvo);
            return false;
        }

        if (loginJaExiste(usuario.getEmail(), usuario.getIdUsuario())) {
            System.err.println("Já existe outro usuário com este login: " + usuario.getEmail());
            return false;
        }

        String sql = SessaoUsuario.isSuperAdmin()
                ? "UPDATE usuario SET nome = ?, login = ?, senha = ?, idTipoUsuario = ?, situacao = ?, idEscola = ? WHERE idUsuario = ?"
                : "UPDATE usuario SET nome = ?, login = ?, senha = ?, idTipoUsuario = ?, situacao = ?, idEscola = ? WHERE idUsuario = ? AND idEscola = ?";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int idEscola = (usuario.getEscola() != null && usuario.getEscola().getIdEscola() > 0)
                    ? usuario.getEscola().getIdEscola()
                    : obterIdEscolaPadrao(conn);

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setInt(4, usuario.getTipoUsuario().getIdTipoUsuario());
            stmt.setInt(5, usuario.isAtivo() ? 1 : 0);
            stmt.setInt(6, idEscola);
            stmt.setInt(7, usuario.getIdUsuario());

            if (!SessaoUsuario.isSuperAdmin()) {
                Usuario logado = SessaoUsuario.getUsuarioLogado();
                stmt.setInt(8, logado.getEscola().getIdEscola());
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erro ao atualizar usuário: " + ex.getMessage());
            return false;
        }
    }

    public boolean inativar(int idUsuario, String funcaoAlvo) {
        if (!podeGerenciarPerfil(funcaoAlvo)) {
            System.err.println("Acesso negado para inativar perfil: " + funcaoAlvo);
            return false;
        }

        String sql = SessaoUsuario.isSuperAdmin()
                ? "UPDATE usuario SET situacao = 0 WHERE idUsuario = ?"
                : "UPDATE usuario SET situacao = 0 WHERE idUsuario = ? AND idEscola = ?";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            if (!SessaoUsuario.isSuperAdmin()) {
                Usuario logado = SessaoUsuario.getUsuarioLogado();
                stmt.setInt(2, logado.getEscola().getIdEscola());
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erro ao inativar usuário: " + ex.getMessage());
            return false;
        }
    }

    public boolean excluir(int idUsuario) {
        if (!SessaoUsuario.isSuperAdmin()) {
            System.err.println("Apenas o Mantenedor pode excluir fisicamente um registro.");
            return false;
        }

        String sql = "DELETE FROM usuario WHERE idUsuario = ?";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erro ao excluir usuário: " + ex.getMessage());
            return false;
        }
    }

    public Usuario autenticar(String login, String senha) {
        String sql = "SELECT u.idUsuario, u.nome, u.login, u.senha, u.situacao, "
                   + "t.idTipoUsuario, t.funcao, e.idEscola, e.nomeFantasia "
                   + "FROM usuario u "
                   + "JOIN tipoUsuario t ON u.idTipoUsuario = t.idTipoUsuario "
                   + "LEFT JOIN escola e ON u.idEscola = e.idEscola "
                   + "WHERE u.login = ? AND u.senha = ? AND u.situacao = 1 LIMIT 1";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao autenticar usuário: " + ex.getMessage());
        }
        return null;
    }
}