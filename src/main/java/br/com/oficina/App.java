package br.com.oficina;

import br.com.oficina.util.JPAUtil;
import jakarta.persistence.EntityManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void init() {
        // Inicia o Hibernate e valida/cria as tabelas no H2 antes da tela abrir
        try (EntityManager em = JPAUtil.getEntityManager()) {
            System.out.println("Banco H2 conectado e tabelas verificadas!");
        }
    }

    @Override
    public void start(Stage stage) {
        // Janela temporária de teste até você carregar o FXML principal
        Scene scene = new Scene(new Pane(), 800, 600);
        stage.setTitle("Sistema Oficina - Teste de Conexão");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        // Encerra o banco H2 com segurança ao fechar a janela
        JPAUtil.fechar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}