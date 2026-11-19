/**
 * Controlador da tela de Boletim Escolar da Turma.
 * Consolida notas e frequências diretamente do MySQL via DAOs.
 */
package classcontrol.controller;

import classcontrol.dao.AlunoDAO;
import classcontrol.dao.FrequenciaDAO;
import classcontrol.dao.NotaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Aluno;
import classcontrol.model.Frequencia;
import classcontrol.model.ItemBoletim;
import classcontrol.model.Nota;
import classcontrol.model.Turma;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;

public class BoletimController implements Initializable {

    @FXML private ComboBox<String> cbTurma;
    @FXML private ComboBox<String> cbPeriodo;
    @FXML private TableView<ItemBoletim> tabelaBoletim;
    @FXML private TableColumn<ItemBoletim, String> colAluno;
    @FXML private TableColumn<ItemBoletim, Double> colNota1;
    @FXML private TableColumn<ItemBoletim, Double> colNota2;
    @FXML private TableColumn<ItemBoletim, Double> colNota3;
    @FXML private TableColumn<ItemBoletim, Double> colMedia;
    @FXML private TableColumn<ItemBoletim, Double> colFrequencia;
    @FXML private TableColumn<ItemBoletim, String> colSituacao;

    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final NotaDAO notaDAO = new NotaDAO();
    private final FrequenciaDAO frequenciaDAO = new FrequenciaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colAluno.setCellValueFactory(new PropertyValueFactory<>("aluno"));
        colNota1.setCellValueFactory(new PropertyValueFactory<>("nota1"));
        colNota2.setCellValueFactory(new PropertyValueFactory<>("nota2"));
        colNota3.setCellValueFactory(new PropertyValueFactory<>("nota3"));
        colMedia.setCellValueFactory(new PropertyValueFactory<>("media"));
        colFrequencia.setCellValueFactory(new PropertyValueFactory<>("frequencia"));
        colSituacao.setCellValueFactory(new PropertyValueFactory<>("situacao"));

        cbPeriodo.getItems().setAll("1º Bimestre", "2º Bimestre", "3º Bimestre", "4º Bimestre", "Anual");
        cbPeriodo.getSelectionModel().selectFirst();

        cbTurma.getItems().clear();
        cbTurma.getItems().add("Todas as Turmas");

        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            cbTurma.getItems().add(t.getNomeTurma());
        }
        cbTurma.getSelectionModel().selectFirst();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> carregarDadosBoletim());
        cbPeriodo.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> carregarDadosBoletim());

        carregarDadosBoletim();
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        carregarDadosBoletim();
    }

    private void carregarDadosBoletim() {
        String turmaSel = cbTurma.getValue();
        if (turmaSel == null) return;
        boolean todas = turmaSel.equalsIgnoreCase("Todas as Turmas");

        List<Aluno> alunos = alunoDAO.listarTodos();
        List<Nota> notasBanco = notaDAO.listarTodas();
        List<Frequencia> freqBanco = frequenciaDAO.listarTodas();
        List<ItemBoletim> itens = new ArrayList<>();

        for (Aluno a : alunos) {
            if (!todas) {
                if (a.getTurma() == null || !a.getTurma().trim().equalsIgnoreCase(turmaSel.trim())) {
                    continue;
                }
            }

            String nome = a.getNome();
            List<Double> notasValidas = new ArrayList<>();

            for (Nota n : notasBanco) {
                if (n.getNomeAluno() != null && n.getNomeAluno().equalsIgnoreCase(nome)) {
                    if (todas || (n.getTurma() != null && n.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                        if (n.getNota() >= 0) {
                            notasValidas.add(n.getNota());
                        }
                    }
                }
            }

            double n1 = notasValidas.size() > 0 ? notasValidas.get(0) : 0.0;
            double n2 = notasValidas.size() > 1 ? notasValidas.get(1) : 0.0;
            double n3 = notasValidas.size() > 2 ? notasValidas.get(2) : 0.0;

            double media = 0.0;
            if (!notasValidas.isEmpty()) {
                double soma = 0;
                for (Double v : notasValidas) soma += v;
                media = Math.round((soma / notasValidas.size()) * 10.0) / 10.0;
            }

            int totalAulas = 0;
            int presencas = 0;
            for (Frequencia f : freqBanco) {
                if (f.getNomeAluno() != null && f.getNomeAluno().equalsIgnoreCase(nome)) {
                    if (todas || (f.getTurma() != null && f.getTurma().equalsIgnoreCase(turmaSel.trim()))) {
                        totalAulas++;
                        if (f.isPresenca()) presencas++;
                    }
                }
            }

            double freqPerc = totalAulas > 0 ? Math.round(((double) presencas / totalAulas) * 100.0) : 100.0;
            String situacao = (media >= 6.0 && freqPerc >= 75.0) ? "Aprovado" : (media >= 4.0 ? "Recuperação" : "Reprovado");

            itens.add(new ItemBoletim(nome, n1, n2, n3, media, freqPerc, situacao));
        }

        tabelaBoletim.setItems(FXCollections.observableArrayList(itens));
    }

    @FXML
    private void handleBtnExportarPdf(ActionEvent event) {
        processarEmissao("Exportação em PDF");
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        processarEmissao("Impressão");
    }

    private void processarEmissao(String acao) {
        ItemBoletim sel = tabelaBoletim.getSelectionModel().getSelectedItem();
        String turma = cbTurma.getValue() != null ? cbTurma.getValue() : "Geral";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Emissão de Boletim");

        if (sel != null) {
            confirm.setHeaderText("Aluno selecionado: " + sel.getAluno());
            confirm.setContentText("Deseja gerar o boletim individual ou da turma inteira?");
            ButtonType btnInd = new ButtonType("Individual");
            ButtonType btnTur = new ButtonType("Turma Completa");
            ButtonType btnCan = new ButtonType("Cancelar", ButtonType.CANCEL.getButtonData());
            confirm.getButtonTypes().setAll(btnInd, btnTur, btnCan);

            Optional<ButtonType> r = confirm.showAndWait();
            if (r.isPresent() && r.get() == btnInd) {
                exibirMsg("Sucesso", acao + " individual de " + sel.getAluno() + " realizada com sucesso!");
            } else if (r.isPresent() && r.get() == btnTur) {
                exibirMsg("Sucesso", acao + " da turma " + turma + " realizada com sucesso!");
            }
        } else {
            confirm.setHeaderText("Emitir boletins da turma " + turma + "?");
            confirm.setContentText("Total de alunos: " + tabelaBoletim.getItems().size());
            Optional<ButtonType> r = confirm.showAndWait();
            if (r.isPresent() && r.get() == ButtonType.OK) {
                exibirMsg("Sucesso", acao + " de todos os boletins realizada!");
            }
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

    private void exibirMsg(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}