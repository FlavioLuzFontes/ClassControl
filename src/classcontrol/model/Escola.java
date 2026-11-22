/**
 * Modelo de dados da instituição de ensino.
 * Armazena informações cadastrais como nome da escola, razão social, código INEP/MEC, endereço e dados de contato institucional.
 */

package classcontrol.model;

public class Escola {

    // ATRIBUTOS
    private int idEscola;
    private String nome;
    private String razaoSocial;
    private String cnpj;
    private String endereco;
    private String telefone;
    private String email;
    private String inep;

    // CONSTRUTOR VAZIO - PERMITE CRIAÇÃO DO OBJETO E PREENCHIMENTO POSTERIOR
    public Escola() {
    }

    // CONSTRUTOR COMPATÍVEL (SEM RAZÃO SOCIAL EXPLÍCITA)
    public Escola(int idEscola, String nome, String cnpj, String endereco, String telefone, String email, String inep) {
        this.idEscola = idEscola;
        this.nome = nome;
        this.razaoSocial = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.telefone = telefone;
        this.email = email;
        this.inep = inep;
    }

    // CONSTRUTOR COMPLETO
    public Escola(int idEscola, String nome, String razaoSocial, String cnpj, String endereco, String telefone, String email, String inep) {
        this.idEscola = idEscola;
        this.nome = nome;
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.telefone = telefone;
        this.email = email;
        this.inep = inep;
    }

    // GETTERS AND SETTERS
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

    public String getRazaoSocial() {
        if (razaoSocial != null && !razaoSocial.trim().isEmpty()) {
            return razaoSocial;
        }
        return nome;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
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

    // TO STRING (EXIBE O NOME DA ESCOLA NOS COMBOBOXES)
    @Override
    public String toString() {
        return nome != null ? nome : "";
    }
}