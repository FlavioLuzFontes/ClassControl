/*
 * Objeto de acesso a dados (DAO) para a entidade TipoUsuario
 * Gerencia os perfis de acesso e cargos da instituição na tabela "tipoUsuario" do MySQL
 */
package classcontrol.dao;

import classcontrol.model.TipoUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TipoUsuarioDAO {
    
    //Listar todos os perfis / cargos cadstrados
    public List<TipoUsuario> listarTodos() {
        List<TipoUsuario> lista = new ArrayList<>();
        String sql = "SELECT idTipoUsuario, funcao FROM tipoUsuario ORDER BY idTipoUsuario ASC";
        
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
                        
            while (rs.next()) {
                TipoUsuario tipo = new TipoUsuario (
                rs.getInt("IDtIPOuSUARIO"),
                rs.getString("funcao")
            );
            lista.add(tipo);
        }
            
    } catch (SQLException ex) {
            System.err.println("Erro ao listar tipos de urusario: " + ex.getMessage());
    }
    return lista;
    }
    
    //Inserir novo perfil/cargo
    public boolean inserir(TipoUsuario tipo) {
        String sql = "INSERTI INTO tipoUsuraio (funcao) VALUES (?)";
        
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, tipo.getDescricao());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    tipo.setIdTipoUsuario(rs.getInt(1));
                }
                }
                return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao inserir tipo de usuario: " + ex.getMessage());
            return false;
        }
     }
    
    //Atualizar perfil/cargo existent
    public boolean atualizar(TipoUsuario tipo) {
        String sql = "UPDATE tipoUsuario SET funcao = ? WHERE idTipoUsuario =?";
        
        try (Connection conn = ConexaoBanco.getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipo.getDescricao());
            stmt.setInt(2, tipo.getIdTipoUsuario());
            stmt.executeUpdate();
            return true;
        }catch (SQLException ex) {
            System.err.println("Erro ao atualizar tipo de usuário: " + ex.getMessage());
            return false;
        }
    }
    
    //Excluir perfil/cargo pelo id
    public boolean excluir(int idTipoUsuario) {
        String sql = "DELETE FROM tipoUsuario WHERE idTipoUsuario = ?";
        
        try (Connection conn = ConexaoBanco.getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
        
            
            stmt.setInt(1, idTipoUsuario);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao excluir tipo de usuário: " + ex.getMessage());
            return false;
        }
    }
}
