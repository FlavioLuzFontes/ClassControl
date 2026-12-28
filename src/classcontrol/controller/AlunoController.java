/**
 * Controlador da tela de Cadastro e Vinculação de Alunos.
 * Gerencia o vínculo de estudantes às turmas (para Direção e Secretaria) e a consulta restrita (para Docentes e Coordenador).
 */
package classcontrol.controller;

import classcontrol.dao.AlunoDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.Aluno;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.io.File;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

public class AlunoController implements Initializable {

    @FXML private ComboBox<String> cbAnoLetivo;
    @FXML private ComboBox<String> cbTurma;
    @FXML private TextField txtCicloTurma;

    @FXML private TextField txtNomeAluno;
    @FXML private TextField txtRmRa;
    @FXML private DatePicker dpDataNascimento;
    @FXML private Button btnImportar;
    @FXML private Button btnSalvar;
    @FXML private Button btnLimpar;
    @FXML private Button btnExcluir;
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    @FXML private TextField txtPesquisa;
    @FXML private Label lblTotalAlunos;

    @FXML private TableView<Aluno> tabelaAlunos;
    @FXML private TableColumn<Aluno, Integer> colId;
    @FXML private TableColumn<Aluno, String> colNome;
    @FXML private TableColumn<Aluno, String> colRmRa;
    @FXML private TableColumn<Aluno, String> colDataNascimento;
    @FXML private TableColumn<Aluno, String> colTurma;

    private final ObservableList<Aluno> listaAlunosBase = FXCollections.observableArrayList();
    private FilteredList<Aluno> listaFiltrada;
    private Aluno alunoSelecionado;
    private boolean alteracoesPendentes = false;
    private boolean modoSomenteLeitura = false;
    private boolean isProfessorLogado = false;

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final TurmaDAO turmaDAO = new TurmaDAO();

    private final SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbAnoLetivo.getItems().addAll("2026", "2025", "2024");
        cbAnoLetivo.setValue("2026");

        dpDataNascimento.setConverter(new StringConverter<LocalDate>() {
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

        verificarPermissaoSomenteLeitura();
        recarregarComboTurmas();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                List<Turma> turmasBanco = turmaDAO.listarTodas();
                for (Turma t : turmasBanco) {
                    if (t.getNomeTurma().equalsIgnoreCase(novo)) {
                        txtCicloTurma.setText(t.getSala());
                        break;
                    }
                }
            } else {
                txtCicloTurma.clear();
            }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("idAluno"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colRmRa.setCellValueFactory(new PropertyValueFactory<>("rmRa"));
        colDataNascimento.setCellValueFactory(cellData -> {
            Date data = cellData.getValue().getDataNascimento();
            return new SimpleStringProperty(data != null ? formatoData.format(data) : "");
        });
        colTurma.setCellValueFactory(new PropertyValueFactory<>("turma"));

        recarregarAlunosBanco();
        configurarMonitoramentoAlteracoes();

        listaFiltrada = new FilteredList<>(listaAlunosBase, p -> true);
        txtPesquisa.textProperty().addListener((obs, oldValue, newValue) -> {
            listaFiltrada.setPredicate(aluno -> {
                if (newValue == null || newValue.trim().isEmpty()) {
                    return true;
                }
                String termo = newValue.toLowerCase().trim();
                boolean matchNome = aluno.getNome() != null && aluno.getNome().toLowerCase().contains(termo);
                boolean matchRm = aluno.getRmRa() != null && aluno.getRmRa().toLowerCase().contains(termo);
                return matchNome || matchRm;
            });
            atualizarContador();
        });

        tabelaAlunos.setItems(listaFiltrada);

        tabelaAlunos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            alunoSelecionado = novo;
            if (novo != null) {
                txtNomeAluno.setText(novo.getNome());
                txtRmRa.setText(novo.getRmRa());
                if (novo.getDataNascimento() != null) {
                    LocalDate ld = new java.sql.Date(novo.getDataNascimento().getTime()).toLocalDate();
                    dpDataNascimento.setValue(ld);
                } else {
                    dpDataNascimento.setValue(null);
                }
                if (novo.getTurma() != null && cbTurma.getItems().contains(novo.getTurma())) {
                    cbTurma.setValue(novo.getTurma());
                }
            } else {
                dpDataNascimento.setValue(null);
            }
            alteracoesPendentes = false;
            esconderSucesso();
            atualizarContador();
        });

