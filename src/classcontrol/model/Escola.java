/**
 * Modelo de dados da instituição de ensino.
 * Armazena informações cadastrais como nome da escola, código INEP/MEC, endereço e dados de contato institucional.
 */

package classcontrol.model;


public class Escola {
//ATRIBUTOS
    private int idEscola;
    private String nome;
    private String cnpj;
    private String endereco;
    private String telefone;
    private String email;
    private String inep;
  
    
// CONSTRUTOR VAZIO - PERMITE CRIAÇÃO DO OBJETO E PREENCHIMENTO POSTERIOR

    public Escola() {
    }
    
// CONSTRUTOR COMPLETO

    public Escola(int idEscola, String nome, String cnpj, String endereco, String telefone, String email, String inep) {
        this.idEscola = idEscola;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.telefone = telefone;
        this.email = email;
        this.inep = inep;
    }
    
// GET AND SETTERS

    public int getIdEscola() {
        return idEscola;
    }

    public void setIdEscola(int idEscola) {
        this.idEscola = idEscola;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getInep() {
        return inep;
    }

    public void setInep(String inep) {
        this.inep = inep;
    }
    
    
//TO STRING

    @Override
    public String toString() {
        return "Escola{" + "idEscola=" + idEscola + ", nome=" + nome + ", cnpj=" + cnpj + ", endereco=" + endereco + ", telefone=" + telefone + ", email=" + email + ", inep=" + inep + '}';
    }
    
}



