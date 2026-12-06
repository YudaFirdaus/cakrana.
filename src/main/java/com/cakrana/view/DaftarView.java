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

public class DaftarView extends StackPane {

    private final AkunController akunController;
    private final Runnable onDaftarBerhasil;
    private final Runnable onBukaLogin;

    public DaftarView() {
        this(() -> {}, () -> {});
    }

    public DaftarView(Runnable onDaftarBerhasil, Runnable onBukaLogin) {
        this.akunController = new AkunController();
        this.onDaftarBerhasil = (onDaftarBerhasil != null) ? onDaftarBerhasil : () -> {};
        this.onBukaLogin = (onBukaLogin != null) ? onBukaLogin : () -> {};

        getStyleClass().add("latar-auth");

        Pane latarPemandangan = SplashVIew.buatLatarGambar("/images/bg_splash.jpg");

        VBox areaKonten = new VBox(20);
        areaKonten.setAlignment(Pos.CENTER);
        areaKonten.setPadding(new Insets(28));

        Label judulUtama = new Label("Buat akun Cakrana");
        judulUtama.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.45), 10, 0, 0, 2);");

        VBox kartuDaftar = new VBox(11);
        kartuDaftar.setMaxWidth(360);
        kartuDaftar.setPrefWidth(360);
        kartuDaftar.getStyleClass().add("kartu-kaca-auth");
        kartuDaftar.setStyle("-fx-background-color: rgba(255, 255, 255, 0.93); -fx-background-radius: 18; "
                + "-fx-padding: 24; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.25), 20, 0, 0, 8);");

        String gayaInput = "-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 9; "
                + "-fx-background-radius: 9; -fx-padding: 9 12; -fx-font-size: 13px; -fx-text-fill: #1E293B;";

        VBox grupNama = new VBox(4);
        Label lblNama = new Label("Nama tampilan");
        lblNama.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Muhamad Yuda Firdaus");
        tfNama.getStyleClass().add("input-auth");
        tfNama.setStyle(gayaInput);
        grupNama.getChildren().addAll(lblNama, tfNama);

        VBox grupUsername = new VBox(4);
        Label lblUsername = new Label("Username");
        lblUsername.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Contoh: yuda");
        tfUsername.getStyleClass().add("input-auth");
        tfUsername.setStyle(gayaInput);
        grupUsername.getChildren().addAll(lblUsername, tfUsername);

        VBox grupPassword = new VBox(4);
        Label lblPassword = new Label("Password");
        lblPassword.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Minimal 6 karakter");
        pfPassword.getStyleClass().add("input-auth");
        pfPassword.setStyle(gayaInput);
        grupPassword.getChildren().addAll(lblPassword, pfPassword);

        VBox grupUlangi = new VBox(4);
        Label lblUlangi = new Label("Ulangi password");
        lblUlangi.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        PasswordField pfUlangi = new PasswordField();
        pfUlangi.setPromptText("Ketik ulang password");
        pfUlangi.getStyleClass().add("input-auth");
        pfUlangi.setStyle(gayaInput);
        grupUlangi.getChildren().addAll(lblUlangi, pfUlangi);

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: bold;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnDaftar = new Button("Daftar");
        btnDaftar.getStyleClass().add("tombol-gelap-auth");
        btnDaftar.setStyle("-fx-background-color: #0E2625; -fx-text-fill: white; -fx-font-size: 14px; "
                + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 16; -fx-cursor: hand;");
        btnDaftar.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(btnDaftar, new Insets(6, 0, 0, 0));

        btnDaftar.setOnAction(e -> {
            String nama = tfNama.getText().trim();
            String username = tfUsername.getText().trim();
            String password = pfPassword.getText();
            String ulangi = pfUlangi.getText();

            if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
                lblError.setText("Semua kolom wajib diisi.");
                lblError.setVisible(true);
                lblError.setManaged(true);
                return;
            }
            if (!password.equals(ulangi)) {
                lblError.setText("Konfirmasi password tidak cocok.");
                lblError.setVisible(true);
                lblError.setManaged(true);
                return;
            }

            try {
                akunController.daftar(username, password, nama);
                akunController.masuk(username, password);
                lblError.setVisible(false);
                lblError.setManaged(false);
                this.onDaftarBerhasil.run();
            } catch (RuntimeException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
            }
        });

        HBox barisLogin = new HBox(2);
        barisLogin.setAlignment(Pos.CENTER);

        Label lblTanya = new Label("Sudah punya akun?");
        lblTanya.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Hyperlink linkLogin = new Hyperlink("Masuk");
        linkLogin.getStyleClass().add("link-auth");
        linkLogin.setStyle("-fx-text-fill: #15803D; -fx-font-size: 12px; -fx-font-weight: bold; -fx-border-color: transparent;");
        linkLogin.setOnAction(e -> this.onBukaLogin.run());

        barisLogin.getChildren().addAll(lblTanya, linkLogin);

        kartuDaftar.getChildren().addAll(
                grupNama,
                grupUsername,
                grupPassword,
                grupUlangi,
                lblError,
                btnDaftar,
                barisLogin
        );

        areaKonten.getChildren().addAll(judulUtama, kartuDaftar);
        getChildren().addAll(latarPemandangan, areaKonten);
    }
}