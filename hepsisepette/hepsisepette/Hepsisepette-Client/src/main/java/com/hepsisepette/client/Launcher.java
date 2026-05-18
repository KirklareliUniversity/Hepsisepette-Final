package com.hepsisepette.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class Launcher extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // İlk açılacak ekranımız olan Giriş sayfasını bul ve yükle
        URL ekranYolu = Launcher.class.getClassLoader().getResource("view/giris.fxml");

        if (ekranYolu == null) {
            System.out.println("HATA: giris.fxml dosyası bulunamadı!");
            System.exit(1);
        }

        Parent root = FXMLLoader.load(ekranYolu);
        Scene scene = new Scene(root);

        // Pencere ayarları
        primaryStage.setTitle("Hepsisepette - Hoş Geldiniz");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false); // Ekran boyutunu sabitle
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}