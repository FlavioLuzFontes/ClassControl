/**
 * Objeto de Acesso a Dados (DAO) para a entidade Usuario.
 * Gerencia o cadastro de docentes e gestores, listagem de professores ativos e autenticação no sistema.
 */

package classcontrol.dao;

import classcontrol.model.Escola;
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

    // MÉTODO AUXILIAR: BUSCA A PRIMEIRA ESCOLA CADASTRADA COMO PADRÃO CASO NÃO SEJA INFORMADA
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

    // LISTAR TODOS OS USUÁRIOS COM SEU PERFIL E ESCOLA VINCULADA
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

                lista.add(usuario);
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao listar usuários: " + ex.getMessage());
        }
        return lista;
    }
    
    //Listar usuário filtrados por Escola (Multi-Escola)
    public List<Usuario> listarPorEscola(int idEscola){
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.idUsuario, u.nome, u.login, u.senha, u.situacao, "
                    + "t.idTipoUsuario, tfuncao, e.idEscola, e.nomeFantasia "
                    + "FROM usuario u "
                    + "JOIN tipoUsuario t ON u.idTipoUsuario = t.idTipoUsuario "
                    + "LEFT JOIN escola e ON u.idEscola = e.idEscola "
                    + "WHERE u.idEscola = ? "
                    + "ORDER BY u.nome ASC";

        try (Connection conn = ConexaoBanco.getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEscola);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()){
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
                    usuario.setEmail(rs.getString("Login"));
                    usuario.setSenha(rs.getString("senha"));
                    usuario.setAtivo(rs.getInt("situacao") ==1);
                    usuario.setTipoUsuario(tipo);
                    usuario.setEscola(escola);
                    
                    lista.add(usuario);
                }
            }
        } catch (SQLException ex){
            System.err.println("Erro ao listar usuários da escola: " + ex.getMessage());
        }
        return lista;
    }

    // LISTAR APENAS PROFESSORES ATIVOS PARA PREENCHER O COMBO NA TELA DE TURMAS
    public List<Usuario> listarProfessoresAtivos() {
        List<Usuario> professores = new ArrayList<>();
        List<Usuario> todos = listarTodos();

        for (Usuario u : todos) {
            if (u.isAtivo() && u.getTipoUsuario() != null
                    && u.getTipoUsuario().getDescricao().toLowerCase().contains("professor")) {
                professores.add(u);
            }
        }
        return professores;
    }

    // INSERIR NOVO USUÁRIO NO BANCO DE DADOS
    public boolean inserir(Usuario usuario) {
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

    // ATUALIZAR DADOS DE UM USUÁRIO EXISTENTE
    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE usuario SET nome = ?, login = ?, senha = ?, "
                   + "idTipoUsuario = ?, situacao = ?, idEscola = ? WHERE idUsuario = ?";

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

            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao atualizar usuário: " + ex.getMessage());
            return false;
        }
    }

    // EXCLUIR USUÁRIO PELO ID
    public boolean excluir(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE idUsuario = ?";

        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao excluir usuário: " + ex.getMessage());
            return false;
        }
    }

    // AUTENTICAR USUÁRIO PARA O LOGIN NO SISTEMA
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
                    usuario.setAtivo(true);
                    usuario.setTipoUsuario(tipo);
                    usuario.setEscola(escola);

                    return usuario;
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao autenticar usuário: " + ex.getMessage());
        }
        return null;
    }
}