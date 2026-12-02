package br.com.oficina;

import br.com.oficina.util.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/cliente-view.fxml"));
        Scene scene = new Scene(loader.load(), 800, 520);
        stage.setTitle("Sistema de Gestão - Oficina Mecânica");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        JPAUtil.fechar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}