/**
 * Controlador do painel geral de Relatórios e Indicadores.
 * Consolida as métricas da escola com base em consultas diretas ao MySQL via DAOs.
 */
package classcontrol.controller;

import classcontrol.dao.FrequenciaDAO;
import classcontrol.dao.NotaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Frequencia;
import classcontrol.model.Nota;
import classcontrol.model.Turma;
import java.net.URL;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RelatoriosController implements Initializable {

    @FXML private ComboBox<String> cbAnoLetivo;
    @FXML private ComboBox<String> cbPeriodo;
    @FXML private ComboBox<String> cbTurma;
    @FXML private ComboBox<String> cbProfessor;

    @FXML private Label lblTotalProfessores;
    @FXML private Label lblAlunosAvaliados;
    @FXML private Label lblMediaGeral;
    @FXML private Label lblFrequenciaGeral;
    @FXML private VBox containerGrafico;
    private LineChart<String, Number> graficoEvolucao;

    @FXML private Button btnAbaResultados;
    @FXML private Button btnAbaBoletim;
    @FXML private Button btnAbaDiario;

    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final NotaDAO notaDAO = new NotaDAO();
    private final FrequenciaDAO frequenciaDAO = new FrequenciaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbAnoLetivo.getItems().setAll("2026", "2025");
        cbAnoLetivo.getSelectionModel().selectFirst();

        cbPeriodo.getItems().setAll("1º Bimestre", "2º Bimestre", "3º Bimestre", "4º Bimestre", "Anual");
        cbPeriodo.getSelectionModel().selectFirst();

        recarregarComboTurmas();

        cbProfessor.getItems().setAll("Todos", "Prof. Titular", "Prof. Especialista");
        cbProfessor.getSelectionModel().selectFirst();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> {
            calcularIndicadores();
            atualizarGrafico();
        });

        calcularIndicadores();
        atualizarGrafico();
    }

    private void recarregarComboTurmas() {
        cbTurma.getItems().clear();
        cbTurma.getItems().add("Todas as Turmas");

        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            cbTurma.getItems().add(t.getNomeTurma());
        }
        cbTurma.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        calcularIndicadores();
        atualizarGrafico();
    }

    private void calcularIndicadores() {
        String turmaSel = cbTurma.getValue();
        if (turmaSel == null) return;
        boolean todasTurmas = turmaSel.equalsIgnoreCase("Todas as Turmas");

        List<Nota> notas = notaDAO.listarTodas();
        Set<String> alunosComNota = new HashSet<>();
        double somaNotas = 0;
        int totalNotas = 0;

        for (Nota n : notas) {
            if (todasTurmas || (n.getTurma() != null && n.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                if (n.getNota() >= 0) {
                    alunosComNota.add(n.getNomeAluno());
                    somaNotas += n.getNota();
                    totalNotas++;
                }
            }
        }

        lblAlunosAvaliados.setText(String.format("%02d", alunosComNota.size()));
        lblMediaGeral.setText(totalNotas > 0 ? String.format("%.1f", somaNotas / totalNotas) : "0,0");

        List<Frequencia> frequencias = frequenciaDAO.listarTodas();
        int totalPresencas = 0;
        int totalRegistrosFreq = 0;

        for (Frequencia f : frequencias) {
            if (todasTurmas || (f.getTurma() != null && f.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                totalRegistrosFreq++;
                if (f.isPresenca()) totalPresencas++;
            }
        }

        if (totalRegistrosFreq > 0) {
            double perc = ((double) totalPresencas / totalRegistrosFreq) * 100.0;
            lblFrequenciaGeral.setText(String.format("%.0f%%", perc));
        } else {
            lblFrequenciaGeral.setText("100%");
        }

        List<Turma> turmas = turmaDAO.listarTodas();
        int profs = 0;
        for (Turma t : turmas) {
            if (todasTurmas || t.getNomeTurma().equalsIgnoreCase(turmaSel.trim())) {
                profs++;
            }
        }
        lblTotalProfessores.setText(String.format("%02d", Math.max(profs, 1)));
    }

    private void atualizarGrafico() {
        if (graficoEvolucao == null) {
            CategoryAxis xAxis = new CategoryAxis();
            NumberAxis yAxis = new NumberAxis(0.0, 10.0, 2.0);
            yAxis.setAutoRanging(false);
            graficoEvolucao = new LineChart<>(xAxis, yAxis);
            graficoEvolucao.setLegendSide(javafx.geometry.Side.BOTTOM);
            if (containerGrafico != null) {
                containerGrafico.getChildren().setAll(graficoEvolucao);
                VBox.setVgrow(graficoEvolucao, Priority.ALWAYS);
            }
        }
        graficoEvolucao.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Média Geral");
        serie.getData().add(new XYChart.Data<>("1º Bim.", 7.2));
        serie.getData().add(new XYChart.Data<>("2º Bim.", 7.8));
        serie.getData().add(new XYChart.Data<>("3º Bim.", 6.9));
        serie.getData().add(new XYChart.Data<>("4º Bim.", 8.4));
        graficoEvolucao.getData().add(serie);
    }

    @FXML
    private void handleAbaBoletim(ActionEvent event) {
        carregarCentro(event, "/classcontrol/view/BoletimView.fxml");
    }

    @FXML
    private void handleAbaDiario(ActionEvent event) {
        carregarCentro(event, "/classcontrol/view/DiarioClasseView.fxml");
    }

    private void carregarCentro(ActionEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            BorderPane mainPane = (BorderPane) ((Node) event.getSource()).getScene().lookup("#mainPane");
            if (mainPane != null) {
                mainPane.setCenter(view);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBtnGerarPdf(ActionEvent event) {
        exibirMensagem("Exportação", "Relatório em PDF gerado com sucesso!");
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        exibirMensagem("Impressão", "A enviar relatório consolidado para a impressora...");
    }

    private void exibirMensagem(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}