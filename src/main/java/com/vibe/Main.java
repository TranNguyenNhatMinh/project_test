package com.vibe;

import com.vibe.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage stage) throws IOException {
        URL fxml = getClass().getResource("/fxml/login.fxml");
        if (fxml == null) {
            throw new IOException("Cannot find /fxml/login.fxml in classpath");
        }

        FXMLLoader loader = new FXMLLoader(fxml);
        Scene scene = new Scene(loader.load(), 1280, 720);

        URL css = getClass().getResource("/css/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        URL loginCss = getClass().getResource("/css/login.css");
        if (loginCss != null) scene.getStylesheets().add(loginCss.toExternalForm());

        stage.setTitle("VIBE");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(640);
        stage.setResizable(true);
        stage.show();
        log.info("VIBE started");
    }

    @Override
    public void stop() {
        DatabaseConfig.shutdown();
        log.info("VIBE stopped");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