        atualizarContador();
    }

    private void verificarPermissaoSomenteLeitura() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado != null && logado.getTipoUsuario() != null) {
            String cargo = logado.getTipoUsuario().getDescricao().toLowerCase();
            isProfessorLogado = cargo.contains("professor");
            // Professor e Coordenador Pedagógico visualizam em modo somente leitura
            modoSomenteLeitura = isProfessorLogado || cargo.contains("coordenador");
        }

        if (modoSomenteLeitura) {
            txtNomeAluno.setDisable(true);
            txtRmRa.setDisable(true);
            dpDataNascimento.setDisable(true);

            ocultarBotao(btnImportar);
            ocultarBotao(btnSalvar);
            ocultarBotao(btnLimpar);
            ocultarBotao(btnExcluir);
        }
    }

    private void ocultarBotao(Button btn) {
        if (btn != null) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }

    private void configurarMonitoramentoAlteracoes() {
        txtNomeAluno.textProperty().addListener((o, a, n) -> {
            if (!modoSomenteLeitura) alteracoesPendentes = true;
        });
        txtRmRa.textProperty().addListener((o, a, n) -> {
            if (!modoSomenteLeitura) alteracoesPendentes = true;
        });
        dpDataNascimento.valueProperty().addListener((o, a, n) -> {
            if (!modoSomenteLeitura) alteracoesPendentes = true;
        });
    }

    public boolean podeSair() {
        if (modoSomenteLeitura || !alteracoesPendentes) {
            return true;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Alterações não salvas");
        confirm.setHeaderText(null);
        confirm.setContentText("Existem dados do aluno preenchidos que ainda não foram salvos. Deseja sair mesmo assim?");
        Optional<ButtonType> resp = confirm.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }

    private void recarregarComboTurmas() {
        String selecionada = cbTurma.getValue();
        cbTurma.getItems().clear();

        List<Turma> turmasBanco = turmaDAO.listarTodas();
        for (Turma t : turmasBanco) {
            cbTurma.getItems().add(t.getNomeTurma());
        }

        if (selecionada != null && cbTurma.getItems().contains(selecionada)) {
            cbTurma.setValue(selecionada);
        } else if (!cbTurma.getItems().isEmpty()) {
            cbTurma.getSelectionModel().selectFirst();
        }
    }

    private void recarregarAlunosBanco() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (SessaoUsuario.isSuperAdmin()) {
            listaAlunosBase.setAll(alunoDAO.listarTodos());
        } else if (isProfessorLogado && logado != null) {
            listaAlunosBase.setAll(alunoDAO.listarPorProfessor(logado.getIdUsuario()));
        } else {
            listaAlunosBase.setAll(alunoDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada()));
        }
        atualizarContador();
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        if (modoSomenteLeitura) {
            return;
        }

        String turma = cbTurma.getValue();
        String nome = txtNomeAluno.getText();
        String rmRa = txtRmRa.getText();

        LocalDate localDate = dpDataNascimento.getValue();
        if (localDate == null && dpDataNascimento.getEditor().getText() != null && !dpDataNascimento.getEditor().getText().trim().isEmpty()) {
            try {
                localDate = LocalDate.parse(dpDataNascimento.getEditor().getText().trim(), formatter);
                dpDataNascimento.setValue(localDate);
            } catch (Exception e) {
                exibirAlerta(Alert.AlertType.WARNING, "Data Inválida", "Preencha a data no formato DD/MM/AAAA.");
                return;
            }
        }

        if (turma == null || turma.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Turma Obrigatória", "Selecione uma turma no Passo 1.");
            return;
        }

        if (nome == null || nome.trim().isEmpty() || rmRa == null || rmRa.trim().isEmpty() || localDate == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Preencha Nome Completo, RM/RA e Data de Nascimento.");
            return;
        }

        int idIgnorar = (alunoSelecionado != null) ? alunoSelecionado.getIdAluno() : 0;
        if (alunoDAO.rmJaExiste(rmRa.trim(), idIgnorar)) {
            exibirAlerta(Alert.AlertType.WARNING, "RM/RA Duplicado", "Já existe um aluno cadastrado com o RM/RA '" + rmRa.trim() + "' nesta unidade escolar.");
            return;
        }

        Date dataNascimento = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        if (alunoSelecionado == null) {
            Aluno novo = new Aluno(0, nome.trim(), rmRa.trim(), dataNascimento, turma);
            boolean ok = alunoDAO.inserir(novo);
            if (ok) {
                mostrarSucesso("Aluno matriculado e salvo no banco com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar aluno no banco de dados.");
                return;
            }
        } else {
            alunoSelecionado.setNome(nome.trim());
            alunoSelecionado.setRmRa(rmRa.trim());
            alunoSelecionado.setDataNascimento(dataNascimento);
            alunoSelecionado.setTurma(turma);

            boolean ok = alunoDAO.atualizar(alunoSelecionado);
            if (ok) {
                mostrarSucesso("Dados do aluno atualizados no banco com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao atualizar dados no banco de dados.");
                return;
            }
        }

        recarregarAlunosBanco();
        limparFormulario();
    }

    @FXML
    private void handleBtnExcluir(ActionEvent event) {
        if (modoSomenteLeitura) {
            return;
        }

        if (alunoSelecionado == null) {
            exibirAlerta(Alert.AlertType.INFORMATION, "Atenção", "Selecione um aluno na tabela para excluir.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Exclusão");
        confirm.setHeaderText(null);
        confirm.setContentText("Deseja realmente remover o aluno " + alunoSelecionado.getNome() + "?");

        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            boolean ok = alunoDAO.excluir(alunoSelecionado.getIdAluno());
            if (ok) {
                recarregarAlunosBanco();
                limparFormulario();
                mostrarSucesso("Aluno excluído do banco com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Não Permitido", "Não foi possível excluir o aluno (ele pode possuir notas ou frequências lançadas).");
            }
        }
    }

    @FXML
    private void handleBtnLimpar(ActionEvent event) {
        limparFormulario();
        esconderSucesso();
        tabelaAlunos.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleBtnImportar(ActionEvent event) {
        if (modoSomenteLeitura) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importar Planilha de Alunos (CSV)");
        fileChooser.getExtensionFilters().setAll(
            new FileChooser.ExtensionFilter("Planilhas CSV (*.csv)", "*.csv")
        );
        File arquivo = fileChooser.showOpenDialog(txtNomeAluno.getScene().getWindow());
        if (arquivo != null) {
            exibirAlerta(Alert.AlertType.INFORMATION, "Importação CSV",
                    "Arquivo selecionado: " + arquivo.getName() + "\nA leitura em lote de arquivos CSV será habilitada na próxima versão do módulo Árbora.");
        }
    }

    private void limparFormulario() {
        txtNomeAluno.clear();
        txtRmRa.clear();
        dpDataNascimento.setValue(null);
        dpDataNascimento.getEditor().clear();
        alunoSelecionado = null;
        alteracoesPendentes = false;
    }

    private void mostrarSucesso(String msg) {
        lblMensagemSucesso.setText(msg);
        boxMensagemSucesso.setVisible(true);
    }

    private void esconderSucesso() {
        boxMensagemSucesso.setVisible(false);
    }

    private void atualizarContador() {
        if (lblTotalAlunos != null) {
            int tamanho = (listaFiltrada != null) ? listaFiltrada.size() : listaAlunosBase.size();
            lblTotalAlunos.setText("Total: " + tamanho + " aluno(s)");
        }
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}