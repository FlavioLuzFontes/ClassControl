/**
 * Controlador da tela de Frequência Escolar (Chamada e Busca Ativa).
 */
package classcontrol.controller;

import classcontrol.dao.AlunoDAO;
import classcontrol.dao.FrequenciaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Aluno;
import classcontrol.model.Frequencia;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

public class FrequenciaController implements Initializable {

    @FXML private TextField txtAnoLetivo;
    @FXML private ComboBox<String> cbTurma;
    @FXML private TextField txtCiclo;
    @FXML private DatePicker dpDataAula;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private TextField txtProfessor;
    @FXML private ToggleButton btnAula1;
    @FXML private ToggleButton btnAula2;
    @FXML private ToggleButton btnAula3;
    @FXML private ToggleButton btnAula4;
    @FXML private ToggleButton btnAula5;

    @FXML private TableView<Frequencia> tabelaChamada;
    @FXML private TableColumn<Frequencia, String> colOrdem;
    @FXML private TableColumn<Frequencia, String> colNomeAluno;
    @FXML private TableColumn<Frequencia, Void> colFrequencia;
    @FXML private TableColumn<Frequencia, String> colJustificativa;

    @FXML private Label lblResumoPresenca;
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    private final ObservableList<Frequencia> listaChamada = FXCollections.observableArrayList();
    private final FrequenciaDAO frequenciaDAO = new FrequenciaDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final TurmaDAO turmaDAO = new TurmaDAO();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private boolean dadosSalvos = true;
    private boolean chamadaJaRegistradaNoBanco = false;
    private boolean revertendoSelecaoTurma = false;
    private boolean revertendoData = false;
    private boolean podeEditarTurmaAtual = true;
    private int proximoId = 1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dpDataAula.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? formatter.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string != null && !string.trim().isEmpty()) {
                    try {
                        return LocalDate.parse(string.trim(), formatter);
                    } catch (Exception e) {
                        return null;
                    }
                }
                return null;
            }
        });
        dpDataAula.setValue(LocalDate.now());

        dpDataAula.valueProperty().addListener((obs, antigaData, novaData) -> {
            if (revertendoData) return;
            if (antigaData != null && novaData != null && !antigaData.equals(novaData)) {
                if (!dadosSalvos && podeEditarTurmaAtual) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Atenção: Dados Não Salvos");
                    confirm.setHeaderText("Existem alterações na frequência que ainda não foram salvas.");
                    confirm.setContentText("Deseja descartar as alterações e mudar para a data " + formatter.format(novaData) + "?");
                    Optional<ButtonType> resp = confirm.showAndWait();
                    if (!resp.isPresent() || resp.get() != ButtonType.OK) {
                        revertendoData = true;
                        Platform.runLater(() -> {
                            dpDataAula.setValue(antigaData);
                            revertendoData = false;
                        });
                        return;
                    }
                }
            }
            if (cbTurma.getValue() != null) {
                atualizarTurmaSelecionada(cbTurma.getValue());
            }
        });

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (revertendoSelecaoTurma) return;
            if (antigo != null && novo != null && !antigo.equals(novo)) {
                if (!dadosSalvos && podeEditarTurmaAtual) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Atenção: Dados Não Salvos");
                    confirm.setHeaderText("Existem alterações na chamada da turma " + antigo + " que ainda não foram salvas.");
                    confirm.setContentText("Deseja descartar as alterações e mudar para a turma " + novo + "?");
                    Optional<ButtonType> resp = confirm.showAndWait();
                    if (!resp.isPresent() || resp.get() != ButtonType.OK) {
                        revertendoSelecaoTurma = true;
                        Platform.runLater(() -> {
                            cbTurma.setValue(antigo);
                            revertendoSelecaoTurma = false;
                        });
                        return;
                    }
                }
            }
            atualizarTurmaSelecionada(novo);
        });

        recarregarComboTurmas();

        colOrdem.setCellValueFactory(new PropertyValueFactory<>("ordem"));
        colNomeAluno.setCellValueFactory(new PropertyValueFactory<>("nomeAluno"));
        configurarColunaFrequencia();

        tabelaChamada.setEditable(true);
        colJustificativa.setCellValueFactory(new PropertyValueFactory<>("observacoes"));
        colJustificativa.setCellFactory(TextFieldTableCell.forTableColumn());
        colJustificativa.setOnEditCommit(event -> {
            if (!podeEditarTurmaAtual) {
                tabelaChamada.refresh();
                return;
            }
            Frequencia f = event.getRowValue();
            f.setObservacoes(event.getNewValue());
            dadosSalvos = false;
        });

        tabelaChamada.setItems(listaChamada);

        if (cbTurma.getValue() != null) {
            atualizarTurmaSelecionada(cbTurma.getValue());
        } else {
            Usuario logado = SessaoUsuario.getUsuarioLogado();
            if (logado != null) {
                txtProfessor.setText(logado.getNome());
            }
            avaliarPermissaoEdicao(null);
        }

        configurarBotoesAula(btnAula1, "1ª");
        configurarBotoesAula(btnAula2, "2ª");
        configurarBotoesAula(btnAula3, "3ª");
        configurarBotoesAula(btnAula4, "4ª");
        configurarBotoesAula(btnAula5, "5ª");

        if (isPerfilOficialAdmin()) {
            Platform.runLater(this::exibirRelatorioBuscaAtiva);
        }
    }

    private String getCargoLower() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        return (logado != null && logado.getTipoUsuario() != null)
                ? logado.getTipoUsuario().getDescricao().toLowerCase()
                : "";
    }

    private boolean isPerfilProfessor() {
        return getCargoLower().contains("professor");
    }

    private boolean isPerfilOficialAdmin() {
        String c = getCargoLower();
        return !SessaoUsuario.isSuperAdmin() && !c.contains("diretor")
                && (c.contains("oficial") || c.contains("secretar") || c.contains("admin"));
    }

    private boolean isPerfilCoordenador() {
        return getCargoLower().contains("coordenador");
    }

    private void avaliarPermissaoEdicao(String nomeTurma) {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (SessaoUsuario.isSuperAdmin()) {
            podeEditarTurmaAtual = true;
        } else if (isPerfilOficialAdmin()) {
            podeEditarTurmaAtual = false;
        } else if (isPerfilProfessor()) {
            podeEditarTurmaAtual = true;
        } else if (logado != null && nomeTurma != null) {
            podeEditarTurmaAtual = turmaDAO.usuarioEstaVinculadoATurma(logado.getIdUsuario(), nomeTurma);
        } else {
            podeEditarTurmaAtual = false;
        }

        tabelaChamada.setEditable(podeEditarTurmaAtual);
        btnAula1.setDisable(!podeEditarTurmaAtual);
        btnAula2.setDisable(!podeEditarTurmaAtual);
        btnAula3.setDisable(!podeEditarTurmaAtual);
        btnAula4.setDisable(!podeEditarTurmaAtual);
        btnAula5.setDisable(!podeEditarTurmaAtual);
    }

    private void configurarColunaFrequencia() {
        colFrequencia.setCellFactory(col -> new TableCell<Frequencia, Void>() {
            private final Button btnToggle = new Button();
            {
                btnToggle.setStyle("-fx-cursor: hand; -fx-font-size: 13; -fx-background-color: transparent;");
                btnToggle.setOnAction(e -> {
                    if (!podeEditarTurmaAtual) {
                        exibirAlerta(Alert.AlertType.INFORMATION, "Modo Acompanhamento",
                                "Seu perfil está em modo de acompanhamento nesta turma. O lançamento só é habilitado quando você estiver vinculado como docente substituto.");
                        return;
                    }
                    Frequencia item = getTableView().getItems().get(getIndex());
                    item.setPresenca(!item.isPresenca());
                    atualizarBotao(item.isPresenca());
                    atualizarContador();
                    dadosSalvos = false;
                });
            }

            private void atualizarBotao(boolean presente) {
                if (!chamadaJaRegistradaNoBanco && !podeEditarTurmaAtual) {
                    btnToggle.setText("--");
                    btnToggle.setStyle("-fx-font-size: 13; -fx-text-fill: #6B7280; -fx-background-color: transparent; -fx-font-weight: bold;");
                } else if (presente) {
                    btnToggle.setText("✓");
                    btnToggle.setStyle("-fx-cursor: hand; -fx-font-size: 14; -fx-text-fill: #16A34A; -fx-background-color: transparent; -fx-font-weight: bold;");
                } else {
                    btnToggle.setText("✗");
                    btnToggle.setStyle("-fx-cursor: hand; -fx-font-size: 14; -fx-text-fill: #DC2626; -fx-background-color: transparent; -fx-font-weight: bold;");
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    Frequencia freq = getTableView().getItems().get(getIndex());
                    atualizarBotao(freq.isPresenca());
                    btnToggle.setDisable(!podeEditarTurmaAtual);
                    setGraphic(btnToggle);
                }
            }
        });
    }

    private void configurarBotoesAula(ToggleButton btn, String numero) {
        btn.selectedProperty().addListener((obs, antigo, selecionado) -> {
            btn.setText(selecionado ? "✓ " + numero : " " + numero);
        });
    }

    private void recarregarComboTurmas() {
        String selecionada = cbTurma.getValue();
        cbTurma.getItems().clear();

        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            cbTurma.getItems().add(t.getNomeTurma());
        }

        if (selecionada != null && cbTurma.getItems().contains(selecionada)) {
            cbTurma.setValue(selecionada);
        } else if (!cbTurma.getItems().isEmpty()) {
            cbTurma.getSelectionModel().selectFirst();
        }
    }

    private void atualizarTurmaSelecionada(String nomeTurma) {
        avaliarPermissaoEdicao(nomeTurma);
        Usuario logado = SessaoUsuario.getUsuarioLogado();

        if (nomeTurma == null || nomeTurma.trim().isEmpty()) {
            txtCiclo.clear();
            txtProfessor.setText(logado != null ? logado.getNome() : "");
            listaChamada.clear();
            chamadaJaRegistradaNoBanco = false;
            atualizarContador();
            return;
        }

        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            if (t.getNomeTurma().equalsIgnoreCase(nomeTurma.trim())) {
                txtCiclo.setText(t.getSala());

                if ((isPerfilProfessor() || podeEditarTurmaAtual) && logado != null && !SessaoUsuario.isSuperAdmin()) {
                    txtProfessor.setText(logado.getNome());
                } else {
                    String profs = t.getProfessoresVinculados();
                    if (profs != null && !profs.trim().isEmpty()) {
                        String nomeLimpo = profs.split("; ")[0].split("\\(")[0].trim();
                        txtProfessor.setText(nomeLimpo);
                    } else {
                        txtProfessor.setText("Sem docente vinculado");
                    }
                }
                break;
            }
        }

        if (cbDisciplina.getItems().isEmpty()) {
            cbDisciplina.getItems().addAll("Polivalente", "Língua Portuguesa", "Matemática", "Ciências", "História", "Geografia", "Arte", "Educação Física");
            cbDisciplina.getSelectionModel().selectFirst();
        }

        listaChamada.clear();
        LocalDate dataSel = dpDataAula.getValue();
        Date dataFiltro = (dataSel != null) ? Date.from(dataSel.atStartOfDay(ZoneId.systemDefault()).toInstant()) : new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dataStrFiltro = sdf.format(dataFiltro);

        List<Frequencia> todasFrequencias = frequenciaDAO.listarTodas();
        for (Frequencia f : todasFrequencias) {
            if (f.getTurma() != null && f.getTurma().equalsIgnoreCase(nomeTurma.trim())) {
                if (f.getDataAula() != null && sdf.format(f.getDataAula()).equals(dataStrFiltro)) {
                    listaChamada.add(new Frequencia(f.getIdFrequencia(), f.getOrdem(), f.getNomeAluno(), f.getTurma(), f.getDataAula(), f.isPresenca(), f.getObservacoes()));
                }
            }
        }

        chamadaJaRegistradaNoBanco = !listaChamada.isEmpty();

        if (!chamadaJaRegistradaNoBanco) {
            int ordem = 1;
            List<Aluno> alunos = SessaoUsuario.isSuperAdmin()
                    ? alunoDAO.listarTodos()
                    : alunoDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada());
            for (Aluno a : alunos) {
                if (a.getTurma() != null && a.getTurma().trim().equalsIgnoreCase(nomeTurma.trim())) {
                    String ordemFormatada = String.format("%02d", ordem++);
                    listaChamada.add(new Frequencia(proximoId++, ordemFormatada, a.getNome(), nomeTurma.trim(), dataFiltro, true, ""));
                }
            }
        }

        tabelaChamada.refresh();
        atualizarContador();
        dadosSalvos = true;
    }

    private void atualizarContador() {
        String sufixoModo = podeEditarTurmaAtual ? "" : "  [Modo Acompanhamento]";
        if (!chamadaJaRegistradaNoBanco && !podeEditarTurmaAtual) {
            lblResumoPresenca.setText("Status: [Pendente de Lançamento nesta data]" + sufixoModo);
            return;
        }
        long presentes = listaChamada.stream().filter(Frequencia::isPresenca).count();
        long ausentes = listaChamada.size() - presentes;
        lblResumoPresenca.setText("Presentes: " + presentes + " | Ausentes: " + ausentes + sufixoModo);
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        if (!podeEditarTurmaAtual) {
            exibirAlerta(Alert.AlertType.WARNING, "Acesso Restrito",
                    "Seu perfil não possui permissão de lançamento nesta turma.");
            return;
        }

        String turma = cbTurma.getValue();
        LocalDate localDate = dpDataAula.getValue();
        String disciplina = cbDisciplina.getValue();

        if (turma == null || turma.trim().isEmpty() || localDate == null || disciplina == null || disciplina.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Informe Turma, Data da Aula e Disciplina.");
            return;
        }

        if (listaChamada.isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Sem Alunos", "Não há alunos na lista desta turma para registrar frequência.");
            return;
        }

        Date dataAula = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        boolean ok = frequenciaDAO.salvarChamada(listaChamada, turma, dataAula);

        if (ok) {
            chamadaJaRegistradaNoBanco = true;
            dadosSalvos = true;
            tabelaChamada.refresh();
            atualizarContador();
            mostrarSucesso("Frequência de " + listaChamada.size() + " alunos gravada com sucesso no banco!");
        } else {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar chamada no banco de dados.");
        }
    }

    @FXML
    private void handleBtnNovo(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        reiniciarChamada();
        esconderSucesso();
        dadosSalvos = false;
    }

    @FXML
    private void handleMarcarTodosPresentes(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        for (Frequencia item : listaChamada) {
            item.setPresenca(true);
        }
        tabelaChamada.refresh();
        atualizarContador();
        dadosSalvos = false;
    }

    private void reiniciarChamada() {
        for (Frequencia item : listaChamada) {
            item.setPresenca(true);
            item.setObservacoes("");
        }
        tabelaChamada.refresh();
        atualizarContador();
    }

    @FXML
    private void handleBtnCancelar(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        reiniciarChamada();
        esconderSucesso();
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        if (!isPerfilProfessor() && !isPerfilCoordenador()) {
            exibirRelatorioBuscaAtiva();
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Pesquisar Aluno");
        dialog.setHeaderText("Localizar aluno na lista de chamada");
        dialog.setContentText("Nome do aluno:");
        dialog.showAndWait().ifPresent(termo -> {
            if (!termo.trim().isEmpty()) {
                for (Frequencia f : listaChamada) {
                    if (f.getNomeAluno() != null && f.getNomeAluno().toLowerCase().contains(termo.toLowerCase().trim())) {
                        tabelaChamada.getSelectionModel().select(f);
                        tabelaChamada.scrollTo(f);
                        return;
                    }
                }
                exibirAlerta(Alert.AlertType.INFORMATION, "Não Encontrado", "Nenhum aluno localizado com o termo: " + termo);
            }
        });
    }

    private void exibirRelatorioBuscaAtiva() {
        List<Turma> turmasEscola = turmaDAO.listarTodas();
        Map<String, String> cicloPorTurma = new HashMap<>();
        for (Turma t : turmasEscola) {
            cicloPorTurma.put(t.getNomeTurma().toLowerCase(), t.getSala() != null ? t.getSala() : "");
        }

        List<Frequencia> todas = frequenciaDAO.listarTodas();
        Map<String, int[]> contagem = new HashMap<>();
        Map<String, String> turmaDoAluno = new HashMap<>();

        for (Frequencia f : todas) {
            if (f.getTurma() == null || !cicloPorTurma.containsKey(f.getTurma().toLowerCase())) {
                continue;
            }
            String chave = f.getNomeAluno() + " (" + f.getTurma() + ")";
            turmaDoAluno.put(chave, f.getTurma());
            int[] c = contagem.computeIfAbsent(chave, k -> new int[2]);
            c[0]++;
            if (f.isPresenca()) c[1]++;
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, int[]> entry : contagem.entrySet()) {
            int total = entry.getValue()[0];
            int pres = entry.getValue()[1];
            if (total == 0) continue;

            double perc = ((double) pres / total) * 100.0;
            String turma = turmaDoAluno.get(entry.getKey());
            String ciclo = cicloPorTurma.getOrDefault(turma.toLowerCase(), "").toLowerCase();
            double pisoLegal = ciclo.contains("infantil") ? 60.0 : 75.0;

            if (perc < pisoLegal) {
                int faltas = total - pres;
                sb.append(String.format("• %s — Presença: %.1f%% (%d falta(s) em %d aula(s) | Mínimo legal: %.0f%%)\n",
                        entry.getKey(), perc, faltas, total, pisoLegal));
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Busca Ativa — Acompanhamento de Infrequência (LDB)");
        alert.setHeaderText("Estudantes abaixo do mínimo de frequência exigido (75% EF/EM | 60% EI):");
        alert.setContentText(sb.length() > 0
                ? sb.toString()
                : "Nenhum estudante da unidade encontra-se abaixo do limite mínimo de presença até o momento.");
        alert.showAndWait();
    }

    public boolean podeSair() {
        if (podeEditarTurmaAtual && !dadosSalvos) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Atenção: Dados Não Salvos");
            confirm.setHeaderText("Existem alterações na frequência que ainda não foram salvas.");
            confirm.setContentText("Deseja sair da tela e descartar as alterações?");
            Optional<ButtonType> resp = confirm.showAndWait();
            return resp.isPresent() && resp.get() == ButtonType.OK;
        }
        return true;
    }

    private void mostrarSucesso(String msg) {
        lblMensagemSucesso.setText(msg);
        boxMensagemSucesso.setVisible(true);
    }

    private void esconderSucesso() {
        boxMensagemSucesso.setVisible(false);
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}