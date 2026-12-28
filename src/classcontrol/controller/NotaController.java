/**
 * Controlador da tela de Lançamento de Avaliações e Notas.
 */
package classcontrol.controller;

import classcontrol.dao.AlunoDAO;
import classcontrol.dao.NotaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Aluno;
import classcontrol.model.Nota;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

public class NotaController implements Initializable {

    private boolean revertendoSelecaoTurma = false;
    private boolean podeEditarTurmaAtual = true;

    @FXML private TextField txtAnoLetivo;
    @FXML private ComboBox<String> cbTurma;
    @FXML private TextField txtCiclo;
    @FXML private DatePicker dpDataAvaliacao;
    @FXML private ComboBox<String> cbTipoAvaliacao;
    @FXML private TextField txtDescricao;

    @FXML private TableView<Nota> tabelaNotas;
    @FXML private TableColumn<Nota, String> colOrdem;
    @FXML private TableColumn<Nota, String> colMatricula;
    @FXML private TableColumn<Nota, String> colNomeAluno;
    @FXML private TableColumn<Nota, String> colNota;
    @FXML private TableColumn<Nota, String> colObservacoes;

    @FXML private Label lblMediaTurma;
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    private final ObservableList<Nota> listaNotas = FXCollections.observableArrayList();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private boolean dadosSalvos = true;
    private int proximoId = 1;

