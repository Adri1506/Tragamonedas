package com.tragamonedas.javafx;

import com.tragamonedas.model.*;
import com.tragamonedas.service.BonusManager;
import com.tragamonedas.service.GameService;
import com.tragamonedas.service.PrizeCalculator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.util.Duration;

/**
 * Controlador principal de la interfaz JavaFX - World Slots.
 * Maneja la interacción del usuario con el juego de tragamonedas.
 * Orquesta las operaciones a través de GameService (capa de servicio).
 */
public class MainController {

    // === FXML Injections ===
    @FXML private GridPane reelsContainer;
    @FXML private Label creditsLabel;
    @FXML private Label betPerLineLabel;
    @FXML private Label activeLinesLabel;
    @FXML private Label totalWinLabel;
    @FXML private Label statusLabel;
    @FXML private Button spinButton;
    @FXML private Button lineDownButton;
    @FXML private Button lineUpButton;
    @FXML private Button betDownButton;
    @FXML private Button betUpButton;
    @FXML private Button maxBetButton;
    @FXML private Button addCreditsButton;
    @FXML private VBox paytableBox;
    @FXML private Label lastPrizeLabel;

    // === Game Service (Dependency Injection) ===
    private GameService gameService;

    // === Animation Manager ===
    private final AnimationManager animationManager = new AnimationManager();

    // === State Flags ===
    private boolean hasVisibleResult = false;

    // === Bonus State (INLINE) ===
    private boolean inBonusSelection = false;
    private javafx.animation.Timeline frameAnimation;
    private int currentFramePosition;

    // === UI Constants ===
    private static final int CELL_WIDTH = 130;
    private static final int CELL_HEIGHT = 85;

    // Line names for display
    private static final String[] LINE_NAMES = {"2", "1", "3", "4", "5"};

    /**
     * Inyecta el servicio de juego.
     * Llamado por SlotMachineApp después de cargar el FXML.
     */
    public void setGameService(GameService gameService) {
        this.gameService = gameService;
        hasVisibleResult = false;
        showEmptyMatrix();
        buildPaytableDisplay();
        updateUI();
    }

    /**
     * Inicialización automática después de cargar el FXML.
     */
    @FXML
    public void initialize() {
        // La inicialización real se hace en setGameService()
    }

    /**
     * Actualiza la interfaz gráfica con el estado actual del juego.
     */
    public void updateUI() {
        if (gameService == null) return;

        // Actualizar información de crédito y apuesta
        creditsLabel.setText(String.valueOf(gameService.getCredits()));
        Bet currentBet = gameService.getCurrentBet();
        betPerLineLabel.setText(String.valueOf(currentBet.getTotalBet()));
        activeLinesLabel.setText(String.valueOf(currentBet.getActiveLines()));

        // Actualizar estado de botones
        updateButtonStates();

        // Actualizar estado de bonus
        updateBonusStatus();

        // Actualizar números de líneas activos
        updateLineNumbers();
    }

    /**
     * Actualiza el estado habilitado/deshabilitado de los botones.
     * Durante la selección de símbolo bonus (inBonusSelection),
     * no se modifica el botón GIRAR/DETENER porque lo controla triggerBonus/stop.
     */
    private void updateButtonStates() {
        // No cambiar el estado del botón durante selección de bonus
        if (inBonusSelection) return;

        boolean canSpin = gameService.canSpin();
        boolean inFreeSpins = gameService.getBonusManager().isActive();

        spinButton.setDisable(!canSpin && !inFreeSpins);

        if (inFreeSpins) {
            spinButton.setText("\uD83D\uDD34 GIRAR (BONUS)");
            spinButton.getStyleClass().removeAll("btn-spin", "btn-stop");
            spinButton.getStyleClass().add("btn-spin-bonus");
        } else {
            spinButton.setText("\uD83D\uDD34 GIRAR");
            spinButton.getStyleClass().removeAll("btn-spin-bonus", "btn-stop");
            spinButton.getStyleClass().add("btn-spin");
        }

        // Botones de configuración
        boolean configDisabled = inFreeSpins;
        lineDownButton.setDisable(configDisabled);
        lineUpButton.setDisable(configDisabled);
        betDownButton.setDisable(configDisabled);
        betUpButton.setDisable(configDisabled);
        maxBetButton.setDisable(configDisabled);
    }

