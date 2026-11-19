/**
 * Classe de visualização/inicialização do formulário de Cadastro da Escola.
 * Configura o carregamento dos elementos gráficos e regras de tela para inserção dos dados da instituição de ensino.
 */

package classcontrol.view;

//IMPORTAR A CLASSE ESCOLA E O SCANNER PARA PERMITIR INSERÇÃO DE DADOS PELO USUÁRIO
import classcontrol.model.Escola;
import java.util.Scanner;


public class CadastroEscolaView {
   
    //CRIAÇÃO DO MÉTODO PARA EXIBIR A TELA
    public void exibirTela() {
        //CRIAÇÃO DOS OBJETOS DE EXIBIRTELA
        Scanner entrada = new Scanner(System.in);

        Escola escola = new Escola();
        
        //CABEÇALHO DA TELA
        System.out.println("===========================================");
        System.out.println("      CLASSCONTROL - CADASTRO DE ESCOLA");
        System.out.println("===========================================");
        System.out.println();
        
        //CAPTURA DE DADOS
        System.out.print("Nome da Escola: ");
        escola.setNome(entrada.nextLine());

        System.out.print("CNPJ: ");
        escola.setCnpj(entrada.nextLine());

        System.out.print("Endereço: ");
        escola.setEndereco(entrada.nextLine());

        System.out.print("Telefone: ");
        escola.setTelefone(entrada.nextLine());

        System.out.print("E-mail: ");
        escola.setEmail(entrada.nextLine());

        System.out.print("Código INEP: ");
        escola.setInep(entrada.nextLine());
        
        
        //CONFIRMAÇÃO DO CADASTRO FINALIZADO
        System.out.println();
        System.out.println("===========================================");
        System.out.println("CADASTRO DA ESCOLA REALIZADO COM SUCESSO!");
        System.out.println("===========================================");
        System.out.println();

        System.out.println("Dados cadastrados:");
        System.out.println("-------------------------------------------");
        System.out.println("ID da Escola...: " + escola.getIdEscola()); //será gerado automaticamente pelo banco de dados, após a implementação
        System.out.println("Nome da Escola: " + escola.getNome());
        System.out.println("CNPJ..........: " + escola.getCnpj());
        System.out.println("Endereço......: " + escola.getEndereco());
        System.out.println("Telefone......: " + escola.getTelefone());
        System.out.println("E-mail........: " + escola.getEmail());
        System.out.println("INEP..........: " + escola.getInep());
        System.out.println("-------------------------------------------");
}
    
}
