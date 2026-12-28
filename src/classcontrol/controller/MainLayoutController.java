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

    @FXML private BorderPane mainPane;
    @FXML private Label lblUsuarioLogado;
    @FXML private Button btnEscola;
    @FXML private Button btnUsuarios;
    @FXML private Button btnTurmas;
    @FXML private Button btnAlunos;
    @FXML private Button btnConteudo;
    @FXML private Button btnFrequencia;
    @FXML private Button btnNotas;
    @FXML private Button btnRelatorios;

    private Object controladorAtual;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void configurarUsuarioLogado(Usuario usuario) {
        SessaoUsuario.setUsuarioLogado(usuario);

        if (usuario != null) {
            String cargo = (usuario.getTipoUsuario() != null) ? usuario.getTipoUsuario().getDescricao() : "Operador";
            String nomeExibicao = usuario.getNome().replace("(Master)", "").trim();
            boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();

            if (isSuperAdmin) {
                lblUsuarioLogado.setText(nomeExibicao + " (Mantenedor)");
            } else {
                String escola = (usuario.getEscola() != null && usuario.getEscola().getNome() != null)
                        ? " | " + usuario.getEscola().getNome()
                        : "";
                lblUsuarioLogado.setText(nomeExibicao + " (" + cargo + ")" + escola);
            }

            String cargoLower = cargo.toLowerCase();
            boolean isDiretor = cargoLower.contains("diretor");
            boolean isCoordenador = cargoLower.contains("coordenador");
            boolean isOficialAdmin = cargoLower.contains("oficial")
                    || cargoLower.contains("secretar")
                    || cargoLower.contains("admin");

            // 1. Escolas: exclusivo do Mantenedor / SuperAdmin
            if (!isSuperAdmin) {
                ocultarBotao(btnEscola);
            }

            // 2. Usuários: apenas SuperAdmin, Diretor e Oficial Administrativo
            if (!isSuperAdmin && !isDiretor && !isOficialAdmin) {
                ocultarBotao(btnUsuarios);
            }

            // 3. Turmas: oculto apenas para Professor (Coordenador visualiza em modo leitura)
            if (!isSuperAdmin && !isDiretor && !isOficialAdmin && !isCoordenador) {
                ocultarBotao(btnTurmas);
            }

            // 4. Oficial Administrativo: sem acesso a Conteúdos e Notas; Frequência vira Busca Ativa
            if (isOficialAdmin && !isSuperAdmin && !isDiretor) {
                ocultarBotao(btnConteudo);
                ocultarBotao(btnNotas);
                if (btnFrequencia != null) {
                    btnFrequencia.setText(" Busca Ativa");
                }
            }
        }
    }

    private void ocultarBotao(Button btn) {
        if (btn != null) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }

    private boolean confirmarSaidaTelaAtual() {
        if (controladorAtual instanceof NotaController) {
            return ((NotaController) controladorAtual).podeSair();
        }
        if (controladorAtual instanceof FrequenciaController) {
            return ((FrequenciaController) controladorAtual).podeSair();
        }
        if (controladorAtual instanceof ConteudoAulaController) {
            return ((ConteudoAulaController) controladorAtual).podeSair();
        }
        if (controladorAtual instanceof TurmaController) {
            return ((TurmaController) controladorAtual).podeSair();
        }
        if (controladorAtual instanceof UsuarioController) {
            return ((UsuarioController) controladorAtual).podeSair();
        }
        if (controladorAtual instanceof AlunoController) {
            return ((AlunoController) controladorAtual).podeSair();
        }
        return true;
    }

    public void carregarCentro(String fxmlNome) {
        if (!confirmarSaidaTelaAtual()) {
            return;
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
    private void handleBtnEscola(ActionEvent event) {
        carregarCentro("EscolaView");
    }

    @FXML
    private void handleBtnUsuarios(ActionEvent event) {
        carregarCentro("UsuarioView");
    }

    @FXML
    private void handleBtnTurmas(ActionEvent event) {
        carregarCentro("TurmaView");
    }

    @FXML
    private void handleBtnAlunos(ActionEvent event) {
        carregarCentro("AlunoView");
    }

    @FXML
    private void handleBtnConteudo(ActionEvent event) {
        carregarCentro("ConteudoAulaView");
    }

    @FXML
    private void handleBtnFrequencia(ActionEvent event) {
        carregarCentro("FrequenciaView");
    }

    @FXML
    private void handleBtnNotas(ActionEvent event) {
        carregarCentro("NotaView");
    }

    @FXML
    private void handleBtnRelatorios(ActionEvent event) {
        carregarCentro("RelatoriosView");
    }

    @FXML
    private void handleBtnSair(ActionEvent event) {
        if (!confirmarSaidaTelaAtual()) {
            return;
        }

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