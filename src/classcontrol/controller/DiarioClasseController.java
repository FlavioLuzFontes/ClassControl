/**
 * Controlador do Diário de Classe Digital.
 * Apresenta o histórico de chamadas, conteúdos aplicados e painel de Busca Ativa
 * com isolamento por escola e por professor vinculado.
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
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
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

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

        if (cbTurma.getItems().size() > 1) {
            cbTurma.getSelectionModel().select(1);
        } else {
            cbTurma.getSelectionModel().selectFirst();
        }

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> carregarTudo());
        cbPeriodo.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> carregarTudo());
        carregarTudo();
    }

    private boolean isProfessor() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        return !SessaoUsuario.isSuperAdmin() && logado != null && logado.getTipoUsuario() != null
                && logado.getTipoUsuario().getDescricao().toLowerCase().contains("professor");
    }

    private void configurarColunas() {
        // Frequencia.getDataAula() é java.util.Date -> usa SimpleDateFormat
        colFreqData.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDataAula() != null ? sdf.format(c.getValue().getDataAula()) : ""
        ));
        colFreqAluno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeAluno()));
        colFreqStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isPresenca() ? "Presente" : "Falta"));

        colBuscaAluno.setCellValueFactory(new PropertyValueFactory<>("aluno"));
        colBuscaFreq.setCellValueFactory(new PropertyValueFactory<>("frequencia"));
        colBuscaFaltas.setCellValueFactory(new PropertyValueFactory<>("faltas"));

        // RegistroAula.getDataAula() é java.time.LocalDate -> usa DateTimeFormatter (corrige o erro da linha 112)
        colContData.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDataAula() != null ? c.getValue().getDataAula().format(dtf) : ""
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
        if (turmaSel == null || turmaSel.equalsIgnoreCase("Nenhuma turma vinculada")) {
            tabelaConteudos.setItems(FXCollections.observableArrayList());
            tabelaFrequencia.setItems(FXCollections.observableArrayList());
            tabelaBuscaAtiva.setItems(FXCollections.observableArrayList());
            lblTotalAlunos.setText("0");
            lblTotalAulas.setText("0");
            lblAlertaBuscaAtiva.setText("0");
            lblFrequenciaMedia.setText("0%");
            return;
        }

        boolean todas = turmaSel.equalsIgnoreCase("Todas as Turmas")
                || turmaSel.equalsIgnoreCase("Todas as Minhas Turmas");

        // Mapeia as turmas permitidas e seus ciclos para aplicar o piso legal correto (LDB)
        List<Turma> turmasPermitidas = turmaDAO.listarTodas();
        Set<String> nomesPermitidos = new HashSet<>();
        Map<String, String> cicloPorTurma = new HashMap<>();
        for (Turma t : turmasPermitidas) {
            nomesPermitidos.add(t.getNomeTurma().trim().toLowerCase());
            cicloPorTurma.put(t.getNomeTurma().trim().toLowerCase(), t.getSala() != null ? t.getSala().toLowerCase() : "");
        }

        List<RegistroAula> registros = conteudoAulaDAO.listarTodos();
        List<RegistroAula> listaCont = new ArrayList<>();
        Set<String> datasAulas = new HashSet<>();

        for (RegistroAula r : registros) {
            String tNome = r.getTurma() != null ? r.getTurma().trim() : "";
            if (!nomesPermitidos.contains(tNome.toLowerCase())) continue;

            if (todas || tNome.equalsIgnoreCase(turmaSel.trim())) {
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
            String tNome = f.getTurma() != null ? f.getTurma().trim() : "";
            if (!nomesPermitidos.contains(tNome.toLowerCase())) continue;

            if (todas || tNome.equalsIgnoreCase(turmaSel.trim())) {
                listaFreq.add(f);
                totalRegistros++;
                if (f.isPresenca()) totalPresencas++;
            }
        }
        tabelaFrequencia.setItems(FXCollections.observableArrayList(listaFreq));

        Usuario logado = SessaoUsuario.getUsuarioLogado();
        List<Aluno> alunos;
        if (SessaoUsuario.isSuperAdmin()) {
            alunos = alunoDAO.listarTodos();
        } else if (isProfessor() && logado != null) {
            alunos = alunoDAO.listarPorProfessor(logado.getIdUsuario());
        } else {
            alunos = alunoDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada());
        }

        List<ItemBuscaAtiva> listaBuscaAtiva = new ArrayList<>();
        int contAlunosTurma = 0;

        for (Aluno a : alunos) {
            String tAluno = a.getTurma() != null ? a.getTurma().trim() : "";
            if (!nomesPermitidos.contains(tAluno.toLowerCase())) continue;

            if (todas || tAluno.equalsIgnoreCase(turmaSel.trim())) {
                contAlunosTurma++;
                String nome = a.getNome();
                int chamadas = 0;
                int pres = 0;
                int faltas = 0;

                for (Frequencia f : listaFreq) {
                    if (f.getNomeAluno() != null && f.getNomeAluno().equalsIgnoreCase(nome)
                            && f.getTurma() != null && f.getTurma().trim().equalsIgnoreCase(tAluno)) {
                        chamadas++;
                        if (f.isPresenca()) pres++;
                        else faltas++;
                    }
                }

                if (chamadas > 0) {
                    double perc = Math.round(((double) pres / chamadas) * 100.0);
                    String ciclo = cicloPorTurma.getOrDefault(tAluno.toLowerCase(), "");
                    double pisoLegal = ciclo.contains("infantil") ? 60.0 : 75.0;

                    if (perc < pisoLegal) {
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
        exibirMensagem("Exportação em PDF", "Para salvar em PDF pelo Windows, clique em 'Imprimir' e selecione 'Microsoft Print to PDF'.");
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(tabelaFrequencia.getScene().getWindow())) {
            boolean ok = job.printPage(tabelaFrequencia);
            if (ok) {
                job.endJob();
                exibirMensagem("Impressão", "Diário de Classe enviado com sucesso para a impressora selecionada.");
            }
        }
    }

    private void exibirMensagem(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}