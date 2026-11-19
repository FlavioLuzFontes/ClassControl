/**
 * *Gerenciador de conexão com o banco de dados MySQL (diario_digital)
 * Fornece métodos estáticos para abrir e fechar conexão JDBC
 * 
 */

package classcontrol.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBanco {
    
    private static final String URL = "jdbc:mysql://localhost:3306/diario_digital?useTimezone=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true"; //<- endereço do banco de dados
    private static final String USUARIO = "root"; //<- local para colocar o nome de usuário do MySQL.
    private static final String SENHA = "root1"; //<- local para colocar a senha de acesso ao MySQL. Substituir "root1" pela senha
    
    public static Connection getConexao() throws SQLException{
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, SENHA);
            
        } catch (ClassNotFoundException e){
            throw new SQLException("Driver MySQL não encontrado nas bibliotecas: " + e.getMessage());
        }
           
    }
    
    public static void fecharConexao(Connection conn){
        if (conn != null){
            try{
                conn.close();
                
            } catch (SQLException e){
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
                
            }
            
        }
    }
}
