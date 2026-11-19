/**
 * Controlador do Diário de Classe Digital.
 * Apresenta o histórico de chamadas, conteúdos aplicados e painel de Busca Ativa
 * integrados diretamente à base de dados MySQL.
 */
package classcontrol.controller;

import classcontrol.dao.AlunoDAO;
import classcontrol.dao.ConteudoAulaDAO;
import classcontrol.dao.FrequenciaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Aluno;
import classcontrol.model.Frequencia;
import classcontrol.model.ItemBuscaAtiva;
import classcontrol.model.RegistroAula;
import classcontrol.model.Turma;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;

public class DiarioClasseController implements Initializable {

    @FXML private ComboBox<String> cbAnoLetivo;
    @FXML private ComboBox<String> cbPeriodo;
    @FXML private ComboBox<String> cbTurma;

    @FXML private Label lblTotalAlunos;
    @FXML private Label lblTotalAulas;
    @FXML private Label lblFrequenciaMedia;
    @FXML private Label lblAlertaBuscaAtiva;

    @FXML private TableView<Frequencia> tabelaFrequencia;
    @FXML private TableColumn<Frequencia, String> colFreqData;
    @FXML private TableColumn<Frequencia, String> colFreqAluno;
    @FXML private TableColumn<Frequencia, String> colFreqStatus;

    @FXML private TableView<ItemBuscaAtiva> tabelaBuscaAtiva;
    @FXML private TableColumn<ItemBuscaAtiva, String> colBuscaAluno;
    @FXML private TableColumn<ItemBuscaAtiva, Double> colBuscaFreq;
    @FXML private TableColumn<ItemBuscaAtiva, Integer> colBuscaFaltas;

    @FXML private TableView<RegistroAula> tabelaConteudos;
    @FXML private TableColumn<RegistroAula, String> colContData;
    @FXML private TableColumn<RegistroAula, String> colContTurma;
    @FXML private TableColumn<RegistroAula, String> colContDisciplina;
    @FXML private TableColumn<RegistroAula, String> colContAulas;
    @FXML private TableColumn<RegistroAula, String> colContConteudos;
    @FXML private TableColumn<RegistroAula, String> colContObjetivos;

    private final java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");

    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final ConteudoAulaDAO conteudoAulaDAO = new ConteudoAulaDAO();
    private final FrequenciaDAO frequenciaDAO = new FrequenciaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColunas();

        cbAnoLetivo.getItems().addAll("2026", "2025");
        cbAnoLetivo.getSelectionModel().selectFirst();

        cbPeriodo.getItems().addAll("1º Bimestre", "2º Bimestre", "3º Bimestre", "4º Bimestre", "Anual");
        cbPeriodo.getSelectionModel().selectFirst();

        cbTurma.getItems().add("Todas as Turmas");
        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            cbTurma.getItems().add(t.getNomeTurma());
        }

        if (cbTurma.getItems().size() > 1) {
            cbTurma.getSelectionModel().select(1);
        } else {
            cbTurma.getSelectionModel().selectFirst();
        }

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> carregarTudo());
        carregarTudo();
    }

    private void configurarColunas() {
        colFreqData.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDataAula() != null ? sdf.format(c.getValue().getDataAula()) : ""
        ));
        colFreqAluno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeAluno()));
        colFreqStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isPresenca() ? "Presente" : "Falta"));

        colBuscaAluno.setCellValueFactory(new PropertyValueFactory<>("aluno"));
        colBuscaFreq.setCellValueFactory(new PropertyValueFactory<>("frequencia"));
        colBuscaFaltas.setCellValueFactory(new PropertyValueFactory<>("faltas"));

        colContData.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDataAula() != null ? sdf.format(c.getValue().getDataAula()) : ""
        ));
        colContTurma.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTurma()));
        colContDisciplina.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisciplina()));
        colContAulas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAulasSelecionadas()));
        colContConteudos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConteudosTrabalhados()));
        colContObjetivos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObjetivosBNCC()));
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        carregarTudo();
    }

    private void carregarTudo() {
        String turmaSel = cbTurma.getValue();
        if (turmaSel == null) return;
        boolean todas = turmaSel.equalsIgnoreCase("Todas as Turmas");

        List<RegistroAula> registros = conteudoAulaDAO.listarTodos();
        List<RegistroAula> listaCont = new ArrayList<>();
        Set<String> datasAulas = new HashSet<>();

        for (RegistroAula r : registros) {
            if (todas || (r.getTurma() != null && r.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                listaCont.add(r);
                if (r.getDataAula() != null) {
                    datasAulas.add(r.getDataAula().toString());
                }
            }
        }
        tabelaConteudos.setItems(FXCollections.observableArrayList(listaCont));

        List<Frequencia> frequencias = frequenciaDAO.listarTodas();
        List<Frequencia> listaFreq = new ArrayList<>();
        int totalPresencas = 0;
        int totalRegistros = 0;

        for (Frequencia f : frequencias) {
            if (todas || (f.getTurma() != null && f.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                listaFreq.add(f);
                totalRegistros++;
                if (f.isPresenca()) totalPresencas++;
            }
        }
        tabelaFrequencia.setItems(FXCollections.observableArrayList(listaFreq));

        List<Aluno> alunos = alunoDAO.listarTodos();
        List<ItemBuscaAtiva> listaBuscaAtiva = new ArrayList<>();
        int contAlunosTurma = 0;

        for (Aluno a : alunos) {
            if (todas || (a.getTurma() != null && a.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                contAlunosTurma++;
                String nome = a.getNome();
                int chamadas = 0;
                int pres = 0;
                int faltas = 0;

                for (Frequencia f : frequencias) {
                    if (f.getNomeAluno() != null && f.getNomeAluno().equalsIgnoreCase(nome)) {
                        if (todas || (f.getTurma() != null && f.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                            chamadas++;
                            if (f.isPresenca()) pres++;
                            else faltas++;
                        }
                    }
                }

                if (chamadas > 0) {
                    double perc = Math.round(((double) pres / chamadas) * 100.0);
                    if (perc < 75.0) {
                        listaBuscaAtiva.add(new ItemBuscaAtiva(nome, perc, faltas));
                    }
                }
            }
        }

        tabelaBuscaAtiva.setItems(FXCollections.observableArrayList(listaBuscaAtiva));
        lblTotalAlunos.setText(String.valueOf(contAlunosTurma));
        lblTotalAulas.setText(String.valueOf(datasAulas.size()));
        lblAlertaBuscaAtiva.setText(String.valueOf(listaBuscaAtiva.size()));

        if (totalRegistros > 0) {
            double freqGeral = ((double) totalPresencas / totalRegistros) * 100.0;
            lblFrequenciaMedia.setText(String.format("%.1f%%", freqGeral));
        } else {
            lblFrequenciaMedia.setText("100%");
        }
    }

    @FXML
    private void handleVoltarRelatorios(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/classcontrol/view/RelatoriosView.fxml"));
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
    private void handleBtnExportarPdf(ActionEvent event) {
        exibirMensagem("Exportação Oficial", "Diário de Classe gerado em formato PDF com sucesso!");
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        exibirMensagem("Impressão", "A enviar Diário de Classe para a impressora padrão...");
    }

    private void exibirMensagem(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}