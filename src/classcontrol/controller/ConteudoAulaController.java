/**
 * Controlador da tela de Conteúdos da Aula (Registro Pedagógico).
 */
package classcontrol.controller;

import classcontrol.dao.ConteudoAulaDAO;
import classcontrol.dao.TurmaDAO;
import classcontrol.model.RegistroAula;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.Turma;
import classcontrol.model.Usuario;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

public class ConteudoAulaController implements Initializable {

    private boolean dadosSalvos = true;
    private boolean revertendoSelecaoTurma = false;
    private boolean revertendoData = false;
    private boolean podeEditarTurmaAtual = true;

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

    @FXML private TextField txtCodigoBNCC;
    @FXML private TextArea txtAreaObjetivosBNCC;
    @FXML private TextArea txtRecursos;
    @FXML private TextArea txtConteudos;
    @FXML private TextArea txtObservacoes;

    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    private final ConteudoAulaDAO conteudoAulaDAO = new ConteudoAulaDAO();
    private final TurmaDAO turmaDAO = new TurmaDAO();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Map<String, String> catalogoBNCC = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        carregarCatalogoBNCC();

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
                if (podeEditarTurmaAtual && !dadosSalvos && temDadosPreenchidos()) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Atenção: Dados Não Salvos");
                    confirm.setHeaderText("Existem anotações não salvas na data " + formatter.format(antigaData) + ".");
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
            carregarConteudoDaDataETurma(cbTurma.getValue(), novaData);
        });

        recarregarComboTurmas();

        cbTurma.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (revertendoSelecaoTurma) return;
            if (antigo != null && novo != null && !antigo.equals(novo)) {
                if (podeEditarTurmaAtual && !dadosSalvos && temDadosPreenchidos()) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Atenção: Dados Não Salvos");
                    confirm.setHeaderText("Existem anotações da turma " + antigo + " não salvas.");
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

        configurarBotoesAula(btnAula1, "1ª");
        configurarBotoesAula(btnAula2, "2ª");
        configurarBotoesAula(btnAula3, "3ª");
        configurarBotoesAula(btnAula4, "4ª");
        configurarBotoesAula(btnAula5, "5ª");

        configurarMonitoramentoModificacoes();
        txtCodigoBNCC.setOnAction(this::handleBtnInserirObjetivo);

        if (cbTurma.getValue() != null) {
            atualizarTurmaSelecionada(cbTurma.getValue());
        } else {
            Usuario logado = SessaoUsuario.getUsuarioLogado();
            if (logado != null) {
                txtProfessor.setText(logado.getNome());
            }
            avaliarPermissaoEdicao(null);
        }

        dadosSalvos = true;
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

        txtCodigoBNCC.setDisable(!podeEditarTurmaAtual);
        txtAreaObjetivosBNCC.setEditable(podeEditarTurmaAtual);
        txtRecursos.setEditable(podeEditarTurmaAtual);
        txtConteudos.setEditable(podeEditarTurmaAtual);
        txtObservacoes.setEditable(podeEditarTurmaAtual);
        btnAula1.setDisable(!podeEditarTurmaAtual);
        btnAula2.setDisable(!podeEditarTurmaAtual);
        btnAula3.setDisable(!podeEditarTurmaAtual);
        btnAula4.setDisable(!podeEditarTurmaAtual);
        btnAula5.setDisable(!podeEditarTurmaAtual);
    }

    private void configurarMonitoramentoModificacoes() {
        txtAreaObjetivosBNCC.textProperty().addListener((obs, vAnt, vNov) -> dadosSalvos = false);
        txtRecursos.textProperty().addListener((obs, vAnt, vNov) -> dadosSalvos = false);
        txtConteudos.textProperty().addListener((obs, vAnt, vNov) -> dadosSalvos = false);
        txtObservacoes.textProperty().addListener((obs, vAnt, vNov) -> dadosSalvos = false);
    }

    private void atualizarTurmaSelecionada(String nomeTurma) {
        avaliarPermissaoEdicao(nomeTurma);
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        String cargo = (logado != null && logado.getTipoUsuario() != null)
                ? logado.getTipoUsuario().getDescricao().toLowerCase()
                : "";

        if (nomeTurma != null && !nomeTurma.trim().isEmpty()) {
            List<Turma> turmas = turmaDAO.listarTodas();
            for (Turma t : turmas) {
                if (t.getNomeTurma().equalsIgnoreCase(nomeTurma.trim())) {
                    txtCiclo.setText(t.getSala());

                    if ((cargo.contains("professor") || podeEditarTurmaAtual) && logado != null && !SessaoUsuario.isSuperAdmin()) {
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

                    atualizarDisciplinas();
                    break;
                }
            }
        } else {
            txtCiclo.clear();
            txtProfessor.setText(logado != null ? logado.getNome() : "");
        }
        carregarConteudoDaDataETurma(nomeTurma, dpDataAula.getValue());
    }

    private void carregarConteudoDaDataETurma(String nomeTurma, LocalDate data) {
        limparFormularioApenasCampos();
        esconderSucesso();

        if (nomeTurma == null || nomeTurma.trim().isEmpty() || data == null) {
            dadosSalvos = true;
            return;
        }

        List<RegistroAula> registros = conteudoAulaDAO.listarTodos();
        for (RegistroAula reg : registros) {
            if (reg.getTurma() != null && reg.getTurma().equalsIgnoreCase(nomeTurma.trim())
                    && reg.getDataAula() != null && reg.getDataAula().equals(data)) {

                txtAreaObjetivosBNCC.setText(reg.getObjetivosBNCC());
                txtRecursos.setText(reg.getRecursosUtilizados());
                txtConteudos.setText(reg.getConteudosTrabalhados());
                txtObservacoes.setText(reg.getObservacoes());

                String aulasStr = reg.getAulasSelecionadas();
                if (aulasStr != null) {
                    btnAula1.setSelected(aulasStr.contains("1ª"));
                    btnAula2.setSelected(aulasStr.contains("2ª"));
                    btnAula3.setSelected(aulasStr.contains("3ª"));
                    btnAula4.setSelected(aulasStr.contains("4ª"));
                    btnAula5.setSelected(aulasStr.contains("5ª"));
                }
                break;
            }
        }
        dadosSalvos = true;
    }

    private void carregarCatalogoBNCC() {
        catalogoBNCC.put("EI03EF01", "(EI03EF01) Expressar ideias, desejos e sentimentos sobre suas vivências, por meio da linguagem oral e escrita (escrita espontânea), de fotos, desenhos e outras formas de expressão.");
        catalogoBNCC.put("EI03EF09", "(EI03EF09) Levantar hipóteses em relação à linguagem escrita, realizando registros de palavras e textos, por meio de escrita espontânea.");
        catalogoBNCC.put("EI03EO01", "(EI03EO01) Demonstrar empatia pelos outros, percebendo que as pessoas têm diferentes sentimentos, necessidades e maneiras de pensar e agir.");
        catalogoBNCC.put("EI03TS02", "(EI03TS02) Expressar-se livremente por meio de desenho, pintura, colagem, dobradura e escultura, criando produções bidimensionais e tridimensionais.");
        catalogoBNCC.put("EF01LP01", "(EF01LP01) Reconhecer que textos são lidos e escritos da esquerda para a direita e de cima para baixo da página.");
        catalogoBNCC.put("EF01MA01", "(EF01MA01) Utilizar números naturais como indicador de quantidade ou de ordem em diferentes situações cotidianas.");
    }

    private void configurarBotoesAula(ToggleButton btn, String numero) {
        btn.selectedProperty().addListener((obs, antigo, selecionado) -> {
            btn.setText(selecionado ? "✓ " + numero : " " + numero);
            dadosSalvos = false;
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

    private void atualizarDisciplinas() {
        cbDisciplina.getItems().clear();
        cbDisciplina.getItems().addAll("Polivalente", "Língua Portuguesa", "Matemática", "Ciências da Natureza", "História", "Geografia", "Arte", "Educação Física");
        cbDisciplina.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleBtnInserirObjetivo(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;

        String termo = txtCodigoBNCC.getText();
        if (termo == null || termo.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Consulta BNCC", "Digite o código (ex: EI03EF01) ou uma palavra-chave para pesquisar na BNCC.");
            return;
        }

        String termoFormatado = termo.trim().toUpperCase();
        if (catalogoBNCC.containsKey(termoFormatado)) {
            adicionarTextoObjetivo(catalogoBNCC.get(termoFormatado));
            txtCodigoBNCC.clear();
            return;
        }

        List<String> correspondencias = new ArrayList<>();
        for (Map.Entry<String, String> entry : catalogoBNCC.entrySet()) {
            if (entry.getValue().toLowerCase().contains(termo.toLowerCase().trim())) {
                correspondencias.add(entry.getValue());
            }
        }

        if (!correspondencias.isEmpty()) {
            adicionarTextoObjetivo(correspondencias.get(0));
            txtCodigoBNCC.clear();
        } else {
            adicionarTextoObjetivo("(" + termoFormatado + ") Habilidade curricular registrada pelo docente.");
            txtCodigoBNCC.clear();
        }
    }

    private void adicionarTextoObjetivo(String texto) {
        String atual = txtAreaObjetivosBNCC.getText();
        if (atual == null || atual.trim().isEmpty()) {
            txtAreaObjetivosBNCC.setText(texto);
        } else {
            txtAreaObjetivosBNCC.setText(atual + "\n\n" + texto);
        }
        dadosSalvos = false;
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        if (!podeEditarTurmaAtual) {
            exibirAlerta(Alert.AlertType.WARNING, "Modo Acompanhamento",
                    "Seu perfil está em modo de acompanhamento nesta turma. O registro só é habilitado em caso de substituição docente.");
            return;
        }

        String turma = cbTurma.getValue();
        LocalDate data = dpDataAula.getValue();
        String disciplina = cbDisciplina.getValue();
        String objetivos = txtAreaObjetivosBNCC.getText();
        String recursos = txtRecursos.getText();
        String conteudos = txtConteudos.getText();

        List<String> aulas = new ArrayList<>();
        if (btnAula1.isSelected()) aulas.add("1ª");
        if (btnAula2.isSelected()) aulas.add("2ª");
        if (btnAula3.isSelected()) aulas.add("3ª");
        if (btnAula4.isSelected()) aulas.add("4ª");
        if (btnAula5.isSelected()) aulas.add("5ª");

        if (turma == null || turma.trim().isEmpty() || data == null || disciplina == null || disciplina.trim().isEmpty()
                || objetivos == null || objetivos.trim().isEmpty() || recursos == null || recursos.trim().isEmpty()
                || conteudos == null || conteudos.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Preencha todos os campos obrigatórios (*).");
            return;
        }

        if (aulas.isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Seleção de Aula", "Selecione ao menos uma aula para registrar o conteúdo.");
            return;
        }

        RegistroAula registro = new RegistroAula(
                0,
                turma,
                txtCiclo.getText(),
                data,
                disciplina,
                txtProfessor.getText(),
                String.join(", ", aulas),
                objetivos.trim(),
                recursos.trim(),
                conteudos.trim(),
                txtObservacoes.getText() != null ? txtObservacoes.getText().trim() : ""
        );

        boolean ok = conteudoAulaDAO.salvarOuAtualizar(registro);
        if (ok) {
            mostrarSucesso("Registro de Aula gravado no banco com sucesso!");
            dadosSalvos = true;
        } else {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar o conteúdo da aula na base de dados.");
        }
    }

    @FXML
    private void handleBtnNovo(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;

        if (dadosSalvos || !temDadosPreenchidos()) {
            limparFormulario();
            esconderSucesso();
            dadosSalvos = true;
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Novo Registro");
        confirm.setHeaderText("Existem informações não salvas.");
        confirm.setContentText("Deseja descartar as alterações atuais e iniciar um novo registro?");
        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            limparFormulario();
            esconderSucesso();
            dadosSalvos = true;
        }
    }

    @FXML
    private void handleBtnCancelar(ActionEvent event) {
        if (!podeEditarTurmaAtual) return;
        limparFormulario();
        esconderSucesso();
        dadosSalvos = true;
    }

    private boolean temDadosPreenchidos() {
        return (txtAreaObjetivosBNCC.getText() != null && !txtAreaObjetivosBNCC.getText().trim().isEmpty())
                || (txtRecursos.getText() != null && !txtRecursos.getText().trim().isEmpty())
                || (txtConteudos.getText() != null && !txtConteudos.getText().trim().isEmpty());
    }

    private void limparFormulario() {
        dpDataAula.setValue(LocalDate.now());
        limparFormularioApenasCampos();
    }

    private void limparFormularioApenasCampos() {
        txtCodigoBNCC.clear();
        txtAreaObjetivosBNCC.clear();
        txtRecursos.clear();
        txtConteudos.clear();
        txtObservacoes.clear();
        btnAula1.setSelected(false);
        btnAula2.setSelected(false);
        btnAula3.setSelected(false);
        btnAula4.setSelected(false);
        btnAula5.setSelected(false);
    }

    public boolean podeSair() {
        if (podeEditarTurmaAtual && !dadosSalvos && temDadosPreenchidos()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Atenção: Dados Não Salvos");
            confirm.setHeaderText("Existem informações no registro de aula que ainda não foram salvas.");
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