    /**
     * Actualiza la información de estado del bonus.
     */
    private void updateBonusStatus() {
        BonusManager bonusManager = gameService.getBonusManager();

        if (bonusManager.isSelectingSymbol()) {
            statusLabel.setText("Seleccione símbolo bonus...");
            statusLabel.getStyleClass().removeAll("status-completed");
            statusLabel.getStyleClass().add("status-bonus");
        } else if (bonusManager.isActive()) {
            statusLabel.setText(String.format("BONUS: %s | Spins: %d | Premio: %d",
                    bonusManager.getBonusSymbol().getDisplayName(),
                    bonusManager.getRemainingFreeSpins(),
                    bonusManager.getTotalBonusPrize()));
            statusLabel.getStyleClass().removeAll("status-completed");
            statusLabel.getStyleClass().add("status-bonus");
        } else if (bonusManager.isCompleted()) {
            statusLabel.setText(String.format("BONUS COMPLETADO: %d créditos",
                    bonusManager.getTotalBonusPrize()));
            statusLabel.getStyleClass().removeAll("status-bonus");
            statusLabel.getStyleClass().add("status-completed");
        } else {
            statusLabel.setText("Listo para girar");
            statusLabel.getStyleClass().removeAll("status-bonus", "status-completed");
        }
    }

    /**
     * Muestra una matriz vacía de 3x5 con banderas de fondo.
     */
    private void showEmptyMatrix() {
        reelsContainer.getChildren().clear();
        for (int row = 0; row < 3; row++) {
            // Número de línea izquierdo
            Label leftLineNum = createLineNumber(row, false);
            reelsContainer.add(leftLineNum, 0, row + 1);

            // Celdas de símbolos (columnas 1-5)
            for (int col = 0; col < 5; col++) {
                StackPane cell = createEmptyCell(row, col);
                reelsContainer.add(cell, col + 1, row + 1);
            }

            // Número de línea derecho
            Label rightLineNum = createLineNumber(row, false);
            reelsContainer.add(rightLineNum, 6, row + 1);
        }

        // Configurar columnas
        configureGridConstraints();
    }

    /**
     * Configura las restricciones del GridPane para el layout correcto.
     */
    private void configureGridConstraints() {
        reelsContainer.getColumnConstraints().clear();
        reelsContainer.getRowConstraints().clear();

        // Columna 0: línea izquierda (ancho fijo)
        ColumnConstraints leftLineCol = new ColumnConstraints(30);
        leftLineCol.setHalignment(javafx.geometry.HPos.CENTER);
        reelsContainer.getColumnConstraints().add(leftLineCol);

        // Columnas 1-5: celdas de símbolos
        for (int i = 0; i < 5; i++) {
            ColumnConstraints cellCol = new ColumnConstraints(CELL_WIDTH + 4);
            cellCol.setHalignment(javafx.geometry.HPos.CENTER);
            reelsContainer.getColumnConstraints().add(cellCol);
        }

        // Columna 6: línea derecha (ancho fijo)
        ColumnConstraints rightLineCol = new ColumnConstraints(30);
        rightLineCol.setHalignment(javafx.geometry.HPos.CENTER);
        reelsContainer.getColumnConstraints().add(rightLineCol);

        // Fila 0: espacio superior
        RowConstraints topRow = new RowConstraints(5);
        reelsContainer.getRowConstraints().add(topRow);

        // Filas 1-3: celdas
        for (int i = 0; i < 3; i++) {
            RowConstraints cellRow = new RowConstraints(CELL_HEIGHT + 4);
            cellRow.setValignment(javafx.geometry.VPos.CENTER);
            reelsContainer.getRowConstraints().add(cellRow);
        }
    }

