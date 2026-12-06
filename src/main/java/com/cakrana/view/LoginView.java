package com.cakrana.view;

import com.cakrana.controller.AkunController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView extends StackPane {

    private final AkunController akunController;
    private final Runnable onLoginBerhasil;
    private final Runnable onBukaDaftar;

    public LoginView() {
        this(() -> {}, () -> {});
    }

    public LoginView(Runnable onLoginBerhasil, Runnable onBukaDaftar) {
        this.akunController = new AkunController();
        this.onLoginBerhasil = (onLoginBerhasil != null) ? onLoginBerhasil : () -> {};
        this.onBukaDaftar = (onBukaDaftar != null) ? onBukaDaftar : () -> {};

        getStyleClass().add("latar-auth");

        Pane latarPemandangan = SplashVIew.buatLatarGambar("/images/bg_splash.jpg");

        VBox areaKonten = new VBox(22);
        areaKonten.setAlignment(Pos.CENTER);
        areaKonten.setPadding(new Insets(32));

        Label judulUtama = new Label("Selamat datang di Cakrana");
        judulUtama.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.45), 10, 0, 0, 2);");

        VBox kartuLogin = new VBox(12);
        kartuLogin.setMaxWidth(340);
        kartuLogin.setPrefWidth(340);
        kartuLogin.getStyleClass().add("kartu-kaca-auth");
        // Gaya kartu kaca solid langsung dipasang agar tidak transparan
        kartuLogin.setStyle("-fx-background-color: rgba(255, 255, 255, 0.93); -fx-background-radius: 18; "
                + "-fx-padding: 24; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.25), 20, 0, 0, 8);");

        String gayaInput = "-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 9; "
                + "-fx-background-radius: 9; -fx-padding: 9 12; -fx-font-size: 13px; -fx-text-fill: #1E293B;";

        VBox grupUsername = new VBox(5);
        Label lblUsername = new Label("Username");
        lblUsername.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username");
        tfUsername.getStyleClass().add("input-auth");
        tfUsername.setStyle(gayaInput);
        grupUsername.getChildren().addAll(lblUsername, tfUsername);

        VBox grupPassword = new VBox(5);
        Label lblPassword = new Label("Password");
        lblPassword.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password");
        pfPassword.getStyleClass().add("input-auth");
        pfPassword.setStyle(gayaInput);
        grupPassword.getChildren().addAll(lblPassword, pfPassword);

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: bold;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnMasuk = new Button("Masuk");
        btnMasuk.getStyleClass().add("tombol-gelap-auth");
        btnMasuk.setStyle("-fx-background-color: #0E2625; -fx-text-fill: white; -fx-font-size: 14px; "
                + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 16; -fx-cursor: hand;");
        btnMasuk.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(btnMasuk, new Insets(6, 0, 0, 0));

        Runnable prosesMasuk = () -> {
            String username = tfUsername.getText().trim();
            String password = pfPassword.getText();

            if (username.isEmpty() || password.isEmpty()) {
                lblError.setText("Username dan password wajib diisi.");
                lblError.setVisible(true);
                lblError.setManaged(true);
                return;
            }

            try {
                akunController.masuk(username, password);
                lblError.setVisible(false);
                lblError.setManaged(false);
                this.onLoginBerhasil.run();
            } catch (RuntimeException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
            }
        };

        btnMasuk.setOnAction(e -> prosesMasuk.run());
        pfPassword.setOnAction(e -> prosesMasuk.run());

        HBox barisDaftar = new HBox(2);
        barisDaftar.setAlignment(Pos.CENTER);

        Label lblTanya = new Label("Belum punya akun?");
        lblTanya.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Hyperlink linkDaftar = new Hyperlink("Daftar");
        linkDaftar.getStyleClass().add("link-auth");
        linkDaftar.setStyle("-fx-text-fill: #15803D; -fx-font-size: 12px; -fx-font-weight: bold; -fx-border-color: transparent;");
        linkDaftar.setOnAction(e -> this.onBukaDaftar.run());

        barisDaftar.getChildren().addAll(lblTanya, linkDaftar);

        kartuLogin.getChildren().addAll(
                grupUsername,
                grupPassword,
                lblError,
                btnMasuk,
                barisDaftar
        );

        areaKonten.getChildren().addAll(judulUtama, kartuLogin);
        getChildren().addAll(latarPemandangan, areaKonten);
    }
}