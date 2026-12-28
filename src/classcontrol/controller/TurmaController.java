/**
 * Controlador da tela de Cadastro de Turmas.
 * Gerencia as ações de inclusão, listagem, limpeza e exclusão de turmas conectadas ao banco MySQL.
 */
package classcontrol.controller;

import classcontrol.dao.TurmaDAO;
import classcontrol.dao.UsuarioDAO;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

public class TurmaController implements Initializable {

    @FXML private TextField txtCodigoTurma;
    @FXML private TextField txtNomeTurma;
    @FXML private ComboBox<String> cbCiclo;
    @FXML private ComboBox<String> cbPeriodo;
    @FXML private ComboBox<String> cbAnoLetivo;
    @FXML private ComboBox<String> cbSituacao;
    @FXML private ComboBox<String> cbProfessor;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private ListView<String> listProfessoresTurma;
    @FXML private TextArea txtObservacoes;
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;
    @FXML private TableView<Turma> tabelaTurmas;
    @FXML private TableColumn<Turma, Integer> colCodigo;
    @FXML private TableColumn<Turma, String> colNome;
    @FXML private TableColumn<Turma, String> colCiclo;
    @FXML private TableColumn<Turma, String> colPeriodo;
    @FXML private TableColumn<Turma, String> colProfessores;

    private final ObservableList<String> docentesDestaTurma = FXCollections.observableArrayList();
    private final ObservableList<Turma> listaTurmas = FXCollections.observableArrayList();
    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Turma turmaSelecionada;
    private boolean alteracoesPendentes = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbCiclo.getItems().addAll("Educação Infantil", "Ensino Fundamental I", "Ensino Fundamental II", "Ensino Médio");
        cbPeriodo.getItems().addAll("Matutino", "Vespertino", "Noturno", "Integral");
        cbAnoLetivo.getItems().addAll("2026", "2025", "2024");
        cbSituacao.getItems().addAll("Ativo", "Inativo");
        cbDisciplina.getItems().addAll("Polivalente", "Matemática", "Língua Portuguesa", "Ciências", "História", "Geografia", "Arte", "Educação Física", "Inglês");

        cbAnoLetivo.setValue("2026");
        cbSituacao.setValue("Ativo");
        cbPeriodo.setValue("Matutino");
        cbDisciplina.setValue("Polivalente");

