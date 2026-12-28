/*
 * Objeto de Acesso a Dados (DAO) para a entidade Escola.
 * Gerencia as operações de consulta, inserção, atualização e exclusão na tabela 'escola' do MySQL.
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

    public boolean cnpjJaExiste(String cnpj, int idEscolaIgnorar) {
        if (cnpj == null || cnpj.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM escola WHERE REPLACE(REPLACE(REPLACE(cnpj, '.', ''), '/', ''), '-', '') = ? "
                   + "AND idEscola <> ? LIMIT 1";
        String cnpjLimpo = cnpj.replaceAll("[^0-9]", "");
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cnpjLimpo);
            stmt.setInt(2, idEscolaIgnorar);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao verificar CNPJ duplicado: " + ex.getMessage());
            return false;
        }
    }

    public boolean inepJaExiste(String inep, int idEscolaIgnorar) {
        if (inep == null || inep.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM escola WHERE TRIM(inep) = ? AND idEscola <> ? LIMIT 1";
        try (Connection conn = ConexaoBanco.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, inep.trim());
            stmt.setInt(2, idEscolaIgnorar);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao verificar INEP duplicado: " + ex.getMessage());
            return false;
        }
    }

    // LISTAR TODAS AS ESCOLAS CADASTRADAS
    public List<Escola> listarTodas() {
        List<Escola> lista = new ArrayList<>();
        String sql = "SELECT idEscola, nomeFantasia, razaoSocial, cnpj, endereco, telefone, email, inep "
                   + "FROM escola ORDER BY nomeFantasia ASC";

        try (Connection conn = ConexaoBanco.getConexao();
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

    // INSERIR NOVA ESCOLA NO BANCO DE DADOS
    public boolean inserir(Escola escola) {
        if (cnpjJaExiste(escola.getCnpj(), 0)) {
            System.err.println("Já existe uma escola cadastrada com o CNPJ: " + escola.getCnpj());
            return false;
        }
        if (inepJaExiste(escola.getInep(), 0)) {
            System.err.println("Já existe uma escola cadastrada com o INEP: " + escola.getInep());
            return false;
        }

        String sql = "INSERT INTO escola (nomeFantasia, razaoSocial, cnpj, endereco, telefone, email, inep) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.getConexao();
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
                if (rs.next()) {
                    escola.setIdEscola(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException ex) {
            System.err.println("Erro ao inserir escola: " + ex.getMessage());
            return false;
        }
    }

    // ATUALIZAR DADOS DE UMA ESCOLA EXISTENTE
    public boolean atualizar(Escola escola) {
        if (cnpjJaExiste(escola.getCnpj(), escola.getIdEscola())) {
            System.err.println("Já existe outra escola cadastrada com o CNPJ: " + escola.getCnpj());
            return false;
        }
        if (inepJaExiste(escola.getInep(), escola.getIdEscola())) {
            System.err.println("Já existe outra escola cadastrada com o INEP: " + escola.getInep());
            return false;
        }

        String sql = "UPDATE escola SET nomeFantasia = ?, razaoSocial = ?, cnpj = ?, "
                   + "endereco = ?, telefone = ?, email = ?, inep = ? WHERE idEscola = ?";

        try (Connection conn = ConexaoBanco.getConexao();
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
        } catch (SQLException ex) {
            System.err.println("Erro ao atualizar escola: " + ex.getMessage());
            return false;
        }
    }

    // EXCLUIR UMA ESCOLA PELO ID
    public boolean excluir(int idEscola) {
        String sql = "DELETE FROM escola WHERE idEscola = ?";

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