package br.com.oficina;

import br.com.oficina.util.AlertaUtil;
import br.com.oficina.util.JPAUtil;
import jakarta.persistence.EntityManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void init() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            System.out.println("Banco H2 conectado e tabelas verificadas!");
        }
    }

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1024, 680);
            stage.setTitle("Sistema de Gestão — Oficina Mecânica");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            AlertaUtil.exibirErro(
                    "Erro de inicialização",
                    "Falha ao carregar a tela principal: " + e.getMessage()
            );
        }
    }

    @Override
    public void stop() {
        JPAUtil.fechar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}