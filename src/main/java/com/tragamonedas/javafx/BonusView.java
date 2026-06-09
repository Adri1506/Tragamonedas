package com.tragamonedas.javafx;

import com.tragamonedas.model.BonusResult;
import com.tragamonedas.model.Symbol;
import com.tragamonedas.service.BonusManager;
import com.tragamonedas.service.GameService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.Random;

/**
 * Controlador de la ventana de bonus game - World Slots.
 * Maneja la selección de símbolo bonus con marco luminoso animado.
 */
public class BonusView {

    // === FXML Injections ===
    @FXML private GridPane bonusMatrix;
    @FXML private Label bonusSymbolLabel;
    @FXML private Label remainingSpinsLabel;
    @FXML private Label totalPrizeLabel;
    @FXML private Button stopButton;
    @FXML private VBox bonusInfoBox;

    // === Game Services ===
    private GameService gameService;
    private MainController mainController;

    // === Animation ===
    private Timeline frameAnimation;
    private int currentFramePosition;
    private boolean isAnimating;
    private final Random random = new Random();

    // === Constants ===
    private static final int MATRIX_ROWS = 3;
    private static final int MATRIX_COLS = 5;
    private static final int FRAME_SPEED_MS = 100;
    private static final int CELL_WIDTH = 100;
    private static final int CELL_HEIGHT = 60;

    /**
     * Inyecta el servicio de juego.
     */
    public void setGameService(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Inyecta el controlador principal.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // La inicialización real se hace en setGameService
    }

    /**
     * Inicia el proceso de selección de símbolo bonus.
     */
    public void startSelection() {
        if (gameService == null) return;

        showFrozenMatrix();
        startFrameAnimation();
        updateBonusInfo();

        stopButton.setOnAction(e -> onStopClick());
        stopButton.setDisable(false);
    }

    /**
     * Muestra la matriz congelada del último giro de bonus.
     */
    private void showFrozenMatrix() {
        bonusMatrix.getChildren().clear();

        Symbol[][] matrix = gameService.getSlotMachine().getVisibleMatrix();

        for (int row = 0; row < MATRIX_ROWS; row++) {
            for (int col = 0; col < MATRIX_COLS; col++) {
                StackPane cell = createBonusCell(matrix[row][col]);
                bonusMatrix.add(cell, col, row);
            }
        }
    }

    /**
     * Crea una celda para la ventana de bonus con bandera.
     */
    private StackPane createBonusCell(Symbol symbol) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMinSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMaxSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("symbol-cell");

        // Renderizar bandera
        StackPane flagNode = FlagRenderer.createFlagNode(symbol, CELL_WIDTH - 6, CELL_HEIGHT - 6);
        cell.getChildren().add(flagNode);

        if (symbol.isWild()) {
            cell.getStyleClass().add("symbol-cell-wild");
        }

