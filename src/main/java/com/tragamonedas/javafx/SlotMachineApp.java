package com.tragamonedas.javafx;

import com.tragamonedas.service.BonusManager;
import com.tragamonedas.service.GameService;
import com.tragamonedas.service.PrizeCalculator;
import com.tragamonedas.service.SlotMachine;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Aplicación principal JavaFX - World Slots.
 * Tema: Banderas del Mundo.
 * Inicializa los servicios del juego y carga la interfaz gráfica.
 */
public class SlotMachineApp extends Application {

    private static final int INITIAL_CREDITS = 1000;
    private static final int WINDOW_WIDTH = 1050;
    private static final int WINDOW_HEIGHT = 720;
    private static final String WINDOW_TITLE = "World Slots - Banderas del Mundo";

    private GameService gameService;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Inicializar servicios del juego
        initializeGameServices();

        // Cargar FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_view.fxml"));
        Parent root = loader.load();

        // Obtener el controller y inyectar dependencias
        MainController controller = loader.getController();
        controller.setGameService(gameService);

        // Configurar escena
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        // Configurar ventana
        primaryStage.setTitle(WINDOW_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * Inicializa los servicios del juego.
     */
    private void initializeGameServices() {
        BonusManager bonusManager = new BonusManager();
        PrizeCalculator prizeCalculator = new PrizeCalculator();
        SlotMachine slotMachine = new SlotMachine(prizeCalculator, bonusManager);
        gameService = new GameService(slotMachine, bonusManager, INITIAL_CREDITS);
    }

    /**
     * Punto de entrada de la aplicación.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
