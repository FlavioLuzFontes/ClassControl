/**
 * * Controlador da tela de Cadastro da Escola.
 * Gerencia a inclusão, edição, listagem e exclusão das unidades escolares no banco de dados MySQL via EscolaDAO.
 * */

package classcontrol.controller;

import classcontrol.dao.EscolaDAO;
import classcontrol.model.Escola;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

public class EscolaController implements Initializable {
    
    //Componentes do Formulário
    @FXML private TextField txtNomeFantasia;
    @FXML private TextField txtRazaoSocial;
    @FXML private TextField txtCnpj;
    @FXML private TextField txtInep;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtEndereco;
    
    //Banner de Feedback Visual
    @FXML private HBox boxMensagemSucesso;
    @FXML private Label lblMensagemSucesso;
    
    //Tabela e Colunas
    @FXML private TableView<Escola> tabelaEscolas;
    @FXML private TableColumn<Escola, Integer> colId;
    @FXML private TableColumn<Escola, String> colNome;
    @FXML private TableColumn<Escola, String> colCnpj;
    @FXML private TableColumn<Escola, String> colInep;
    @FXML private TableColumn<Escola, String> colTelefone;
    @FXML private TableColumn<Escola, String> colEmail;
    
    //Atributos de controle e acesso a dados
    private final ObservableList<Escola> listaEscolas = FXCollections.observableArrayList();
    private final EscolaDAO escolaDAO = new EscolaDAO();
    private Escola escolaSelecionada;
    
    //Inicialização da Tela
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("idEscola"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCnpj.setCellValueFactory(new PropertyValueFactory<>("cnpj"));
        colInep.setCellValueFactory(new PropertyValueFactory<>("inep"));
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        tabelaEscolas.setItems(listaEscolas);
        recarregarTabela();
        
        //Preenche o formulário ao clicar em uma linha da tabela
        tabelaEscolas.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) ->{
            escolaSelecionada = novo;
            if(novo!= null) {
                txtNomeFantasia.setText(novo.getNome());
                txtRazaoSocial.setText(novo.getRazaoSocial());
                txtCnpj.setText(novo.getCnpj());
                txtInep.setText(novo.getInep());
                txtTelefone.setText(novo.getTelefone());
                txtEmail.setText(novo.getEmail());
                txtEndereco.setText(novo.getEndereco());
                esconderSucesso();
            }
        });       
    }
    
    //Recarrega os dados do Banco na tabela
    private void recarregarTabela() {
        listaEscolas.setAll(escolaDAO.listarTodas());
    }
    
    //Ação do botão Salvar (Inserir ou Atualizar)
    @FXML
    private void handleBtnSalvar(ActionEvent event) {
        String nome = txtNomeFantasia.getText();
        String razao = txtRazaoSocial.getText();
        String cnpj = txtCnpj.getText();
        String inep = txtInep.getText();
        String telefone = txtTelefone.getText();
        String email = txtEmail.getText();
        String endereco = txtEndereco.getText();
        
        if (nome == null || nome.trim().isEmpty()
                || razao == null || razao.trim().isEmpty()
                || cnpj == null || cnpj.trim().isEmpty()
                || inep == null || inep.trim().isEmpty()
                || telefone == null || telefone.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || endereco == null || endereco.trim().isEmpty()
                ) {
            exibirAlerta(Alert.AlertType.WARNING, "Campos Obrigatórios", "Preencha todos os campos institucionais marcados com *.");
            return;
        }
        if (escolaSelecionada == null) {
            Escola nova = new Escola(
            0,
            nome.trim(),
            razao.trim(),
            cnpj.trim(),
            endereco.trim(),
            telefone.trim(),
            email.trim(),
            inep.trim()
            );
            
            boolean ok = escolaDAO.inserir(nova);
            if (ok) {
                mostrarSucesso("Unidade escolar cadastrada com sucesso no banco de dados!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gravar os dados da escola.");
            }
        } else {
            escolaSelecionada.setNome(nome.trim());
            escolaSelecionada.setRazaoSocial(razao.trim());
            escolaSelecionada.setCnpj(cnpj.trim());
            escolaSelecionada.setInep(inep.trim());
            escolaSelecionada.setTelefone(telefone.trim());
            escolaSelecionada.setEmail(email.trim());
            escolaSelecionada.setEndereco(endereco.trim());
            
            boolean ok = escolaDAO.atualizar(escolaSelecionada);
            if (ok) {
                mostrarSucesso("Dados da unidade escolar atualizados com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao atualizar os dados da escola no MySQL.");
            }
        }
        
        recarregarTabela();
        limparFormulario();
    }
    
    //Ação do Botão Excluir
    @FXML
    private void handleBtnExcluir(ActionEvent event) {
        if (escolaSelecionada == null) {
            exibirAlerta(Alert.AlertType.INFORMATION, "Atenção", "Selecione uma escola na tabela para excluir.");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Exclusão");
        confirm.setHeaderText(null);
        confirm.setContentText("Deseja realmente remover a unidade " + escolaSelecionada.getNome() + "?");
        
        Optional<ButtonType> resp = confirm.showAndWait();
        if(resp.isPresent() && resp.get() == ButtonType.OK) {
            boolean ok = escolaDAO.excluir(escolaSelecionada.getIdEscola());
            if (ok) {
                recarregarTabela();
                limparFormulario();
                mostrarSucesso("Unidade escolar removida com sucesso!");
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Erro", "Não foi possível excluir a escola (verifique se existem usuário vinculados a ela).");
                }
        }
    }
    
    //Ação do Botão Limpar
    @FXML
    private void handleBtnLimpar(ActionEvent event) {
        limparFormulario();
        esconderSucesso();
        tabelaEscolas.getSelectionModel().clearSelection();
    }
    
    //Métodos auxliares de interface
    private void limparFormulario () {
        txtNomeFantasia.clear();
        txtRazaoSocial.clear();
        txtCnpj.clear();
        txtInep.clear();
        txtTelefone.clear();
        txtEmail.clear();
        txtEndereco.clear();
        escolaSelecionada = null;
    }
    
    private void mostrarSucesso(String msg) {
        lblMensagemSucesso.setText(msg);
        boxMensagemSucesso.setVisible(true);
    }
    
    private void esconderSucesso(){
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