    private final NotaDAO notaDAO = new NotaDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final TurmaDAO turmaDAO = new TurmaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dpDataAvaliacao.setConverter(new StringConverter<LocalDate>() {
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
        dpDataAvaliacao.setValue(LocalDate.now());

        cbTipoAvaliacao.setEditable(true);
        cbTipoAvaliacao.getItems().addAll("Prova", "Trabalho", "Seminário", "Atividade Prática", "Participação", "Recuperação");
        cbTipoAvaliacao.getSelectionModel().selectFirst();
        txtDescricao.clear();

        recarregarComboTurmas();

        colOrdem.setCellValueFactory(new PropertyValueFactory<>("ordem"));
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNomeAluno.setCellValueFactory(new PropertyValueFactory<>("nomeAluno"));

        tabelaNotas.setEditable(true);
        configurarColunaNota();

        colObservacoes.setCellValueFactory(new PropertyValueFactory<>("observacoes"));
        colObservacoes.setCellFactory(TextFieldTableCell.forTableColumn());
        colObservacoes.setOnEditCommit(event -> {
            if (!podeEditarTurmaAtual) {
                tabelaNotas.refresh();
                return;
            }
            Nota n = event.getRowValue();
            n.setObservacoes(event.getNewValue());
            dadosSalvos = false;
            esconderSucesso();
        });

        tabelaNotas.setItems(listaNotas);

        // Ao trocar a data ou o tipo de avaliação, recarrega apenas os lançamentos daquela combinação
        dpDataAvaliacao.valueProperty().addListener((obs, o, n) -> atualizarTurma(cbTurma.getValue()));
        cbTipoAvaliacao.valueProperty().addListener((obs, o, n) -> atualizarTurma(cbTurma.getValue()));

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (revertendoSelecaoTurma) {
                return;
            }
            if (antigo != null && novo != null && !antigo.equals(novo)) {
                if (podeEditarTurmaAtual && temNotasDigitadas() && !dadosSalvos) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Atenção: Dados Não Salvos");
                    confirm.setHeaderText("Existem notas digitadas para a turma " + antigo + " que ainda não foram salvas.");
                    confirm.setContentText("Deseja descartar as alterações e mudar para a turma " + novo + "?");
                    Optional<ButtonType> resp = confirm.showAndWait();
                    if (!resp.isPresent() || resp.get() != ButtonType.OK) {
                        revertendoSelecaoTurma = true;
                        javafx.application.Platform.runLater(() -> {
                            cbTurma.setValue(antigo);
                            revertendoSelecaoTurma = false;
                        });
                        return;
                    }
                }
            }
            atualizarTurma(novo);
        });

        if (cbTurma.getValue() != null) {
            atualizarTurma(cbTurma.getValue());
        } else {
            avaliarPermissaoEdicao(null);
        }
    }

    private void avaliarPermissaoEdicao(String nomeTurma) {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        String cargo = (logado != null && logado.getTipoUsuario() != null)
                ? logado.getTipoUsuario().getDescricao().toLowerCase()
                : "";

        if (SessaoUsuario.isSuperAdmin() || cargo.contains("professor")) {
            podeEditarTurmaAtual = true;
        } else if (logado != null && nomeTurma != null) {
            podeEditarTurmaAtual = turmaDAO.usuarioEstaVinculadoATurma(logado.getIdUsuario(), nomeTurma);
        } else {
            podeEditarTurmaAtual = false;
        }

        tabelaNotas.setEditable(podeEditarTurmaAtual);
        txtDescricao.setEditable(podeEditarTurmaAtual);
    }

    private void configurarColunaNota() {
        colNota.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNotaFormatada()));
        colNota.setCellFactory(col -> new TableCell<Nota, String>() {
            private final TextField textField = new TextField();
            {
                textField.setOnAction(e -> commitEdit(textField.getText()));
                textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (!isNowFocused) {
                        commitEdit(textField.getText());
                    }
                });
            }

            @Override
            public void startEdit() {
                if (isEmpty()) return;
                if (!podeEditarTurmaAtual) {
                    exibirAlerta(Alert.AlertType.INFORMATION, "Modo Acompanhamento",
                            "Seu perfil está em modo de acompanhamento nesta turma. O lançamento só é habilitado em caso de substituição docente.");
                    return;
                }
                Nota n = getTableView().getItems().get(getIndex());
                if (n.isBloqueado()) {
                    exibirAlerta(Alert.AlertType.WARNING, "Aluno Bloqueado", "Este aluno possui matrícula bloqueada para lançamento.");
                    return;
                }
                super.startEdit();
                textField.setText(n.getNota() >= 0.0 ? String.format("%.1f", n.getNota()).replace('.', ',') : "");
                setText(null);
                setGraphic(textField);
                textField.selectAll();
                textField.requestFocus();
            }

            @Override
            public void cancelEdit() {
                super.cancelEdit();
                Nota n = getTableView().getItems().get(getIndex());
                setText(n.getNotaFormatada());
                setGraphic(null);
            }

            @Override
            public void commitEdit(String novoValor) {
                if (!isEditing()) return;
                Nota n = getTableView().getItems().get(getIndex());
                if (novoValor != null) {
                    String limpo = novoValor.replace(',', '.').trim();
                    if (limpo.isEmpty()) {
                        n.setNota(-1.0);
                        dadosSalvos = false;
                    } else {
                        try {
                            double valor = Double.parseDouble(limpo);
                            if (valor < 0.0 || valor > 10.0) {
                                exibirAlerta(Alert.AlertType.WARNING, "Nota Inválida", "A nota deve estar entre 0,0 e 10,0.");
                            } else {
                                n.setNota(valor);
                                dadosSalvos = false;
                            }
                        } catch (NumberFormatException e) {
                            exibirAlerta(Alert.AlertType.WARNING, "Formato Inválido", "Digite um número válido (ex: 8,5).");
                        }
                    }
                }
                super.commitEdit(n.getNotaFormatada());
                setText(n.getNotaFormatada());
                setGraphic(null);
                calcularMediaTurma();
                esconderSucesso();
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Nota n = getTableView().getItems().get(getIndex());
                    setText(n.getNotaFormatada());
                    setGraphic(null);
                }
            }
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

    private void atualizarTurma(String nomeTurma) {
        avaliarPermissaoEdicao(nomeTurma);

        if (nomeTurma == null || nomeTurma.trim().isEmpty()) {
            txtCiclo.clear();
            listaNotas.clear();
            calcularMediaTurma();
            return;
        }

        List<Turma> turmas = turmaDAO.listarTodas();
        for (Turma t : turmas) {
            if (t.getNomeTurma().equalsIgnoreCase(nomeTurma)) {
                txtCiclo.setText(t.getSala());
                break;
            }
        }

        listaNotas.clear();
        LocalDate data = dpDataAvaliacao.getValue();
        String tipo = cbTipoAvaliacao.getValue();
        String desc = txtDescricao.getText();

        List<Nota> notasBanco = notaDAO.listarTodas();
        List<Aluno> alunosBanco = SessaoUsuario.isSuperAdmin()
                ? alunoDAO.listarTodos()
                : alunoDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada());
        int ordem = 1;

        for (Aluno a : alunosBanco) {
            if (a.getTurma() != null && a.getTurma().equalsIgnoreCase(nomeTurma.trim())) {
                String ordemFormatada = String.format("%02d", ordem++);
                double notaSalva = -1.0;

                for (Nota nb : notasBanco) {
                    boolean mesmaTurma = nb.getTurma() != null && nb.getTurma().equalsIgnoreCase(nomeTurma.trim());
                    boolean mesmoAluno = nb.getNomeAluno() != null && nb.getNomeAluno().equalsIgnoreCase(a.getNome());
                    boolean mesmaData = data != null && nb.getDataAvaliacao() != null && nb.getDataAvaliacao().equals(data);
                    boolean mesmoTipo = tipo == null || nb.getTipoAvaliacao() == null || nb.getTipoAvaliacao().equalsIgnoreCase(tipo.trim());

                    if (mesmaTurma && mesmoAluno && mesmaData && mesmoTipo) {
                        notaSalva = nb.getNota();
                        break;
                    }
                }

                listaNotas.add(new Nota(proximoId++, ordemFormatada, a.getRmRa(), a.getNome(), nomeTurma, data, tipo, desc, notaSalva, "", false));
            }
        }

        dadosSalvos = true;
        calcularMediaTurma();
    }

    private void calcularMediaTurma() {
        double soma = 0;
        int count = 0;
        for (Nota n : listaNotas) {
            if (!n.isBloqueado() && n.getNota() >= 0.0) {
                soma += n.getNota();
                count++;
            }
        }
        String sufixo = podeEditarTurmaAtual ? "" : "  [Modo Acompanhamento]";
        if (count > 0) {
            lblMediaTurma.setText(String.format("Média da Avaliação: %.2f%s", (soma / count), sufixo).replace('.', ','));
        } else {
            lblMediaTurma.setText("Média da Avaliação: --" + sufixo);
        }
    }

    private boolean temNotasDigitadas() {
        for (Nota n : listaNotas) {
            if (!n.isBloqueado() && n.getNota() >= 0.0) {
                return true;
            }
            if (!n.getObservacoes().trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        if (!podeEditarTurmaAtual) {
            exibirAlerta(Alert.AlertType.WARNING, "Modo Acompanhamento",
                    "Seu perfil está em modo de acompanhamento nesta turma. O lançamento só é habilitado em caso de substituição docente.");
            return;
        }

        String turma = cbTurma.getValue();
        LocalDate data = dpDataAvaliacao.getValue();
        String tipo = cbTipoAvaliacao.getValue();

        if (turma == null || turma.trim().isEmpty() || data == null || tipo == null || tipo.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Informe Turma, Data da Avaliação e Tipo da Avaliação.");
            return;
        }

        if (listaNotas.isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Sem Alunos", "Não há alunos na lista desta turma para lançar notas.");
            return;
        }

        String desc = txtDescricao.getText();
        for (Nota n : listaNotas) {
            n.setDataAvaliacao(data);
            n.setTipoAvaliacao(tipo);
            n.setDescricaoAvaliacao(desc);
            n.setTurma(turma);
        }

        boolean ok = notaDAO.salvarNotas(listaNotas);
        if (ok) {
            dadosSalvos = true;
            mostrarSucesso("Notas gravadas com sucesso no banco de dados!");
        } else {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar notas no MySQL.");
        }
    }

    @FXML
    private void handleBtnNovo(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        limparCamposNotas();
        esconderSucesso();
        dadosSalvos = false;
    }

    private void limparCamposNotas() {
        txtDescricao.clear();
        for (Nota n : listaNotas) {
            if (!n.isBloqueado()) {
                n.setNota(-1.0);
                n.setObservacoes("");
            }
        }
        tabelaNotas.refresh();
        calcularMediaTurma();
    }

    @FXML
    private void handleBtnCancelar(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        atualizarTurma(cbTurma.getValue());
        esconderSucesso();
        dadosSalvos = true;
    }

    @FXML
    private void handleBtnPesquisar(ActionEvent event) {
        atualizarTurma(cbTurma.getValue());
        esconderSucesso();
    }

    public boolean podeSair() {
        if (podeEditarTurmaAtual && temNotasDigitadas() && !dadosSalvos) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Atenção: Dados Não Salvos");
            confirm.setHeaderText("Existem notas digitadas que ainda não foram salvas.");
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