    /**
     * Construye la tabla de premios en el panel derecho.
     */
    private void buildPaytableDisplay() {
        if (paytableBox == null) return;
        paytableBox.getChildren().clear();

        // Encabezado con fondo azul
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.setSpacing(8);
        headerRow.setStyle("-fx-padding: 4 5; -fx-background-color: rgba(30,60,120,0.5); -fx-background-radius: 4;");

        Label headerFlag = new Label("País");
        headerFlag.setStyle("-fx-text-fill: #88bbff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-min-width: 50;");
        headerRow.getChildren().add(headerFlag);

        String[] headers = {"X2", "X3", "X4", "X5"};
        for (String h : headers) {
            Label headerLabel = new Label(h);
            headerLabel.setStyle("-fx-text-fill: #88bbff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-min-width: 40; -fx-alignment: center;");
            headerRow.getChildren().add(headerLabel);
        }
        paytableBox.getChildren().add(headerRow);

        // Símbolos normales - ordenados por premio máximo (menor a mayor)
        Symbol[] symbols = java.util.Arrays.stream(Symbol.values())
            .filter(Symbol::isNormalSymbol)
            .sorted((a, b) -> {
                long maxA = PrizeCalculator.getPaytableForSymbol(a).values().stream().mapToLong(Long::longValue).max().orElse(0);
                long maxB = PrizeCalculator.getPaytableForSymbol(b).values().stream().mapToLong(Long::longValue).max().orElse(0);
                return Long.compare(maxA, maxB);
            })
            .toArray(Symbol[]::new);

        for (Symbol symbol : symbols) {
            java.util.Map<Integer, Long> paytable = PrizeCalculator.getPaytableForSymbol(symbol);
            HBox row = createPaytableRowWithFlag(symbol, paytable);
            paytableBox.getChildren().add(row);
        }

        // WILD - bandera mundo + "Comodín"
        HBox wildRow = new HBox();
        wildRow.setAlignment(Pos.CENTER_LEFT);
        wildRow.setSpacing(6);
        wildRow.setStyle("-fx-padding: 3 5; -fx-background-color: rgba(68,136,255,0.15); -fx-background-radius: 4;");

        StackPane wildFlag = FlagRenderer.createFlagNode(Symbol.WILD, 50, 32);
        wildRow.getChildren().add(wildFlag);

        Label wildLabel = new Label("Comodín");
        wildLabel.setStyle("-fx-text-fill: #ff6600; -fx-font-size: 11px; -fx-font-weight: bold;");
        wildRow.getChildren().add(wildLabel);

        paytableBox.getChildren().add(wildRow);
    }

    private HBox createPaytableRowWithFlag(Symbol symbol, java.util.Map<Integer, Long> paytable) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setSpacing(8);
        row.setStyle("-fx-padding: 4 5;");

        // Bandera pequeña
        StackPane flagNode = FlagRenderer.createFlagNode(symbol, 50, 32);
        row.getChildren().add(flagNode);

        // Multiplicadores
        String[] counts = {"2", "3", "4", "5"};
        for (String count : counts) {
            Long multiplier = paytable.get(Integer.parseInt(count));
            Label multLabel;
            if (multiplier == null || multiplier == 0) {
                multLabel = new Label("-");
                multLabel.setStyle("-fx-text-fill: #555577; -fx-font-size: 13px; -fx-min-width: 40; -fx-alignment: center;");
            } else {
                multLabel = new Label(String.valueOf(multiplier));
                multLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 13px; -fx-font-weight: bold; -fx-min-width: 40; -fx-alignment: center;");
            }
            row.getChildren().add(multLabel);
        }

