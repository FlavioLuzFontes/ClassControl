package classcontrol.controller;

import classcontrol.dao.EscolaDAO;
import classcontrol.dao.TipoUsuarioDAO;
import classcontrol.dao.UsuarioDAO;
import classcontrol.model.Escola;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.TipoUsuario;
import classcontrol.model.Usuario;
import java.net.URL;
import java.util.ArrayList;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

public class UsuarioController implements Initializable {

    @FXML private TextField txtNovoPerfil;
    @FXML private TextField txtNomeUsuario;
    @FXML private ComboBox<Escola> cbEscola;
    @FXML private TextField txtLogin;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<TipoUsuario> cbTipoUsuario;
    @FXML private CheckBox chkAtivo;

    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    @FXML private TableView<Usuario> tabelaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colLogin;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colEscola;
    @FXML private TableColumn<Usuario, String> colSituacao;

    private final ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final TipoUsuarioDAO tipoUsuarioDAO = new TipoUsuarioDAO();
    private final EscolaDAO escolaDAO = new EscolaDAO();
    private Usuario usuarioSelecionado;
    private boolean alteracoesPendentes = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colLogin.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPerfil.setCellValueFactory(cell -> new SimpleStringProperty(
            cell.getValue().getTipoUsuario() != null ? cell.getValue().getTipoUsuario().getDescricao() : ""
        ));
        colEscola.setCellValueFactory(cell -> new SimpleStringProperty(
            cell.getValue().getEscola() != null ? cell.getValue().getEscola().getNome() : ""
        ));
        colSituacao.setCellValueFactory(cell -> new SimpleStringProperty(
            cell.getValue().isAtivo() ? "Ativo" : "Inativo"
        ));

        tabelaUsuarios.setItems(listaUsuarios);

        // Criação de novos cargos globais restrita ao Mantenedor / Master
        if (!SessaoUsuario.isSuperAdmin() && txtNovoPerfil != null) {
            txtNovoPerfil.setDisable(true);
            txtNovoPerfil.setPromptText("Criação de novos cargos restrita ao Mantenedor");
        }

        recarregarCombos();
        recarregarTabela();
        configurarMonitoramentoAlteracoes();

        tabelaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            usuarioSelecionado = novo;
            if (novo != null) {
                String cargoAlvo = (novo.getTipoUsuario() != null) ? novo.getTipoUsuario().getDescricao() : "";
                boolean podeEditar = usuarioDAO.podeGerenciarPerfil(cargoAlvo) && !isPerfilGlobalRestrito(cargoAlvo);

                txtNomeUsuario.setText(novo.getNome());
                txtLogin.setText(novo.getEmail());
                txtSenha.setText(podeEditar ? novo.getSenha() : "");
                chkAtivo.setSelected(novo.isAtivo());

                if (novo.getTipoUsuario() != null) {
                    cbTipoUsuario.setValue(novo.getTipoUsuario());
                }

                if (novo.getEscola() != null) {
                    for (Escola e : cbEscola.getItems()) {
                        if (e.getIdEscola() == novo.getEscola().getIdEscola()) {
                            cbEscola.setValue(e);
                            break;
                        }
                    }
                }

                definirFormularioEditavel(podeEditar);
                alteracoesPendentes = false;
                esconderSucesso();
            }
        });
    }

    private boolean isPerfilGlobalRestrito(String descricao) {
        if (SessaoUsuario.isSuperAdmin() || descricao == null) {
            return false;
        }
        String d = descricao.trim();
        return d.equalsIgnoreCase("Master") || d.equalsIgnoreCase("Mantenedor");
    }

    private void configurarMonitoramentoAlteracoes() {
        txtNomeUsuario.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
        txtLogin.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
        txtSenha.textProperty().addListener((o, a, n) -> alteracoesPendentes = true);
    }

    private void definirFormularioEditavel(boolean editavel) {
        txtNomeUsuario.setDisable(!editavel);
        txtLogin.setDisable(!editavel);
        txtSenha.setDisable(!editavel);
        cbTipoUsuario.setDisable(!editavel);
        chkAtivo.setDisable(!editavel);
    }

    public boolean podeSair() {
        if (!alteracoesPendentes) {
            return true;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Alterações não salvas");
        confirm.setHeaderText(null);
        confirm.setContentText("Existem dados preenchidos que ainda não foram salvos. Deseja sair mesmo assim?");
        Optional<ButtonType> resp = confirm.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }

    private void recarregarCombos() {
        if (SessaoUsuario.isSuperAdmin()) {
            cbEscola.getItems().setAll(escolaDAO.listarTodas());
            cbEscola.setDisable(false);
        } else {
            Usuario logado = SessaoUsuario.getUsuarioLogado();
            if (logado != null && logado.getEscola() != null) {
                cbEscola.getItems().setAll(logado.getEscola());
                cbEscola.setValue(logado.getEscola());
                cbEscola.setDisable(true);
            }
        }
        if (!cbEscola.getItems().isEmpty() && cbEscola.getValue() == null) {
            cbEscola.getSelectionModel().selectFirst();
        }

        List<TipoUsuario> todosPerfis = tipoUsuarioDAO.listarTodos();
        List<TipoUsuario> perfisPermitidos = new ArrayList<>();
        for (TipoUsuario t : todosPerfis) {
            if (isPerfilGlobalRestrito(t.getDescricao())) {
                continue;
            }
            if (usuarioDAO.podeGerenciarPerfil(t.getDescricao())) {
                perfisPermitidos.add(t);
            }
        }

        cbTipoUsuario.getItems().setAll(perfisPermitidos);
        if (!cbTipoUsuario.getItems().isEmpty()) {
            cbTipoUsuario.getSelectionModel().selectFirst();
        }
    }

    private void recarregarTabela() {
        if (SessaoUsuario.isSuperAdmin()) {
            listaUsuarios.setAll(usuarioDAO.listarTodos());
        } else {
            List<Usuario> daEscola = usuarioDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada());
            List<Usuario> filtrados = new ArrayList<>();
            for (Usuario u : daEscola) {
                String cargo = (u.getTipoUsuario() != null) ? u.getTipoUsuario().getDescricao() : "";
                if (isPerfilGlobalRestrito(cargo)) {
                    continue;
                }
                if (u.isAtivo()) {
                    filtrados.add(u);
                }
            }
            listaUsuarios.setAll(filtrados);
        }
    }

    @FXML
    private void handleBtnAdicionarPerfil(ActionEvent event) {
        if (!SessaoUsuario.isSuperAdmin()) {
            exibirAlerta(Alert.AlertType.WARNING, "Acesso Restrito", "Apenas o Mantenedor pode criar novos perfis no sistema.");
            return;
        }

        String descricao = txtNovoPerfil.getText();
        if (descricao == null || descricao.trim().isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Campo Obrigatório", "Digite o nome do novo perfil/função.");
            return;
        }

        TipoUsuario novoTipo = new TipoUsuario(0, descricao.trim());
        boolean ok = tipoUsuarioDAO.inserir(novoTipo);
        if (ok) {
            txtNovoPerfil.clear();
            recarregarCombos();
            cbTipoUsuario.setValue(novoTipo);
            mostrarSucesso("Perfil '" + novoTipo.getDescricao() + "' adicionado com sucesso!");
        } else {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao cadastrar o perfil no banco de dados.");
        }
    }

    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        String nome = txtNomeUsuario.getText();
        String login = txtLogin.getText();
        String senha = txtSenha.getText();
        TipoUsuario perfil = cbTipoUsuario.getValue();
        Escola escola = cbEscola.getValue();
        boolean ativo = chkAtivo.isSelected();

        if (nome == null || nome.trim().isEmpty()
                || login == null || login.trim().isEmpty()
                || senha == null || senha.trim().isEmpty()
                || perfil == null || escola == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Preencha Nome, Login, Senha, Perfil e Unidade Escolar.");
            return;
        }

        if (isPerfilGlobalRestrito(perfil.getDescricao()) || !usuarioDAO.podeGerenciarPerfil(perfil.getDescricao())) {
            exibirAlerta(Alert.AlertType.WARNING, "Permissão Negada", "Seu perfil não tem autorização para gerenciar o cargo: " + perfil.getDescricao());
            return;
        }

        int idIgnorar = (usuarioSelecionado != null) ? usuarioSelecionado.getIdUsuario() : 0;
        if (usuarioDAO.loginJaExiste(login.trim(), idIgnorar)) {
            exibirAlerta(Alert.AlertType.WARNING, "Login Duplicado", "Já existe um usuário cadastrado com o login '" + login.trim() + "'. Informe outro login.");
            return;
        }

        if (usuarioSelecionado == null) {
            Usuario novo = new Usuario();
            novo.setNome(nome.trim());
            novo.setEmail(login.trim());
            novo.setSenha(senha.trim());
            novo.setTipoUsuario(perfil);
            novo.setEscola(escola);
            novo.setAtivo(ativo);

            boolean ok = usuarioDAO.inserir(novo);
            if (ok) {
                mostrarSucesso("Usuário cadastrado com sucesso no banco de dados!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar o usuário no Banco de Dados.");
                return;
            }
        } else {
            String cargoOriginal = (usuarioSelecionado.getTipoUsuario() != null)
                    ? usuarioSelecionado.getTipoUsuario().getDescricao()
                    : "";
            if (isPerfilGlobalRestrito(cargoOriginal) || !usuarioDAO.podeGerenciarPerfil(cargoOriginal)) {
                exibirAlerta(Alert.AlertType.WARNING, "Permissão Negada", "Você não tem autorização para alterar este usuário.");
                return;
            }

            usuarioSelecionado.setNome(nome.trim());
            usuarioSelecionado.setEmail(login.trim());
            usuarioSelecionado.setSenha(senha.trim());
            usuarioSelecionado.setTipoUsuario(perfil);
            usuarioSelecionado.setEscola(escola);
            usuarioSelecionado.setAtivo(ativo);

            boolean ok = usuarioDAO.atualizar(usuarioSelecionado);
            if (ok) {
                mostrarSucesso("Dados do usuário atualizados com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao atualizar os dados do usuário no Banco de Dados.");
                return;
            }
        }

        recarregarTabela();
        limparFormulario();
    }

    @FXML
    private void handleBtnExcluir(ActionEvent event) {
        if (usuarioSelecionado == null) {
            exibirAlerta(Alert.AlertType.INFORMATION, "Atenção", "Selecione um usuário na tabela para continuar.");
            return;
        }

        String cargoAlvo = (usuarioSelecionado.getTipoUsuario() != null)
                ? usuarioSelecionado.getTipoUsuario().getDescricao()
                : "";

        if (isPerfilGlobalRestrito(cargoAlvo) || !usuarioDAO.podeGerenciarPerfil(cargoAlvo)) {
            exibirAlerta(Alert.AlertType.WARNING, "Permissão Negada", "Seu perfil não tem autorização para remover ou inativar este usuário.");
            return;
        }

        boolean isSuperAdmin = SessaoUsuario.isSuperAdmin();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(isSuperAdmin ? "Confirmar Exclusão" : "Confirmar Inativação");
        confirm.setHeaderText(null);
        confirm.setContentText(isSuperAdmin
                ? "Deseja realmente excluir definitivamente o usuário " + usuarioSelecionado.getNome() + "?"
                : "Deseja inativar o acesso de " + usuarioSelecionado.getNome() + "? (O histórico de aulas e notas será preservado)");

        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            boolean ok = isSuperAdmin
                    ? usuarioDAO.excluir(usuarioSelecionado.getIdUsuario())
                    : usuarioDAO.inativar(usuarioSelecionado.getIdUsuario(), cargoAlvo);

            if (ok) {
                recarregarTabela();
                limparFormulario();
                mostrarSucesso(isSuperAdmin ? "Usuário removido com sucesso!" : "Usuário inativado com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Não foi possível concluir a operação.");
            }
        }
    }

    @FXML
    private void handleBtnLimpar(ActionEvent event) {
        limparFormulario();
        esconderSucesso();
        tabelaUsuarios.getSelectionModel().clearSelection();
    }

    private void limparFormulario() {
        definirFormularioEditavel(true);
        recarregarCombos();
        txtNomeUsuario.clear();
        txtLogin.clear();
        txtSenha.clear();
        chkAtivo.setSelected(true);
        usuarioSelecionado = null;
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