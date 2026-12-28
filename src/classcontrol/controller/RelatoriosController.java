/**
 * Controlador do painel geral de Relatórios e Indicadores.
 * Aplica filtros por perfil (Professor, Coordenador, Diretor, Oficial Administrativo e Mantenedor).
 */
package classcontrol.controller;

import classcontrol.dao.FrequenciaDAO;
import classcontrol.dao.NotaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.dao.UsuarioDAO;
import classcontrol.model.Frequencia;
import classcontrol.model.Nota;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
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
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbAnoLetivo.getItems().setAll("2026", "2025");
        cbAnoLetivo.getSelectionModel().selectFirst();

        cbPeriodo.getItems().setAll("1º Bimestre", "2º Bimestre", "3º Bimestre", "4º Bimestre", "Anual");
        cbPeriodo.getSelectionModel().selectFirst();

        configurarPermissoesRelatorio();
        recarregarComboTurmas();
        recarregarComboProfessores();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> {
            recarregarComboProfessores();
            calcularIndicadores();
            atualizarGrafico();
        });

        cbProfessor.getSelectionModel().selectedItemProperty().addListener((obs, vAnt, vNov) -> {
            calcularIndicadores();
            atualizarGrafico();
        });

        calcularIndicadores();
        atualizarGrafico();
    }

    private String getCargoLower() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        return (logado != null && logado.getTipoUsuario() != null)
                ? logado.getTipoUsuario().getDescricao().toLowerCase()
                : "";
    }

    private boolean isProfessor() {
        return !SessaoUsuario.isSuperAdmin() && getCargoLower().contains("professor");
    }

    private boolean isCoordenador() {
        return !SessaoUsuario.isSuperAdmin() && getCargoLower().contains("coordenador");
    }

    private boolean isOficialAdmin() {
        String c = getCargoLower();
        return !SessaoUsuario.isSuperAdmin() && !c.contains("diretor")
                && (c.contains("oficial") || c.contains("secretar") || c.contains("admin"));
    }

    private void configurarPermissoesRelatorio() {
        if (isCoordenador()) {
            ocultarBotao(btnAbaBoletim);
        }

        if (isOficialAdmin()) {
            ocultarBotao(btnAbaResultados);
            ocultarBotao(btnAbaDiario);
            if (btnAbaBoletim != null) {
                btnAbaBoletim.setText("Boletim / Histórico / Declarações");
            }
            if (containerGrafico != null) {
                containerGrafico.setVisible(false);
                containerGrafico.setManaged(false);
            }
        }
    }

    private void ocultarBotao(Button btn) {
        if (btn != null) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }

    private void recarregarComboTurmas() {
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
    }

    private void recarregarComboProfessores() {
        String selecionadoAntes = cbProfessor.getValue();
        cbProfessor.getItems().clear();
        Usuario logado = SessaoUsuario.getUsuarioLogado();

        if (isProfessor() && logado != null) {
            cbProfessor.getItems().add(logado.getNome());
            cbProfessor.getSelectionModel().selectFirst();
            cbProfessor.setDisable(true);
            return;
        }

        cbProfessor.getItems().add("Todos");
        String turmaSel = cbTurma.getValue();
        boolean todas = turmaSel == null
                || turmaSel.equalsIgnoreCase("Todas as Turmas")
                || turmaSel.equalsIgnoreCase("Todas as Minhas Turmas")
                || turmaSel.equalsIgnoreCase("Nenhuma turma vinculada");

        if (todas) {
            for (Usuario prof : usuarioDAO.listarProfessoresAtivos()) {
                cbProfessor.getItems().add(prof.getNome());
            }
        } else {
            Set<String> docentesDaTurma = new HashSet<>();
            for (Turma t : turmaDAO.listarTodas()) {
                if (t.getNomeTurma().equalsIgnoreCase(turmaSel.trim())
                        && t.getProfessoresVinculados() != null && !t.getProfessoresVinculados().trim().isEmpty()) {
                    for (String p : t.getProfessoresVinculados().split("; ")) {
                        docentesDaTurma.add(p.split("\\(")[0].trim());
                    }
                }
            }
            cbProfessor.getItems().addAll(docentesDaTurma);
        }

        if (selecionadoAntes != null && cbProfessor.getItems().contains(selecionadoAntes)) {
            cbProfessor.setValue(selecionadoAntes);
        } else {
            cbProfessor.getSelectionModel().selectFirst();
        }
        cbProfessor.setDisable(false);
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        calcularIndicadores();
        atualizarGrafico();

        if (!isProfessor() && !isOficialAdmin()) {
            exibirPainelAcompanhamentoRisco();
        }
    }

    private Set<String> obterTurmasPermitidasFiltro() {
        List<Turma> turmas = turmaDAO.listarTodas();
        String turmaSel = cbTurma.getValue();
        String profSel = cbProfessor.getValue();

        Set<String> permitidas = new HashSet<>();
        if (turmaSel == null || turmaSel.equalsIgnoreCase("Nenhuma turma vinculada")) {
            return permitidas;
        }

        boolean todas = turmaSel.equalsIgnoreCase("Todas as Turmas")
                || turmaSel.equalsIgnoreCase("Todas as Minhas Turmas");
        boolean filtrarProf = profSel != null && !profSel.equalsIgnoreCase("Todos");

        for (Turma t : turmas) {
            boolean bateTurma = todas || t.getNomeTurma().equalsIgnoreCase(turmaSel.trim());
            boolean bateProf = !filtrarProf || (t.getProfessoresVinculados() != null
                    && t.getProfessoresVinculados().toLowerCase().contains(profSel.toLowerCase().trim()));
            if (bateTurma && bateProf) {
                permitidas.add(t.getNomeTurma().toLowerCase());
            }
        }
        return permitidas;
    }

    private void calcularIndicadores() {
        if (isOficialAdmin()) {
            lblTotalProfessores.setText("--");
            lblAlunosAvaliados.setText("--");
            lblMediaGeral.setText("--");
            lblFrequenciaGeral.setText("--");
            return;
        }

        Set<String> turmasAlvo = obterTurmasPermitidasFiltro();
        if (turmasAlvo.isEmpty()) {
            lblTotalProfessores.setText("00");
            lblAlunosAvaliados.setText("00");
            lblMediaGeral.setText("0,0");
            lblFrequenciaGeral.setText("--");
            return;
        }

        List<Nota> notas = notaDAO.listarTodas();
        Set<String> alunosComNota = new HashSet<>();
        double somaNotas = 0;
        int totalNotas = 0;

        for (Nota n : notas) {
            if (n.getTurma() != null && turmasAlvo.contains(n.getTurma().toLowerCase())) {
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
            if (f.getTurma() != null && turmasAlvo.contains(f.getTurma().toLowerCase())) {
                totalRegistrosFreq++;
                if (f.isPresenca()) totalPresencas++;
            }
        }

        if (totalRegistrosFreq > 0) {
            double perc = ((double) totalPresencas / totalRegistrosFreq) * 100.0;
            lblFrequenciaGeral.setText(String.format("%.0f%%", perc));
        } else {
            lblFrequenciaGeral.setText("--");
        }

        if (isProfessor()) {
            lblTotalProfessores.setText("01");
        } else {
            Set<String> docentes = new HashSet<>();
            for (Turma t : turmaDAO.listarTodas()) {
                if (turmasAlvo.contains(t.getNomeTurma().toLowerCase())
                        && t.getProfessoresVinculados() != null && !t.getProfessoresVinculados().isEmpty()) {
                    for (String p : t.getProfessoresVinculados().split("; ")) {
                        docentes.add(p.split("\\(")[0].trim());
                    }
                }
            }
            lblTotalProfessores.setText(String.format("%02d", docentes.size()));
        }
    }

    private void atualizarGrafico() {
        if (isOficialAdmin()) return;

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

        Set<String> turmasAlvo = obterTurmasPermitidasFiltro();
        if (turmasAlvo.isEmpty()) {
            return;
        }

        double[] somaBim = new double[4];
        int[] qtdBim = new int[4];

        for (Nota n : notaDAO.listarTodas()) {
            if (n.getTurma() != null && turmasAlvo.contains(n.getTurma().toLowerCase()) && n.getNota() >= 0) {
                LocalDate d = n.getDataAvaliacao();
                int idx = 0;
                if (d != null) {
                    int mes = d.getMonthValue();
                    if (mes <= 4) idx = 0;
                    else if (mes <= 7) idx = 1;
                    else if (mes <= 10) idx = 2;
                    else idx = 3;
                }
                somaBim[idx] += n.getNota();
                qtdBim[idx]++;
            }
        }

        boolean temAlgumaNota = false;
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Média Geral");
        String[] rotulos = {"1º Bim.", "2º Bim.", "3º Bim.", "4º Bim."};

        for (int i = 0; i < 4; i++) {
            if (qtdBim[i] > 0) {
                temAlgumaNota = true;
                serie.getData().add(new XYChart.Data<>(rotulos[i], somaBim[i] / qtdBim[i]));
            }
        }

        if (temAlgumaNota) {
            graficoEvolucao.getData().add(serie);
        }
    }

    private void exibirPainelAcompanhamentoRisco() {
        Set<String> turmasAlvo = obterTurmasPermitidasFiltro();
        Map<String, String> cicloPorTurma = new HashMap<>();
        for (Turma t : turmaDAO.listarTodas()) {
            cicloPorTurma.put(t.getNomeTurma().toLowerCase(), t.getSala() != null ? t.getSala() : "");
        }

        StringBuilder sbNotas = new StringBuilder();
        for (Nota n : notaDAO.listarTodas()) {
            if (n.getTurma() != null && turmasAlvo.contains(n.getTurma().toLowerCase())
                    && n.getNota() >= 0 && n.getNota() < 6.0) {
                sbNotas.append(String.format("• %s (%s) — Nota: %.1f\n", n.getNomeAluno(), n.getTurma(), n.getNota()));
            }
        }

        StringBuilder sbFaltas = new StringBuilder();
        if (!isCoordenador()) {
            Map<String, int[]> contagem = new HashMap<>();
            Map<String, String> turmaDoAluno = new HashMap<>();
            for (Frequencia f : frequenciaDAO.listarTodas()) {
                if (f.getTurma() != null && turmasAlvo.contains(f.getTurma().toLowerCase())) {
                    String chave = f.getNomeAluno() + " (" + f.getTurma() + ")";
                    turmaDoAluno.put(chave, f.getTurma());
                    int[] c = contagem.computeIfAbsent(chave, k -> new int[2]);
                    c[0]++;
                    if (f.isPresenca()) c[1]++;
                }
            }
            for (Map.Entry<String, int[]> e : contagem.entrySet()) {
                int total = e.getValue()[0];
                int pres = e.getValue()[1];
                if (total == 0) continue;
                double perc = ((double) pres / total) * 100.0;
                String ciclo = cicloPorTurma.getOrDefault(turmaDoAluno.get(e.getKey()).toLowerCase(), "").toLowerCase();
                double piso = ciclo.contains("infantil") ? 60.0 : 75.0;
                if (perc < piso) {
                    sbFaltas.append(String.format("• %s — Presença: %.1f%% (Mínimo: %.0f%%)\n", e.getKey(), perc, piso));
                }
            }
        }

        StringBuilder msg = new StringBuilder();
        msg.append("ALUNOS COM NOTA ABAIXO DA MÉDIA (< 6,0):\n");
        msg.append(sbNotas.length() > 0 ? sbNotas.toString() : "Nenhum registro abaixo da média.\n");

        if (!isCoordenador()) {
            msg.append("\nALUNOS COM EXCESSO DE FALTAS (BUSCA ATIVA):\n");
            msg.append(sbFaltas.length() > 0 ? sbFaltas.toString() : "Nenhum estudante abaixo do piso legal de presença.\n");
        }

        exibirMensagem("Acompanhamento Pedagógico e Administrativo", msg.toString());
    }

    @FXML
    private void handleAbaBoletim(ActionEvent event) {
        if (isCoordenador()) {
            exibirMensagem("Acesso Restrito", "A emissão de Boletim e Histórico Escolar é exclusiva da Direção e Secretaria.");
            return;
        }
        carregarCentro(event, "/classcontrol/view/BoletimView.fxml");
    }

    @FXML
    private void handleAbaDiario(ActionEvent event) {
        if (isOficialAdmin()) {
            exibirMensagem("Acesso Restrito", "O Oficial Administrativo não possui acesso ao Diário de Classe.");
            return;
        }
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
        handleBtnImprimir(event);
    }

    @FXML
    private void handleBtnImprimir(ActionEvent event) {
        Node alvo = (containerGrafico != null && containerGrafico.isVisible()) ? containerGrafico : cbTurma.getScene().getRoot();
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(cbTurma.getScene().getWindow())) {
            boolean ok = job.printPage(alvo);
            if (ok) {
                job.endJob();
                exibirMensagem("Impressão / PDF", "Relatório enviado com sucesso para a impressora / PDF selecionado.");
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