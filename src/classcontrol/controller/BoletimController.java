/**
 * Controlador da tela de Boletim Escolar da Turma.
 * Consolida notas e frequências diretamente do MySQL via DAOs com isolamento por escola/professor.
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
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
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
        List<Turma> turmas = turmaDAO.listarTodas();

        if (isProfessor()) {
            if (turmas.isEmpty()) {
                cbTurma.getItems().add("Nenhuma turma vinculada");
                cbTurma.setDisable(true);
            } else {
                if (turmas.size() > 1) {
                    cbTurma.getItems().add("Todas as Minhas Turmas");
                }
                for (Turma t : turmas) {
                    cbTurma.getItems().add(t.getNomeTurma());
                }
                cbTurma.setDisable(false);
            }
        } else {
            cbTurma.getItems().add("Todas as Turmas");
            for (Turma t : turmas) {
                cbTurma.getItems().add(t.getNomeTurma());
            }
        }
        cbTurma.getSelectionModel().selectFirst();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> carregarDadosBoletim());
        cbPeriodo.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> carregarDadosBoletim());

        carregarDadosBoletim();
    }

    private boolean isProfessor() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        return !SessaoUsuario.isSuperAdmin() && logado != null && logado.getTipoUsuario() != null
                && logado.getTipoUsuario().getDescricao().toLowerCase().contains("professor");
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        carregarDadosBoletim();
    }

    private void carregarDadosBoletim() {
        String turmaSel = cbTurma.getValue();
        if (turmaSel == null || turmaSel.equalsIgnoreCase("Nenhuma turma vinculada")) {
            tabelaBoletim.setItems(FXCollections.observableArrayList());
            return;
        }

        boolean todas = turmaSel.equalsIgnoreCase("Todas as Turmas")
                || turmaSel.equalsIgnoreCase("Todas as Minhas Turmas");

        // Mapeia as turmas permitidas e o ciclo (para aplicar 60% EI / 75% EF-EM)
        List<Turma> turmasPermitidas = turmaDAO.listarTodas();
        Set<String> nomesPermitidos = new HashSet<>();
        Map<String, String> cicloPorTurma = new HashMap<>();
        for (Turma t : turmasPermitidas) {
            nomesPermitidos.add(t.getNomeTurma().trim().toLowerCase());
            cicloPorTurma.put(t.getNomeTurma().trim().toLowerCase(), t.getSala() != null ? t.getSala().toLowerCase() : "");
        }

        Usuario logado = SessaoUsuario.getUsuarioLogado();
        List<Aluno> alunos;
        if (SessaoUsuario.isSuperAdmin()) {
            alunos = alunoDAO.listarTodos();
        } else if (isProfessor() && logado != null) {
            alunos = alunoDAO.listarPorProfessor(logado.getIdUsuario());
        } else {
            alunos = alunoDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada());
        }

        List<Nota> notasBanco = notaDAO.listarTodas();
        List<Frequencia> freqBanco = frequenciaDAO.listarTodas();
        List<ItemBoletim> itens = new ArrayList<>();

        for (Aluno a : alunos) {
            String turmaAluno = a.getTurma() != null ? a.getTurma().trim() : "";
            if (turmaAluno.isEmpty() || !nomesPermitidos.contains(turmaAluno.toLowerCase())) {
                continue;
            }
            if (!todas && !turmaAluno.equalsIgnoreCase(turmaSel.trim())) {
                continue;
            }

            String nome = a.getNome();
            List<Double> notasValidas = new ArrayList<>();
            for (Nota n : notasBanco) {
                if (n.getNomeAluno() != null && n.getNomeAluno().equalsIgnoreCase(nome)
                        && n.getTurma() != null && n.getTurma().trim().equalsIgnoreCase(turmaAluno)
                        && n.getNota() >= 0) {
                    notasValidas.add(n.getNota());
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
                if (f.getNomeAluno() != null && f.getNomeAluno().equalsIgnoreCase(nome)
                        && f.getTurma() != null && f.getTurma().trim().equalsIgnoreCase(turmaAluno)) {
                    totalAulas++;
                    if (f.isPresenca()) presencas++;
                }
            }

            double freqPerc = totalAulas > 0 ? Math.round(((double) presencas / totalAulas) * 100.0) : 100.0;
            String ciclo = cicloPorTurma.getOrDefault(turmaAluno.toLowerCase(), "");
            double pisoFrequencia = ciclo.contains("infantil") ? 60.0 : 75.0;

            String situacao;
            if (media >= 6.0 && freqPerc >= pisoFrequencia) {
                situacao = "Aprovado";
            } else if (media >= 4.0) {
                situacao = "Recuperação";
            } else {
                situacao = "Reprovado";
            }

            itens.add(new ItemBoletim(nome, n1, n2, n3, media, freqPerc, situacao));
        }

        tabelaBoletim.setItems(FXCollections.observableArrayList(itens));
    }

    @FXML
    private void handleBtnExportarPdf(ActionEvent event) {
        exibirMsg("Exportação em PDF", "Para salvar em PDF diretamente pelo Windows, utilize o botão 'Imprimir Boletins' e selecione 'Microsoft Print to PDF'.");
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(tabelaBoletim.getScene().getWindow())) {
            boolean ok = job.printPage(tabelaBoletim);
            if (ok) {
                job.endJob();
                exibirMsg("Impressão", "Boletim enviado com sucesso para a impressora selecionada.");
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