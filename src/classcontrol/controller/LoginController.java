/*
 * Controlador da tela de Login.
 * Valida as credenciais no MySQL via UsuarioDAO e abre o MainLayout configurando o perfil logado.
 */
package classcontrol.controller;

import classcontrol.dao.UsuarioDAO;
import classcontrol.model.Usuario;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtSenha;
    @FXML private HBox boxErroLogin;
    @FXML private Label lblErroLogin;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void handleBtnEntrar(ActionEvent event) {
        String login = txtLogin.getText();
        String senha = txtSenha.getText();

        if (login == null || login.trim().isEmpty() || senha == null || senha.trim().isEmpty()) {
            exibirErro("Informe seu login e sua senha para continuar.");
            return;
        }

        Usuario usuarioAutenticado = usuarioDAO.autenticar(login.trim(), senha.trim());

        if (usuarioAutenticado != null) {
            abrirSistemaPrincipal(usuarioAutenticado);
        } else {
            exibirErro("Login ou senha inválidos, ou usuário inativo");
            txtSenha.clear();
            txtSenha.requestFocus();
        }
    }

    private void abrirSistemaPrincipal(Usuario usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/classcontrol/view/MainLayout.fxml"));
            Parent root = loader.load();

            MainLayoutController mainController = loader.getController();
            mainController.configurarUsuarioLogado(usuario);

            Stage stageAtual = (Stage) txtLogin.getScene().getWindow();
            Scene scenePrincipal = new Scene(root);
            stageAtual.setTitle("ClassControl - Diário de Classe Digital");
            stageAtual.setScene(scenePrincipal);
            stageAtual.setResizable(true); // Libera o botão Maximizar em todos os perfis
            stageAtual.centerOnScreen();
            stageAtual.show();

        } catch (IOException ex) {
            exibirErro("Erro interno ao carregar o painel principal.");
            ex.printStackTrace();
        }
    }

    private void exibirErro(String mensagem) {
        lblErroLogin.setText(mensagem);
        boxErroLogin.setVisible(true);
        boxErroLogin.setManaged(true);
    }
}