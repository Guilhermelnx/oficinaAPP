package br.com.oficina.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public final class AlertaUtil {

    private AlertaUtil() {
        // Classe utilitária não deve ser instanciada
    }

    public static void exibirSucesso(String titulo, String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensagem);
    }

    public static void exibirAviso(String titulo, String mensagem) {
        mostrar(Alert.AlertType.WARNING, titulo, mensagem);
    }

    public static void exibirErro(String titulo, String mensagem) {
        mostrar(Alert.AlertType.ERROR, titulo, mensagem);
    }

    public static boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);

        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}