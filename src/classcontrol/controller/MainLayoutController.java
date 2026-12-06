/**
 * Controlador do layout principal (menu lateral e barra de topo).
 * Gerencia a navegação entre as telas do sistema realizando, sessão multi-escola e controle de acesso por perfil. 
 */

package classcontrol.controller;

import classcontrol.model.SessaoUsuario;
import classcontrol.model.Usuario;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainLayoutController implements Initializable {

    @FXML
    private BorderPane mainPane;
    
    @FXML
    private Label lblUsuarioLogado;
    
    @FXML
    private Button btnEscola;
    
    @FXML
    private Button btnUsuarios;
    
    @FXML
    private Button btnTurmas;
    
    private Object controladorAtual;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Inicialização de componentes, se necessário
        // Inicialização padrão
    }
    
    /**
     * Recebe o usuário autenticado no login, registra na SessaoUsuario, atualiza o cabeçalho e ajusta permissões do menu.
     */
    
    public void configurarUsuarioLogado(Usuario usuario) {
        SessaoUsuario.setUsuarioLogado(usuario);
        
        if (usuario != null) {
            String cargo = (usuario.getTipoUsuario() != null) ? usuario.getTipoUsuario().getDescricao() : "Operador";
            String escola = (usuario.getEscola() != null && usuario.getEscola().getNome() != null)
                    ? " | " + usuario.getEscola().getNome()
                    : "";
            lblUsuarioLogado.setText(usuario.getNome() + " (" + cargo + ")" + escola);
            
            // Controle de acesso: perfil docente visualiza apenas módulos pedagógicos
            String cargoLower = cargo.toLowerCase();
            boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();
            boolean isGestaoLocal = isSuperAdmin
                    || cargoLower.contains("diretor")
                    || cargoLower.contains("coordenador")
                    || cargoLower.contains("admin")
                    || cargoLower.contains("secretar")
                    || cargoLower.contains("oficial");
            
            // Apenas o Mantenedor/Master gerencia o cadstro globalde Escolas clientes
            if (!isSuperAdmin) {
                ocultarBotao(btnEscola);
            }
            
            //Apenas gestão (local ou master) gerencia Usuarios e Turmas
            if (!isGestaoLocal){
                ocultarBotao(btnUsuarios);
                ocultarBotao(btnTurmas);
            }
        }
    }
    
    private void ocultarBotao(Button btn) {
        if (btn != null) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }
    
    /**
     * Carrega dinamicamente qualquer view FXML no centro do BorderPane
     */
    // Variável que guarda qual tela está aberta no centro no momento
    //Carrega ao centro e coloca as travas de saída sem salvamento
    public void carregarCentro(String fxmlNome){
        // 1. Trava paa NOTAS
        if (controladorAtual instanceof NotaController){
            if(!((NotaController) controladorAtual).podeSair()) {
                return;
            }
        }
        
        //2. Trava para FRQUÊNCIA
        if (controladorAtual instanceof FrequenciaController){
            if(!((FrequenciaController) controladorAtual).podeSair()){
                return;
            }
        }
        
        //3. Trava para CONTEUDO DA AULA
        if (controladorAtual instanceof ConteudoAulaController){
            if(!((ConteudoAulaController) controladorAtual).podeSair()){
                return;
            }
        }
        
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/classcontrol/view/" + fxmlNome + ".fxml"));
            Node view = loader.load();
        
            controladorAtual = loader.getController();
            
            mainPane.setCenter(view);
        } catch (IOException e){
            System.err.println("Erro ao carregar a tella: " + fxmlNome);
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBtnEscola(ActionEvent event) {
        System.out.println("Navegar para Escola");
        carregarCentro("EscolaView");
    }

    @FXML
    private void handleBtnUsuarios(ActionEvent event) {
        System.out.println("Navegar para Usuários");
        carregarCentro("UsuarioView");
    }

    @FXML
    private void handleBtnTurmas(ActionEvent event) {
        System.out.println("Navegar para Turmas");
        carregarCentro("TurmaView");
    }

    @FXML
    private void handleBtnAlunos(ActionEvent event) {
        System.out.println("Navegar para Alunos");
        carregarCentro("AlunoView");
    }

    @FXML
    private void handleBtnConteudo(ActionEvent event) {
        System.out.println("Navegar para Conteúdos da Aula");
        carregarCentro("ConteudoAulaView");
    }

    @FXML
    private void handleBtnFrequencia(ActionEvent event) {
        System.out.println("Navegar para Frequência");
        carregarCentro("FrequenciaView");
    }

    @FXML
    private void handleBtnNotas(ActionEvent event) {
        System.out.println("Navegar para Notas");
        carregarCentro("NotaView");
    }

    @FXML
    private void handleBtnRelatorios(ActionEvent event) {
        System.out.println("Navegar para Relatórios");
        carregarCentro("RelatoriosView");
    }

    @FXML
    private void handleBtnSair(ActionEvent event) {
        SessaoUsuario.limparSessao();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/classcontrol/view/LoginView.fxml"));
            Parent root = loader.load();
            Stage stageAtual = (Stage) mainPane.getScene().getWindow();
            stageAtual.setTitle("ClassControl - Acesso ao Sistema");
            stageAtual.setResizable(false);
            stageAtual.setScene(new Scene(root));
            stageAtual.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}