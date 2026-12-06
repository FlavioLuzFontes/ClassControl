/**
 * Gerenciador de Sessão do Usuário Logado (Multi-Escola.
 * Mantém os dados do operador autenticado e identifica se possui privilégio global (Mantenedor/Administrador
 */
    
package classcontrol.model;

public class SessaoUsuario {
    private static Usuario usuarioLogado;
    public static void setUsuarioLogado(Usuario usuario){
        usuarioLogado = usuario;
    }
    
    public static Usuario getUsuarioLogado(){
        return usuarioLogado;
    }
    
    public static void limparSessao(){
        usuarioLogado = null;
    }
    
    //Retorna o ID da escola do usuario logado ( ou 1 como fallback)
    public static int getIdEscolaLogada(){
        if(usuarioLogado != null && usuarioLogado.getEscola() != null && usuarioLogado.getEscola().getIdEscola() > 0){
            return usuarioLogado.getEscola().getIdEscola();
        }
        return 1;
    }
    
    //Retrona true apenas para o administrador dono do sistema (Mantenedor / Master)
    public static boolean isSuperAdmin(){
        if(usuarioLogado == null || usuarioLogado.getTipoUsuario() == null){
            return false;
        }
        String cargo = usuarioLogado.getTipoUsuario().getDescricao().toLowerCase();
        return cargo.contains("mantenedor") || cargo.contains("master") || cargo.contains("super");
    }
    
}
