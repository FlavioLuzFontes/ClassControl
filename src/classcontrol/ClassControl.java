/**
 * Classe principal da aplicação (Main).
 * Responsável pelo ciclo de vida inicial do JavaFX, carregamento do layout base e start do sistema.
 */

package classcontrol;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClassControl {

    // Classe interna que cuida da janela gráfica
    public static class JanelaPrincipal extends Application {
        @Override
        public void start(Stage primaryStage) throws Exception {
            Parent root = FXMLLoader.load(getClass().getResource("/classcontrol/view/MainLayout.fxml"));
            Scene scene = new Scene(root);
            primaryStage.setTitle("ClassControl - Diário de Classe Digital");
            primaryStage.setScene(scene);
            primaryStage.show();
        }
    }

    public static void main(String[] args) {
        // Inicia a aplicação gráfica sem acionar a verificação rígida da JVM
        Application.launch(JanelaPrincipal.class, args);
    }
}