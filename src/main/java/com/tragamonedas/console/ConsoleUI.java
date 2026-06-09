package com.tragamonedas.console;

import com.tragamonedas.model.*;
import com.tragamonedas.service.BonusManager;
import com.tragamonedas.service.GameService;
import com.tragamonedas.service.PrizeCalculator;
import com.tragamonedas.service.SlotMachine;

import java.util.*;

/**
 * Interfaz de línea de comandos para el juego de tragamonedas.
 * Fase 1: Motor de juego en consola.
 */
public class ConsoleUI {
    private final GameService gameService;
    private final Scanner scanner;

    public ConsoleUI(GameService gameService) {
        this.gameService = gameService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== SLOT MACHINE V2 ===");
        System.out.println("Motor de juego en consola");
        System.out.println("=======================");

        while (true) {
            showMenu();
            int option = readOption();

            switch (option) {
                case 1:
                    executeSpin();
                    break;
                case 2:
                    configureBet();
                    break;
                case 3:
                    showCredits();
                    break;
                case 4:
                    showPaytable();
                    break;
                case 0:
                    System.out.println("Gracias por jugar!");
                    return;
                default:
                    System.out.println("Opcion no valida");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("Creditos: " + gameService.getCredits());
        System.out.println("Apuesta actual: " + gameService.getCurrentBet().getTotalBet());

        if (gameService.getBonusManager().isActive()) {
            System.out.println("¡BONUS ACTIVO!");
            System.out.println("Simbolo bonus: " + gameService.getBonusManager().getBonusSymbol());
            System.out.println("Tiradas restantes: " + gameService.getBonusManager().getRemainingFreeSpins());
            System.out.println("Premio bonus: " + gameService.getBonusManager().getTotalBonusPrize());
        }

        System.out.println("\n1. Girar");
        System.out.println("2. Configurar apuesta");
        System.out.println("3. Ver creditos");
        System.out.println("4. Ver paytable");
        System.out.println("0. Salir");
        System.out.print("Seleccione opcion: ");
    }

    private void executeSpin() {
        try {
            if (gameService.getBonusManager().isActive()) {
                executeBonusFreeSpin();
            } else {
                executeNormalSpin();
            }
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void executeNormalSpin() {
        if (!gameService.canSpin()) {
            System.out.println("Creditos insuficientes o bonus activo");
            return;
        }

        System.out.println("\n--- GIRANDO ---");
        SpinResult result = gameService.executeSpin();

        printVisibleMatrix(result.getVisibleMatrix());

        if (result.hasPrizes()) {
            System.out.println("\n¡PREMIOS!");
            for (SpinResult.Prize prize : result.getPrizes()) {
                System.out.printf("%s: %d x %d = %d%n",
                        prize.getLineName(), prize.getCount(),
                        prize.getMultiplier(), prize.getAmount());
            }
            System.out.println("Total: " + result.getTotalPrize());
        } else {
            System.out.println("\nSin premios");
        }

        if (result.isBonusTriggered()) {
            System.out.println("\n¡¡¡BONUS ACTIVADO!!! (3+ WILD)");
            handleBonusSelection();
        }

        System.out.println("Creditos: " + gameService.getCredits());
    }

    private void executeBonusFreeSpin() {
        System.out.println("\n--- TIRADA DE BONUS ---");
        System.out.println("Simbolo: " + gameService.getBonusManager().getBonusSymbol());
        System.out.println("Tiradas restantes: " + gameService.getBonusManager().getRemainingFreeSpins());

        BonusResult result = gameService.executeBonusFreeSpin();

        printVisibleMatrix(result.getVisibleMatrix());

        System.out.println("\nSimbolos bonus: " + result.getBonusSymbolCount());
        if (result.hasPrize()) {
            System.out.println("Premio: " + result.getPrize());
        }

        if (result.isReTrigger()) {
            System.out.println("¡¡¡RE-TRIGGER!!! (+10 Free Spins)");
        }

        System.out.println("Premio total bonus: " + gameService.getBonusManager().getTotalBonusPrize());
    }

    private void handleBonusSelection() {
        System.out.println("\n--- SELECCION DE SIMBOLO BONUS ---");
        System.out.println("El marco se mueve aleatoriamente...");
        System.out.println("Presione ENTER para detener...");

        scanner.nextLine();

        Symbol bonusSymbol = selectRandomBonusSymbol();
        gameService.selectBonusSymbol(bonusSymbol);

        System.out.println("Simbolo bonus seleccionado: " + bonusSymbol);
        System.out.println("Comienzan 10 Free Spins!");
    }

    private Symbol selectRandomBonusSymbol() {
        Symbol[] normalSymbols = Arrays.stream(Symbol.values())
                .filter(Symbol::isNormalSymbol)
                .toArray(Symbol[]::new);
        return normalSymbols[new Random().nextInt(normalSymbols.length)];
    }

    private void configureBet() {
        System.out.println("\n--- CONFIGURAR APUESTA ---");
        System.out.println("Apuesta por linea:");
        long[] betValues = Bet.getAvailableBetValues();
        for (int i = 0; i < betValues.length; i++) {
            System.out.printf("%d. %d creditos%n", i + 1, betValues[i]);
        }
        System.out.print("Seleccione: ");

        int betOption = readOption() - 1;
        if (betOption >= 0 && betOption < betValues.length) {
            gameService.setBetPerLine(betValues[betOption]);
        }

        System.out.println("\nLineas activas:");
        int[] lineOptions = Bet.getAvailableActiveLines();
        for (int i = 0; i < lineOptions.length; i++) {
            System.out.printf("%d. %d lineas%n", i + 1, lineOptions[i]);
        }
        System.out.print("Seleccione: ");

        int lineOption = readOption() - 1;
        if (lineOption >= 0 && lineOption < lineOptions.length) {
            gameService.setActiveLines(lineOptions[lineOption]);
        }

        System.out.println("Apuesta total: " + gameService.getCurrentBet().getTotalBet());
    }

    private void showCredits() {
        System.out.println("\n--- CREDITOS ---");
        System.out.println("Creditos disponibles: " + gameService.getCredits());
    }

    private void showPaytable() {
        System.out.println("\n--- PAYTABLE ---");
        System.out.println("Simbolo | 2x    | 3x    | 4x     | 5x");
        System.out.println("--------|-------|-------|--------|--------");

        Symbol[] symbols = {Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3,
                Symbol.SYMBOL_4, Symbol.SYMBOL_5, Symbol.SYMBOL_6,
                Symbol.SYMBOL_7, Symbol.SYMBOL_8, Symbol.SYMBOL_9,
                Symbol.SYMBOL_10, Symbol.SYMBOL_11, Symbol.SYMBOL_12};

        for (Symbol symbol : symbols) {
            Map<Integer, Long> paytable = PrizeCalculator.getPaytableForSymbol(symbol);
            System.out.printf("%7s | %5s | %5s | %6s | %5s%n",
                    symbol.getDisplayName(),
                    paytable.getOrDefault(2, 0L),
                    paytable.getOrDefault(3, 0L),
                    paytable.getOrDefault(4, 0L),
                    paytable.getOrDefault(5, 0L));
        }
    }

    private void printVisibleMatrix(Symbol[][] matrix) {
        System.out.println("\nMatriz visible:");
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                System.out.printf("%-10s", matrix[row][col].getDisplayName());
            }
            System.out.println();
        }
    }

    private int readOption() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void main(String[] args) {
        BonusManager bonusManager = new BonusManager();
        PrizeCalculator prizeCalculator = new PrizeCalculator();
        SlotMachine slotMachine = new SlotMachine(prizeCalculator, bonusManager);
        GameService gameService = new GameService(slotMachine, bonusManager, 1000);

        ConsoleUI ui = new ConsoleUI(gameService);
        ui.start();
    }
}
