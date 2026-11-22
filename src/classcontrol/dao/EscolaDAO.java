/*
 * Objeto de acesso a Dados (DAO) para a entidade Escola. 
* Gerencia as operações de consulta, inserção, atualização e exclusão na tabela 'escola' do MySQL
 */
package classcontrol.dao;

import classcontrol.model.Escola;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EscolaDAO {
    //Listar todas as escolas cadastradas
    public List<Escola> listarTodas(){
        List<Escola> lista = new ArrayList<>();
        String sql = "SELECT idEscola, nomeFantasia, razaoSocial, cnpj, endereco, telefone, email, inep"
                + "FROM escola ODER BY nomeFantasia ASC";
        
        try (Connection conn = ConexaoBanco. getConexao ();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                    Escola escola = new Escola(
                    rs.getInt("idEscola"),
                    rs.getString("nomeFantasia"),
                    rs.getString("razaoSocial"),
                    rs.getString("cnpj"),
                    rs.getString("endereco"),
                    rs.getString("telefone"),
                    rs.getString("email"),
                    rs.getString("inep")
                );
                    lista.add(escola);
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao listar escolas: " + ex.getMessage());
        }
        return lista;
    }
    
    //Inserir nova escola no banco de dados
    public boolean inserir (Escola escola) {
        String sql = "INSERT INTO escola (nomeFantasia, razaoSocial, cnpj, endereco, telefone, email, inep)"
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexaoBanco. getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, escola.getNome());
            stmt.setString(2, escola.getRazaoSocial());
            stmt.setString(3, escola.getCnpj());
            stmt.setString(4, escola.getEndereco());
            stmt.setString(5, escola.getTelefone());
            stmt.setString(6, escola.getEmail());
            stmt.setString(7, escola.getInep());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()){
                    escola.setIdEscola(rs.getInt(1));
                }
            }
            return true;
            
        } catch (SQLException ex) {
            System.err.println("Erro ao inserir escola: " + ex.getMessage());
            return false;
        }
    }
    
    //Atualizar dados de umaescola existente
    public boolean atualizar (Escola escola) {
        String sql = "UPDATE escola SET nomeFantasia = ?, razaoSocial = ?, cnpj = ?, "
                + "endereco = ?, telefone = ?, email = ?, inep = ? WHERE idEscola = ?";
        
        try (Connection conn = ConexaoBanco. getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, escola.getNome());
            stmt.setString(2, escola.getRazaoSocial());
            stmt.setString(3, escola.getCnpj());
            stmt.setString(4, escola.getEndereco());
            stmt.setString(5, escola.getTelefone());
            stmt.setString(6, escola.getEmail());
            stmt.setString(7, escola.getInep());
            stmt.setInt(8, escola.getIdEscola());
            
            stmt.executeUpdate();
            return true;
        } catch(SQLException ex) {
            System.err.println("Erro ao atualizar esocla: " + ex.getMessage());
            return false;
        }
    }
    
    //Excluir uma escola pelo ID
    public boolean excluir(int idEscola) {
        String sql = "DELETE FORM escolaWHERE idEscola = ?";
        
        try (Connection conn = ConexaoBanco.getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEscola);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao excluir escola: " + ex.getMessage());
            return false;
        }
    }
}