        return cell;
    }

    /**
     * Inicia la animación del marco luminoso.
     */
    private void startFrameAnimation() {
        isAnimating = true;
        currentFramePosition = 0;

        frameAnimation = new Timeline(new KeyFrame(Duration.millis(FRAME_SPEED_MS), e -> {
            clearFrameHighlight();
            currentFramePosition = random.nextInt(MATRIX_ROWS * MATRIX_COLS);
            highlightFramePosition(currentFramePosition);
        }));

        frameAnimation.setCycleCount(Animation.INDEFINITE);
        frameAnimation.play();
    }

    private void clearFrameHighlight() {
        for (javafx.scene.Node node : bonusMatrix.getChildren()) {
            node.getStyleClass().remove("frame-highlight");
        }
    }

    private void highlightFramePosition(int position) {
        int row = position / MATRIX_COLS;
        int col = position % MATRIX_COLS;

        for (javafx.scene.Node node : bonusMatrix.getChildren()) {
            if (GridPane.getRowIndex(node) == row
                    && GridPane.getColumnIndex(node) == col) {
                node.getStyleClass().add("frame-highlight");
            }
        }
    }

    @FXML
    public void onStopClick() {
        if (!isAnimating) return;

        if (frameAnimation != null) {
            frameAnimation.stop();
        }
        isAnimating = false;

        Symbol bonusSymbol = selectSymbolAtPosition(currentFramePosition);

        try {
            gameService.selectBonusSymbol(bonusSymbol);
            bonusSymbolLabel.setText("Símbolo: " + bonusSymbol.getDisplayName() + " (" + bonusSymbol.getShortCode() + ")");
            startFreeSpins();
        } catch (IllegalStateException e) {
            System.err.println("Error al seleccionar símbolo: " + e.getMessage());
        }
    }

    private Symbol selectSymbolAtPosition(int position) {
        int row = position / MATRIX_COLS;
        int col = position % MATRIX_COLS;

        Symbol[][] matrix = gameService.getSlotMachine().getVisibleMatrix();
        Symbol selectedSymbol = matrix[row][col];

        if (selectedSymbol.isWild()) {
            Symbol[] normalSymbols = Arrays.stream(Symbol.values())
                    .filter(Symbol::isNormalSymbol)
                    .toArray(Symbol[]::new);
            selectedSymbol = normalSymbols[random.nextInt(normalSymbols.length)];
        }

        return selectedSymbol;
    }

    private void startFreeSpins() {
        updateBonusInfo();

        stopButton.setText("GIRAR (BONUS)");
        stopButton.setOnAction(e -> executeFreeSpin());
        stopButton.setDisable(false);

        if (mainController != null) {
            mainController.updateUI();
        }
    }

    private void executeFreeSpin() {
        if (gameService == null || !gameService.getBonusManager().isActive()) return;

        stopButton.setDisable(true);

        new Thread(() -> {
            try {
                BonusResult result = gameService.executeBonusFreeSpin();

                Platform.runLater(() -> {
                    showFreeSpinResult(result);
                    updateBonusInfo();

                    if (gameService.getBonusManager().isCompleted()) {
                        showBonusComplete();
                    } else {
                        stopButton.setDisable(false);
                    }

                    if (mainController != null) {
                        mainController.updateUI();
                    }
                });
            } catch (IllegalStateException e) {
                Platform.runLater(() -> {
                    stopButton.setDisable(false);
                    System.err.println("Error en free spin: " + e.getMessage());
                });
            }
        }).start();
    }

    private void showFreeSpinResult(BonusResult result) {
        Symbol[][] matrix = result.getVisibleMatrix();
        bonusMatrix.getChildren().clear();

        for (int row = 0; row < MATRIX_ROWS; row++) {
            for (int col = 0; col < MATRIX_COLS; col++) {
                StackPane cell = createBonusCell(matrix[row][col]);
                bonusMatrix.add(cell, col, row);
            }
        }

        if (result.hasPrize()) {
            showFreeSpinPrize(result);
        }

        if (result.isReTrigger()) {
            showReTrigger();
        }
    }

    private void showFreeSpinPrize(BonusResult result) {
        Label prizeLabel = new Label("Premio: " + result.getPrize());
        prizeLabel.getStyleClass().add("bonus-prize");
        bonusInfoBox.getChildren().add(prizeLabel);

        AnimationManager.createWinAnimation(prizeLabel);
    }

    private void showReTrigger() {
        Label reTriggerLabel = new Label("RE-TRIGGER! +10 Free Spins");
        reTriggerLabel.getStyleClass().add("retrigger-text");
        bonusInfoBox.getChildren().add(reTriggerLabel);

        updateBonusInfo();
    }

    private void updateBonusInfo() {
        BonusManager bonusManager = gameService.getBonusManager();

        if (bonusManager.isActive()) {
            remainingSpinsLabel.setText("Spins restantes: " + bonusManager.getRemainingFreeSpins());
            totalPrizeLabel.setText("Premio total: " + bonusManager.getTotalBonusPrize());
        }
    }

    private void showBonusComplete() {
        BonusManager bonusManager = gameService.getBonusManager();

        Label completeLabel = new Label("BONUS COMPLETADO!");
        completeLabel.getStyleClass().add("bonus-complete");
        bonusInfoBox.getChildren().add(completeLabel);

        Label finalPrizeLabel = new Label("Premio final: " + bonusManager.getTotalBonusPrize());
        finalPrizeLabel.getStyleClass().add("bonus-final-prize");
        bonusInfoBox.getChildren().add(finalPrizeLabel);

        stopButton.setText("CERRAR");
        stopButton.setOnAction(e -> closeWindow());
        stopButton.setDisable(false);
    }

    private void closeWindow() {
        Stage stage = (Stage) stopButton.getScene().getWindow();
        stage.close();
    }
}
