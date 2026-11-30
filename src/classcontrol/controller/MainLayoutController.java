/**
 * Controlador do layout principal (menu lateral e barra de topo).
 * Gerencia a navegação entre as telas do sistema realizando a troca de views no centro do BorderPane.
 */

package classcontrol.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class MainLayoutController implements Initializable {

    @FXML
    private BorderPane mainPane;
    
    @FXML
    private Label lblUsuarioLogado;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Inicialização de componentes, se necessário
    }
    
    /**
     * Carrega dinamicamente qualquer view FXML no centro do BorderPane
     */
    // Variável que guarda qual tela está aberta no centro no momento
    private Object controladorAtual;

    //Carrega ao centro e coloca as travas de saída sem salvamento
    public void carregarCentro(String fxmlNome) {
        // 1. Trava para NOTAS
        if (controladorAtual instanceof NotaController) {
            NotaController nc = (NotaController) controladorAtual;
            if (!nc.podeSair()) {
                return;
            }
        }

        // 2. Trava para FREQUÊNCIA
        if (controladorAtual instanceof FrequenciaController) {
            FrequenciaController fc = (FrequenciaController) controladorAtual;
            if (!fc.podeSair()) {
                return;
            }
        }

        // 3. Trava para CONTEÚDO DA AULA
        if (controladorAtual instanceof ConteudoAulaController) {
            ConteudoAulaController cc = (ConteudoAulaController) controladorAtual;
            if (!cc.podeSair()) {
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/classcontrol/view/" + fxmlNome + ".fxml"));
            Node view = loader.load();

            controladorAtual = loader.getController();

            mainPane.setCenter(view);
        } catch (IOException e) {
            System.err.println("Erro ao carregar a tela: " + fxmlNome);
            e.printStackTrace();
        }
    }
    
    
    @FXML
    private void handleBtnEscola(ActionEvent event){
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
        Platform.exit();
        System.exit(0);
    }
}