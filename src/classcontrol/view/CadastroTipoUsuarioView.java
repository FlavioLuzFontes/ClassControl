/**
 * Classe de visualização/inicialização do formulário de Perfis de Usuário.
 * Gerencia a interface de cadastro de novas permissões e níveis de acesso (Admin, Professor, Coordenação).
 */

package classcontrol.view;

//IMPORTAR TIPOUSUARIO E SCANNER
import classcontrol.model.TipoUsuario;
import java.util.Scanner;

public class CadastroTipoUsuarioView {

    //CRIAÇÃO DO MÉTODO PARA EXIBIR A TELA
    public void exibirTela() {

        //CRIAÇÃO DO MÉTIDO PARA INSERIR DADOS
        Scanner entrada = new Scanner(System.in);

        //CHAMANDO O TIPOUSUARIO PARA INSERIR DADOS
        TipoUsuario tipoUsuario = new TipoUsuario();

        System.out.println("===========================================");
        System.out.println("   CLASSCONTROL - CADASTRO TIPO USUÁRIO");
        System.out.println("===========================================");
        System.out.println();

        //IMPRESSÃO DO RESULTADO  
        // NAS PRÓXIMAS ETAPAS SERÁ IMPLEMENTADO A POSSIBILIDADE DE CADASTRAR MAIS TIPOS
        System.out.print("Descrição: ");
        tipoUsuario.setDescricao(entrada.nextLine());

        System.out.println();
        System.out.println("===========================================");
        System.out.println("Cadastro do tipo de usuário realizado com sucesso!");
        System.out.println("===========================================");
        System.out.println();

        System.out.println("Dados cadastrados:");
        System.out.println("-------------------------------------------");
        System.out.println("ID.............: " + tipoUsuario.getIdTipoUsuario()); //GERADO AUTOMATICAMENTE PELO BANCO DE DADOS
        System.out.println("Descrição......: " + tipoUsuario.getDescricao());
        System.out.println("-------------------------------------------");

    }

}