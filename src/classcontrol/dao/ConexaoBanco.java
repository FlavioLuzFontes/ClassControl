/**
 * *Gerenciador de conexão com o banco de dados MySQL (diario_digital)
 * Fornece métodos estáticos para abrir e fechar conexão JDBC
 * 
 */

package classcontrol.dao;

import java.io. FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoBanco {
    
    public static Connection getConexao()throws SQLException{
        Properties props = new Properties();
        try(FileInputStream fis = new FileInputStream("config.properties")){
            props.load(fis);
        } catch (IOException e){
            throw new SQLException("Arquivo config.properties não encontrado na raiz do sistema.", e);
        }
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");
        
        return DriverManager.getConnection(url, user, password);
           
    }
    
}
