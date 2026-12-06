/*
 * Controlador da tela de Gestão de Usuários e Perfis de Acesso.
 * Gerencia o cadastro de operadores (docentes, coordenadores, diretores) e funções institucionais no MySQL.
 */

package classcontrol.controller;

import classcontrol.dao.EscolaDAO;
import classcontrol.dao.TipoUsuarioDAO;
import classcontrol.dao.UsuarioDAO;
import classcontrol.model.Escola;
import classcontrol.model.SessaoUsuario;
import classcontrol.model.TipoUsuario;
import classcontrol.model.Usuario;
import java.net.URL;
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

    // COMPONENTES DO PAINEL DE PERFIL
    @FXML private TextField txtNovoPerfil;

    // COMPONENTES DO FORMULÁRIO DE USUÁRIO
    @FXML private TextField txtNomeUsuario;
    @FXML private ComboBox<Escola> cbEscola;
    @FXML private TextField txtLogin;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<TipoUsuario> cbTipoUsuario;
    @FXML private CheckBox chkAtivo;

    // BANNER DE FEEDBACK VISUAL
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;

    // TABELA E COLUNAS
    @FXML private TableView<Usuario> tabelaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colLogin;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colEscola;
    @FXML private TableColumn<Usuario, String> colSituacao;

    // ATRIBUTOS DE CONTROLE E ACESSO A DADOS
    private final ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final TipoUsuarioDAO tipoUsuarioDAO = new TipoUsuarioDAO();
    private final EscolaDAO escolaDAO = new EscolaDAO();
    private Usuario usuarioSelecionado;

    // INICIALIZAÇÃO DA TELA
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

        recarregarCombos();
        recarregarTabela();

        // PREENCHE O FORMULÁRIO AO SELECIONAR UM USUÁRIO NA TABELA
        tabelaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            usuarioSelecionado = novo;
            if (novo != null) {
                txtNomeUsuario.setText(novo.getNome());
                txtLogin.setText(novo.getEmail());
                txtSenha.setText(novo.getSenha());
                chkAtivo.setSelected(novo.isAtivo());

                if (novo.getTipoUsuario() != null) {
                    for (TipoUsuario t : cbTipoUsuario.getItems()) {
                        if (t.getIdTipoUsuario() == novo.getTipoUsuario().getIdTipoUsuario()) {
                            cbTipoUsuario.setValue(t);
                            break;
                        }
                    }
                }

                if (novo.getEscola() != null) {
                    for (Escola e : cbEscola.getItems()) {
                        if (e.getIdEscola() == novo.getEscola().getIdEscola()) {
                            cbEscola.setValue(e);
                            break;
                        }
                    }
                }
                esconderSucesso();
            }
        });
    }

    // RECARREGA OS COMBOS DE ESCOLAS E PERFIS DO BANCO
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

        cbTipoUsuario.getItems().setAll(tipoUsuarioDAO.listarTodos());
        if (!cbTipoUsuario.getItems().isEmpty()) {
            cbTipoUsuario.getSelectionModel().selectFirst();
        }
    }

    // RECARREGA A TABELA DE USUÁRIOS DO BANCO
    private void recarregarTabela() {
        if (SessaoUsuario.isSuperAdmin()) {
            listaUsuarios.setAll(usuarioDAO.listarTodos());
        } else {
            listaUsuarios.setAll(usuarioDAO.listarPorEscola(SessaoUsuario.getIdEscolaLogada()));
        }
    }

    // AÇÃO PARA CADASTRAR UM NOVO PERFIL / CARGO
    @FXML
    private void handleBtnAdicionarPerfil(ActionEvent event) {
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

    // AÇÃO DO BOTÃO SALVAR USUÁRIO (INSERIR OU ATUALIZAR)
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
            }
        } else {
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
            }
        }

        recarregarTabela();
        limparFormulario();
    }

    // AÇÃO DO BOTÃO EXCLUIR USUÁRIO
    @FXML
    private void handleBtnExcluir(ActionEvent event) {
        if (usuarioSelecionado == null) {
            exibirAlerta(Alert.AlertType.INFORMATION, "Atenção", "Selecione um usuário na tabela para excluir.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Exclusão");
        confirm.setHeaderText(null);
        confirm.setContentText("Deseja realmente remover o usuário " + usuarioSelecionado.getNome() + "?");

        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            boolean ok = usuarioDAO.excluir(usuarioSelecionado.getIdUsuario());
            if (ok) {
                recarregarTabela();
                limparFormulario();
                mostrarSucesso("Usuário removido com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Não foi possível excluir o usuário (verifique se ele possui turmas ou aulas vinculadas).");
            }
        }
    }

    // AÇÃO DO BOTÃO LIMPAR
    @FXML
    private void handleBtnLimpar(ActionEvent event) {
        limparFormulario();
        esconderSucesso();
        tabelaUsuarios.getSelectionModel().clearSelection();
    }

    // MÉTODOS AUXILIARES DE INTERFACE
    private void limparFormulario() {
        txtNomeUsuario.clear();
        txtLogin.clear();
        txtSenha.clear();
        chkAtivo.setSelected(true);
        usuarioSelecionado = null;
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