        return row;
    }

    private Label createPaytableHeader(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("paytable-header");
        label.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 10));
        return label;
    }

    private Label createPaytableRow(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("paytable-row");
        return label;
    }

    private String formatMultiplier(Long multiplier) {
        if (multiplier == null || multiplier == 0) return "-";
        return String.valueOf(multiplier);
    }

    /**
     * Actualiza los números de líneas a los lados de la matriz.
     */
    private void updateLineNumbers() {
        int activeLines = gameService.getCurrentBet().getActiveLines();
        for (javafx.scene.Node node : reelsContainer.getChildren()) {
            if (node instanceof Label label && label.getStyleClass().contains("line-number")) {
                String lineNum = label.getText();
                try {
                    int lineIndex = Integer.parseInt(lineNum);
                    if (lineIndex <= activeLines) {
                        if (!label.getStyleClass().contains("line-number-active")) {
                            label.getStyleClass().add("line-number-active");
                        }
                    } else {
                        label.getStyleClass().remove("line-number-active");
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    /**
     * Crea un número de línea para los laterales.
     */
    private Label createLineNumber(int rowIndex, boolean isActive) {
        Label label = new Label(LINE_NAMES[rowIndex]);
        label.getStyleClass().add("line-number");
        if (isActive) {
            label.getStyleClass().add("line-number-active");
        }
        label.setAlignment(Pos.CENTER);
        label.setMinSize(28, 28);
        label.setMaxSize(28, 28);
        label.setPrefSize(28, 28);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        return label;
    }

    /**
     * Crea una celda vacía para la matriz inicial.
     */
    private StackPane createEmptyCell(int row, int col) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMinSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMaxSize(CELL_WIDTH, CELL_HEIGHT);
        cell.getStyleClass().add("symbol-cell-empty");

        Label placeholder = new Label("?");
        placeholder.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        placeholder.setTextFill(Color.web("#3a3a6e"));
        cell.getChildren().add(placeholder);

        return cell;
    }

    /**
     * Maneja el evento de clic en el botón GIRAR.
     * Redirige según el estado actual: bonus selection, bonus free spins, o giro normal.
     */
    @FXML
    public void onSpinClick() {
        if (gameService == null) return;

        try {
            if (inBonusSelection) {
                onStopBonusClick();
            } else if (gameService.getBonusManager().isActive()) {
                executeBonusFreeSpin();
            } else {
                executeNormalSpin();
            }
        } catch (IllegalStateException e) {
            statusLabel.setText("Error: " + e.getMessage());
            showNotification("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Ejecuta un giro normal.
     */
    private void executeNormalSpin() {
        if (!gameService.canSpin()) {
            showNotification("Créditos Insuficientes",
                    "No tienes suficientes créditos para girar.",
                    Alert.AlertType.WARNING);
            return;
        }

        hasVisibleResult = false;
        resetLastPrize();
        spinButton.setDisable(true);
        statusLabel.setText("Girando...");

        new Thread(() -> {
            try {
                SpinResult result = gameService.executeSpin();
                int[] movements = result.getReelMovements();

                Platform.runLater(() -> animateSpinAndShowResult(movements, result));
            } catch (IllegalStateException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error: " + e.getMessage());
                    updateButtonStates();
                });
            }
        }).start();
    }

    /**
     * Ejecuta una tirada de bonus free spin.
     */
    private void executeBonusFreeSpin() {
        spinButton.setDisable(true);
        statusLabel.setText("Tirada de bonus...");

        new Thread(() -> {
            try {
                BonusResult result = gameService.executeBonusFreeSpin();
                int[] movements = generateRandomMovements();

                Platform.runLater(() -> animateSpinAndShowBonusResult(movements, result));
            } catch (IllegalStateException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error: " + e.getMessage());
                    updateButtonStates();
                });
            }
        }).start();
    }

    /**
     * Genera movimientos aleatorios para la animación de bonus.
     */
    private int[] generateRandomMovements() {
        int[] movements = new int[5];
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 5; i++) {
            movements[i] = random.nextInt(500) + 200;
        }
        return movements;
    }

    /**
     * Anima el giro y muestra el resultado final.
     */
    private void animateSpinAndShowResult(int[] movements, SpinResult result) {
        Symbol[][] matrix = result.getVisibleMatrix();

        animationManager.animateReels(reelsContainer, movements, matrix, () -> {
            showResultMatrix(matrix);
            highlightWinningLines(result);

            if (result.isBonusTriggered()) {
                triggerBonus();
            } else {
                updateButtonStates();
                updateBonusStatus();
            }

            updateUI();
            updateTotalWin(result.getTotalPrize());
            updateLastPrizeMessage(result);
        });
    }

    /**
     * Anima el giro de bonus y muestra el resultado.
     */
    private void animateSpinAndShowBonusResult(int[] movements, BonusResult result) {
        Symbol[][] matrix = result.getVisibleMatrix();

        animationManager.animateReels(reelsContainer, movements, matrix, () -> {
            showResultMatrix(matrix);

            if (result.isReTrigger()) {
                // Mostrar re-trigger en la UI sin popup
                statusLabel.setText("RE-TRIGGER: +10 Free Spins añadidos!");
                statusLabel.getStyleClass().removeAll("status-completed");
                statusLabel.getStyleClass().add("status-bonus");
            }

            if (gameService.getBonusManager().isCompleted()) {
                showBonusComplete();
            }

            updateUI();
            updateTotalWin(result.getPrize());
            // For bonus, show a simple message
            lastPrizeLabel.setText("BONUS: " + result.getPrize() + " créditos");
            lastPrizeLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 12px; -fx-font-weight: bold;");
        });
    }

    /**
     * Actualiza la ganancia mostrada.
     */
    private void updateTotalWin(long amount) {
        totalWinLabel.setText(String.valueOf(amount));
        if (amount > 0) {
            if (!totalWinLabel.getStyleClass().contains("info-value-win")) {
                totalWinLabel.getStyleClass().add("info-value-win");
            }
        }
    }

    /**
     * Actualiza el último premio mostrado en el encabezado con el mensaje de combinación ganadora.
     */
    private void updateLastPrizeMessage(SpinResult result) {
        if (!result.hasPrizes()) {
            lastPrizeLabel.setText("Sin premios");
            lastPrizeLabel.setStyle("-fx-text-fill: #555577; -fx-font-size: 12px;");
            return;
        }

        StringBuilder message = new StringBuilder();
        for (SpinResult.Prize prize : result.getPrizes()) {
            if (prize.isLinePrize()) {
                if (message.length() > 0) message.append(" | ");
                String symbolName = prize.getSymbol().getDisplayName();
                boolean usedWild = detectWildUsage(prize);
                String wildText = usedWild ? " (comodín)" : "";
                message.append(String.format("%s %dx%s = %d", symbolName, prize.getCount(), wildText, prize.getAmount()));
            }
        }

        if (message.length() == 0) {
            lastPrizeLabel.setText("Sin premios");
            lastPrizeLabel.setStyle("-fx-text-fill: #555577; -fx-font-size: 12px;");
        } else {
            lastPrizeLabel.setText(message.toString());
            lastPrizeLabel.setStyle("-fx-text-fill: #00ff88; -fx-font-size: 12px; -fx-font-weight: bold;");
        }
    }

    /**
     * Resetea el último premio a vacío.
     */
    private void resetLastPrize() {
        lastPrizeLabel.setText("");
    }

    /**
     * Muestra la matriz de resultado final con banderas.
     * Establece hasVisibleResult = true para que updateUI() no la sobreescriba.
     */
    private void showResultMatrix(Symbol[][] matrix) {
        hasVisibleResult = true;
        reelsContainer.getChildren().clear();
        for (int row = 0; row < 3; row++) {
            // Número de línea izquierdo
            int activeLines = gameService.getCurrentBet().getActiveLines();
            Label leftLineNum = createLineNumber(row, (row + 1) <= activeLines);
            reelsContainer.add(leftLineNum, 0, row + 1);

            // Celdas de símbolos
            for (int col = 0; col < 5; col++) {
                StackPane cell = createSymbolCell(matrix[row][col], row, col);
                reelsContainer.add(cell, col + 1, row + 1);
            }

            // Número de línea derecho
            Label rightLineNum = createLineNumber(row, (row + 1) <= activeLines);
            reelsContainer.add(rightLineNum, 6, row + 1);
        }

        configureGridConstraints();
    }

    /**
     * Crea una celda de símbolo con la bandera del país.
     */
    private StackPane createSymbolCell(Symbol symbol, int row, int col) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMinSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMaxSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("symbol-cell");

        // Renderizar bandera usando FlagRenderer
        StackPane flagNode = FlagRenderer.createFlagNode(symbol, CELL_WIDTH - 6, CELL_HEIGHT - 6);
        cell.getChildren().add(flagNode);

        return cell;
    }

    /**
     * Resalta las líneas ganadoras en la matriz (solo casillas ganadoras).
     * Usa winningRows del Prize para saber la fila exacta de cada posición ganadora.
     */
    private void highlightWinningLines(SpinResult result) {
        if (!result.hasPrizes()) return;

        for (SpinResult.Prize prize : result.getPrizes()) {
            if (!prize.isLinePrize()) continue;

            int[] winningPositions = prize.getWinningPositions();
            int[] winningRows = prize.getWinningRows();
            if (winningPositions == null || winningPositions.length == 0) continue;
            if (winningRows == null || winningRows.length == 0) continue;

            for (int i = 0; i < winningPositions.length; i++) {
                int col = winningPositions[i];
                int row = winningRows[i];
                for (javafx.scene.Node node : reelsContainer.getChildren()) {
                    Integer nodeRow = GridPane.getRowIndex(node);
                    Integer nodeCol = GridPane.getColumnIndex(node);
                    if (nodeRow != null && nodeCol != null
                            && nodeRow == row + 1 && nodeCol == col + 1) {
                        if (!node.getStyleClass().contains("symbol-cell-win")) {
                            node.getStyleClass().add("symbol-cell-win");
                        }
                    }
                }
            }
        }
    }

    /**
     * Detecta si se usaron comodines en el premio.
     * Si el count >= 3 y el símbolo tiene entrada para 2 en la paytable,
     * es probable que se hayan usado comodines.
     */
    private boolean detectWildUsage(SpinResult.Prize prize) {
        if (prize.getSymbol().isWild()) return false;
        java.util.Map<Integer, Long> paytable = PrizeCalculator.getPaytableForSymbol(prize.getSymbol());
        return prize.getCount() >= 3 && paytable.containsKey(2);
    }

    /**
     * Trigger bonus INTEGRADO en la ventana principal (sin popup).
     * Cambia el botón GIRAR a DETENER e inicia el marco luminoso.
     */
    private void triggerBonus() {
        inBonusSelection = true;

        // Cambiar botón a DETENER
        spinButton.setText("\u2B1B DETENER");
        spinButton.getStyleClass().removeAll("btn-spin", "btn-spin-bonus");
        spinButton.getStyleClass().add("btn-stop");
        spinButton.setDisable(false);

        // Mostrar mensaje
        statusLabel.setText("¡BONUS ACTIVADO! Presione DETENER");

        // Iniciar animación de marco luminoso
        startFrameAnimation();
    }

    /**
     * Inicia animación del marco luminoso sobre la matriz.
     * Recorre 15 posiciones (3 filas x 5 columnas) de forma aleatoria.
     */
    private void startFrameAnimation() {
        currentFramePosition = 0;
        java.util.Random random = new java.util.Random();

        frameAnimation = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(100), e -> {
                    clearFrameHighlight();
                    currentFramePosition = random.nextInt(15);
                    highlightFramePosition(currentFramePosition);
                }
        ));
        frameAnimation.setCycleCount(javafx.animation.Animation.INDEFINITE);
        frameAnimation.play();
    }

    /**
     * Limpia el resaltado del marco.
     */
    private void clearFrameHighlight() {
        for (javafx.scene.Node node : reelsContainer.getChildren()) {
            node.getStyleClass().remove("frame-highlight");
        }
    }

    /**
     * Resalta una posición del marco en la matriz.
     */
    private void highlightFramePosition(int position) {
        int row = position / 5;
        int col = position % 5;

        for (javafx.scene.Node node : reelsContainer.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            Integer nodeCol = GridPane.getColumnIndex(node);
            if (nodeRow != null && nodeCol != null
                    && nodeRow == row + 1 && nodeCol == col + 1) {
                node.getStyleClass().add("frame-highlight");
            }
        }
    }

    /**
     * Selecciona el símbolo en la posición del marco.
     * Si el símbolo es WILD, elige uno normal al azar.
     */
    private Symbol selectSymbolAtPosition(int position) {
        int row = position / 5;
        int col = position % 5;

        Symbol[][] matrix = gameService.getSlotMachine().getVisibleMatrix();
        Symbol selectedSymbol = matrix[row][col];

        if (selectedSymbol.isWild()) {
            Symbol[] normalSymbols = java.util.Arrays.stream(Symbol.values())
                    .filter(Symbol::isNormalSymbol)
                    .toArray(Symbol[]::new);
            selectedSymbol = normalSymbols[new java.util.Random().nextInt(normalSymbols.length)];
        }

        return selectedSymbol;
    }

    /**
     * Detiene animación y selecciona símbolo bonus.
     */
    private void onStopBonusClick() {
        if (frameAnimation != null) {
            frameAnimation.stop();
        }

        // Seleccionar símbolo en la posición del marco
        Symbol bonusSymbol = selectSymbolAtPosition(currentFramePosition);

        try {
            gameService.selectBonusSymbol(bonusSymbol);
            inBonusSelection = false;

            // Cambiar botón a GIRAR BONUS
            spinButton.setText("\uD83D\uDD34 GIRAR (BONUS)");
            spinButton.getStyleClass().removeAll("btn-stop", "btn-spin");
            spinButton.getStyleClass().add("btn-spin-bonus");
            spinButton.setDisable(false);

            statusLabel.setText("BONUS: " + bonusSymbol.getDisplayName() + " | Spins: 10");

        } catch (IllegalStateException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    /**
     * Muestra el resultado final del bonus cuando completa.
     */
    private void showBonusComplete() {
        BonusManager bonusManager = gameService.getBonusManager();
        long totalPrize = bonusManager.getTotalBonusPrize();

        // Mostrar resultado en la UI sin popup
        statusLabel.setText(String.format("BONUS COMPLETADO: %d créditos ganados", totalPrize));
        statusLabel.getStyleClass().removeAll("status-bonus");
        statusLabel.getStyleClass().add("status-completed");
    }

    // === Botones de Control ===

    @FXML
    public void onLineDownClick() {
        if (gameService == null) return;
        int current = gameService.getCurrentBet().getActiveLines();
        if (current > 1) {
            gameService.setActiveLines(current - 1);
            updateUI();
        }
    }

    @FXML
    public void onLineUpClick() {
        if (gameService == null) return;
        int current = gameService.getCurrentBet().getActiveLines();
        if (current < 5) {
            gameService.setActiveLines(current + 1);
            updateUI();
        }
    }

    @FXML
    public void onBetDownClick() {
        if (gameService == null) return;
        long current = gameService.getCurrentBet().getBetPerLine();
        long[] values = Bet.getAvailableBetValues();
        for (int i = values.length - 1; i >= 0; i--) {
            if (values[i] < current) {
                gameService.setBetPerLine(values[i]);
                updateUI();
                return;
            }
        }
    }

    @FXML
    public void onBetUpClick() {
        if (gameService == null) return;
        long current = gameService.getCurrentBet().getBetPerLine();
        long[] values = Bet.getAvailableBetValues();
        for (long value : values) {
            if (value > current) {
                gameService.setBetPerLine(value);
                updateUI();
                return;
            }
        }
    }

    @FXML
    public void onMaxBetClick() {
        if (gameService == null) return;
        long[] values = Bet.getAvailableBetValues();
        gameService.setBetPerLine(values[values.length - 1]);
        gameService.setActiveLines(5);
        updateUI();
    }

    @FXML
    public void onAddCreditsClick() {
        if (gameService == null) return;
        gameService.addCredits(10);
        updateUI();
    }

    @FXML
    public void onWithdrawClick() {
        if (gameService == null) return;
        long credits = gameService.getCredits();
        if (credits > 0) {
            gameService.withdrawCredits();
            updateUI();
        }
    }

    /**
     * Muestra una notificación al usuario.
     */
    private void showNotification(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    public GameService getGameService() {
        return gameService;
    }
}
