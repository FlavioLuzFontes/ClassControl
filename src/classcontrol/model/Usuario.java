/**
 * Modelo de dados dos operadores do sistema.
 * Armazena credenciais de acesso (login e senha), dados cadastrais do profissional, perfil de acesso e escola vinculada.
 */

package classcontrol.model;

public class Usuario {

    // ATRIBUTOS
    private int idUsuario;
    private String nome;
    private String cpf;
    private String email;
    private String senha;
    private String telefone;
    private boolean ativo;
    private TipoUsuario tipoUsuario;
    private Escola escola;

    // CONSTRUTOR VAZIO
    public Usuario() {
    }

    // CONSTRUTOR COMPATÍVEL (SEM ESCOLA EXPLÍCITA)
    public Usuario(int idUsuario, String nome, String cpf, String email, String senha, String telefone, boolean ativo, TipoUsuario tipoUsuario) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.ativo = ativo;
        this.tipoUsuario = tipoUsuario;
    }

    // CONSTRUTOR COMPLETO
    public Usuario(int idUsuario, String nome, String cpf, String email, String senha, String telefone, boolean ativo, TipoUsuario tipoUsuario, Escola escola) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.ativo = ativo;
        this.tipoUsuario = tipoUsuario;
        this.escola = escola;
    }

    // GETTERS AND SETTERS
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public Escola getEscola() {
        return escola;
    }

    public void setEscola(Escola escola) {
        this.escola = escola;
    }

    // TO STRING (EXIBE O NOME DO USUÁRIO NOS COMBOBOXES)
    @Override
    public String toString() {
        return nome != null ? nome : "";
    }
}