package com.example.latihan;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert; 
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class App extends Application {
    Stage window;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("Water Billing - Tagihan Air");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(12);
        grid.setStyle("-fx-background-color: #f0f4f7;");

        //Input
        Label idLabel = new Label("Nomor Pelanggan:");
        GridPane.setConstraints(idLabel, 0, 0);
        TextField idInput = new TextField();
        idInput.setPromptText("Contoh: 102902392");
        GridPane.setConstraints(idInput, 1, 0);

        Label nameLabel = new Label("Nama Pelanggan:");
        GridPane.setConstraints(nameLabel, 0, 1);
        TextField nameInput = new TextField();
        nameInput.setPromptText("Masukkan nama...");
        GridPane.setConstraints(nameInput, 1, 1);

        Label usageLabel = new Label("Pemakaian (m³):");
        GridPane.setConstraints(usageLabel, 0, 2);
        TextField usageInput = new TextField();
        usageInput.setPromptText("Contoh: 2");
        GridPane.setConstraints(usageInput, 1, 2);

        Label telatLabel = new Label("Hari Keterlambatan:");
        GridPane.setConstraints(telatLabel, 0, 3);
        TextField telatInput = new TextField();
        telatInput.setPromptText("Isi 0 jika tidak telat");
        GridPane.setConstraints(telatInput, 1, 3);

        Label metodeLabel = new Label("Metode Bayar:");
        GridPane.setConstraints(metodeLabel, 0, 4);
        ComboBox<String> metodeInput = new ComboBox<>();
        metodeInput.getItems().addAll("Transfer Bank", "E-Wallet", "Tunai");
        metodeInput.setValue("Transfer Bank");
        GridPane.setConstraints(metodeInput, 1, 4);

        Button actionButton = new Button("Konfirmasi");
        actionButton.setStyle(
            "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"
        );
        GridPane.setConstraints(actionButton, 1, 5);

        // 4. Label Status (Pindah ke baris 6)
        Label statusOutput = new Label("Mengalirkan Kehidupan, Melayani Sepenuh Hati.");
        statusOutput.setStyle("-fx-text-fill: #7f8c8d;");
        GridPane.setConstraints(statusOutput, 1, 6);

        actionButton.setOnAction(e -> {
            try {
                Pembayaran tagihan = new Pembayaran(); 
                
                tagihan.setNomorPelanggan(idInput.getText());
                tagihan.setNamaPelanggan(nameInput.getText());
                
                int pakai = Integer.parseInt(usageInput.getText());
                int telat = Integer.parseInt(telatInput.getText());
                
                tagihan.setPemakaian(pakai);
                tagihan.setKeterlambatan(telat);
                tagihan.hitungTagihan(telat);

                tagihan.setMetodePembayaran(metodeInput.getValue());
                tagihan.setStatusPembayaran("LUNAS");

                Database.simpanTagihan(tagihan);

                // menampilkan pop up
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Water Billing - Tagihan Air");
                alert.setHeaderText("Halo, " + tagihan.namaPelanggan + ". Berikut tagihan yang perlu anda bayar.");
                
                String rincian = 
                    "Rincian biaya:\n" +
                    "----------------------------------\n" +
                    "Tagihan Air : Rp " + (int)tagihan.totalTagihan + "\n" +
                    "Biaya Admin : Rp " + tagihan.biayaAdmin + "\n" +
                    "Denda       : Rp " + (int)tagihan.denda + "\n" +
                    "----------------------------------\n" +
                    "TOTAL BAYAR : Rp " + (int)tagihan.totalBayar + "\n" +
                    "Metode      : " + tagihan.getMetodePembayaran() + "\n" + // Ambil via Getter
                    "Status      : " + tagihan.getStatusPembayaran();
                
                alert.setContentText(rincian);
                alert.showAndWait();

                statusOutput.setText("Berhasil");
                statusOutput.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                
                idInput.clear();
                nameInput.clear();
                usageInput.clear();
                telatInput.clear();

            } catch (Exception ex) {
                statusOutput.setText("Error: " + ex.getMessage());
                statusOutput.setStyle("-fx-text-fill: #c0392b;");
            }
        });

        grid.getChildren().addAll(
            idLabel, idInput, nameLabel, nameInput, 
            usageLabel, usageInput, telatLabel, telatInput, 
            metodeLabel, metodeInput, actionButton, statusOutput
        );

        Scene scene = new Scene(grid, 450, 400); // Ukuran tinggi ditambah sedikit
        window.setScene(scene);
        window.show();
    }
}