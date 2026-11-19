/**
 * Classe de visualização/inicialização do formulário de Cadastro de Usuários.
 * Controla os campos e ações da interface para registrar novos docentes, gestores e operadores do sistema.
 */

package classcontrol.view;

//IMPORTAÇÃO DA CLASSE USUÁRIO E DO SCANNER
import classcontrol.model.Usuario;
import java.util.Scanner;

public class CadastroUsuarioView {

    //CHAMADA DO MÉTODO
    public void exibirTela() {

        //ENTRADA DE DADOS - INICIAR O SCANNER E O USUARIO
        Scanner entrada = new Scanner(System.in);

        Usuario usuario = new Usuario();

        //CABEÇALHO
        System.out.println("===========================================");
        System.out.println("      CLASSCONTROL - CADASTRO USUÁRIO");
        System.out.println("===========================================");
        System.out.println();

        //ENTRADA DE DADOS
        System.out.print("Nome: ");
        usuario.setNome(entrada.nextLine());

        System.out.print("CPF: ");
        usuario.setCpf(entrada.nextLine());

        System.out.print("E-mail: ");
        usuario.setEmail(entrada.nextLine());

        System.out.print("Telefone: ");
        usuario.setTelefone(entrada.nextLine());

        System.out.print("Senha: ");
        usuario.setSenha(entrada.nextLine());

        usuario.setAtivo(true); //TODO USUÁRIO, CADASTRO INICIAL É ATIVO, POIS ENTENDO QUE ELE ESTÁ ENTRANDO NA UNIDADE AGORA, PORTANTO SEMPRE ATIVO. FICA INATIVO QUANDO É DESLIGADO DA UNIDADE.

        //IMPRESSÃO NA TELA DO RESULTADO DA INSERSÃO DE DADOS
        System.out.println();
        System.out.println("===========================================");
        System.out.println("Cadastro do usuário realizado com sucesso!");
        System.out.println("===========================================");
        System.out.println();

        System.out.println("Dados cadastrados:");
        System.out.println("-------------------------------------------");
        System.out.println("ID.............: " + usuario.getIdUsuario()); //GERADO AUTOMATICAMENTE PELO BANCO DE DADOS
        System.out.println("Nome...........: " + usuario.getNome());
        System.out.println("CPF............: " + usuario.getCpf());
        System.out.println("E-mail.........: " + usuario.getEmail());
        System.out.println("Telefone.......: " + usuario.getTelefone());
        System.out.println("Situação.......: " + (usuario.isAtivo() ? "Ativo" : "Inativo"));
        System.out.println("-------------------------------------------");

    }

}