        listProfessoresTurma.setItems(docentesDestaTurma);

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("idTurma"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nomeTurma"));
        colCiclo.setCellValueFactory(new PropertyValueFactory<>("sala"));
        colPeriodo.setCellValueFactory(new PropertyValueFactory<>("horario"));
        colProfessores.setCellValueFactory(new PropertyValueFactory<>("professoresVinculados"));

        tabelaTurmas.setItems(listaTurmas);

        carregarProfessoresBanco();
        recarregarTabelaBanco();
        configurarMonitoramentoAlteracoes();

        tabelaTurmas.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            turmaSelecionada = novo;
            if (novo != null) {
                txtCodigoTurma.setText(String.valueOf(novo.getIdTurma()));
                txtNomeTurma.setText(novo.getNomeTurma());
                cbCiclo.setValue(novo.getSala());
                cbPeriodo.setValue(novo.getHorario());
                docentesDestaTurma.clear();
                if (novo.getProfessoresVinculados() != null && !novo.getProfessoresVinculados().isEmpty()) {
                    String[] partes = novo.getProfessoresVinculados().split("; ");
                    for (String p : partes) {
                        docentesDestaTurma.add(p);
                    }
                }
                alteracoesPendentes = false;
                esconderSucesso();
            }
        });
    }

    private void configurarMonitoramentoAlteracoes() {
        txtCodigoTurma.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
        txtNomeTurma.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
        txtObservacoes.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
        cbCiclo.valueProperty().addListener((o, a, n) -> alteracoesPendentes = true);
    }

    public boolean podeSair() {
        if (!alteracoesPendentes) {
            return true;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Alterações não salvas");
        confirm.setHeaderText(null);
        confirm.setContentText("Existem dados da turma preenchidos que ainda não foram salvos. Deseja sair mesmo assim?");
        Optional<ButtonType> resp = confirm.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }

    // Carrega dinamicamente os professores ativos da escola logada
    private void carregarProfessoresBanco() {
        cbProfessor.getItems().clear();
        for (Usuario u : usuarioDAO.listarProfessoresAtivos()) {
            cbProfessor.getItems().add(u.getNome());
        }
    }

    private void recarregarTabelaBanco() {
        listaTurmas.setAll(turmaDAO.listarTodas());
    }

    @FXML
    private void handleBtnInserirProfessor(ActionEvent event) {
        String professor = cbProfessor.getValue();
        String disciplina = cbDisciplina.getValue();
        if (professor == null || professor.trim().isEmpty() || disciplina == null || disciplina.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Seleção Obrigatória", "Selecione o Professor e a Disciplina.");
            return;
        }

        for (String existente : docentesDestaTurma) {
            String nomeExistente = existente.split("\\(")[0].trim();
            if (nomeExistente.equalsIgnoreCase(professor.trim())) {
                exibirAlerta(Alert.AlertType.INFORMATION, "Aviso", "Este professor já está vinculado a esta turma.");
                return;
            }
        }

        String item = professor.trim() + " (" + disciplina.trim() + ")";
        docentesDestaTurma.add(item);
        alteracoesPendentes = true;
        mostrarSucesso("Docente vinculado: " + item);
    }

    @FXML
    private void handleBtnRemoverDocenteSelecionado(ActionEvent event) {
        String selecionado = listProfessoresTurma.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            docentesDestaTurma.remove(selecionado);
            alteracoesPendentes = true;
            mostrarSucesso("Vínculo removido: " + selecionado);
        } else {
            exibirAlerta(Alert.AlertType.INFORMATION, "Atenção", "Selecione um professor na lista para desvincular.");
        }
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        String codigoStr = txtCodigoTurma.getText();
        String nome = txtNomeTurma.getText();
        String ciclo = cbCiclo.getValue();
        String periodo = cbPeriodo.getValue();

        if (codigoStr == null || codigoStr.trim().isEmpty() || nome == null || nome.trim().isEmpty() || ciclo == null || periodo == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Preencha Código, Nome, Ciclo e Período.");
            return;
        }

        int codigo;
        try {
            codigo = Integer.parseInt(codigoStr.trim());
        } catch (NumberFormatException e) {
            exibirAlerta(Alert.AlertType.ERROR, "Código Inválido", "O código da turma deve ser um número inteiro.");
            return;
        }

        String docentesConcatenados = String.join("; ", docentesDestaTurma);

        if (turmaSelecionada == null) {
            Turma nova = new Turma(codigo, nome.trim(), ciclo, periodo, docentesConcatenados);
            boolean ok = turmaDAO.inserir(nova);
            if (ok) {
                mostrarSucesso("Turma cadastrada com sucesso no banco de dados!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar turma no banco.");
                return;
            }
        } else {
            turmaSelecionada.setIdTurma(codigo);
            turmaSelecionada.setNomeTurma(nome.trim());
            turmaSelecionada.setSala(ciclo);
            turmaSelecionada.setHorario(periodo);
            turmaSelecionada.setProfessoresVinculados(docentesConcatenados);

            boolean ok = turmaDAO.atualizar(turmaSelecionada);
            if (ok) {
                mostrarSucesso("Turma atualizada no banco de dados!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao atualizar turma no banco.");
                return;
            }
        }

        recarregarTabelaBanco();
        limparCampos();
    }

    @FXML
    private void handleBtnExcluir(ActionEvent event) {
        Turma selecionada = tabelaTurmas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione uma turma na tabela para excluir.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Exclusão");
        confirm.setHeaderText(null);
        confirm.setContentText("Deseja realmente remover a turma " + selecionada.getNomeTurma() + "?");
        Optional<ButtonType> resp = confirm.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            boolean ok = turmaDAO.excluir(selecionada.getIdTurma());
            if (ok) {
                recarregarTabelaBanco();
                limparCampos();
                exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Turma excluída com sucesso do banco!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Não foi possível excluir a turma (verifique se existem alunos matriculados vinculados).");
            }
        }
    }

    @FXML
    private void handleBtnLimpar(ActionEvent event) {
        limparCampos();
        esconderSucesso();
        tabelaTurmas.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleBtnImportar(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importar Arquivo de Turmas");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Documentos (*.pdf, *.csv, *.txt)", "*.pdf", "*.csv", "*.txt")
        );
        File arquivo = fileChooser.showOpenDialog(txtNomeTurma.getScene().getWindow());
        if (arquivo != null) {
            mostrarSucesso("Arquivo selecionado: " + arquivo.getName());
        }
    }

    private void limparCampos() {
        txtCodigoTurma.clear();
        txtNomeTurma.clear();
        cbCiclo.setValue(null);
        docentesDestaTurma.clear();
        txtObservacoes.clear();
        turmaSelecionada = null;
        alteracoesPendentes = false;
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