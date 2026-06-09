package com.tragamonedas.service;

import com.tragamonedas.model.*;

import java.util.*;

/**
 * Calcula premios según la paytable oficial.
 * Maneja tanto premios por líneas como scatter (bonus).
 *
 * Todas las líneas (estándar y combinadas) se procesan con un único algoritmo:
 * cada payline extrae Symbol[5][2] donde [col][0] y [col][1] son las dos opciones
 * por columna. Para líneas estándar ambas filas son idénticas.
 * Cada línea calcula sus premios de forma independiente (sin reclamación entre líneas).
 */
public class PrizeCalculator {

    // Paytable oficial: Símbolo → {count → multiplier}
    private static final Map<Symbol, Map<Integer, Long>> PAYTABLE = new EnumMap<>(Symbol.class);

    static {
        PAYTABLE.put(Symbol.SYMBOL_1, Map.of(3, 5L, 4, 25L, 5, 100L));
        PAYTABLE.put(Symbol.SYMBOL_2, Map.of(3, 5L, 4, 25L, 5, 100L));
        PAYTABLE.put(Symbol.SYMBOL_3, Map.of(3, 5L, 4, 25L, 5, 100L));
        PAYTABLE.put(Symbol.SYMBOL_4, Map.of(3, 5L, 4, 40L, 5, 150L));
        PAYTABLE.put(Symbol.SYMBOL_5, Map.of(3, 5L, 4, 40L, 5, 150L));
        PAYTABLE.put(Symbol.SYMBOL_6, Map.of(3, 5L, 4, 40L, 5, 150L));
        PAYTABLE.put(Symbol.SYMBOL_7, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        PAYTABLE.put(Symbol.SYMBOL_8, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        PAYTABLE.put(Symbol.SYMBOL_12, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        PAYTABLE.put(Symbol.SYMBOL_9, Map.of(2, 5L, 3, 40L, 4, 400L, 5, 2000L));
        PAYTABLE.put(Symbol.SYMBOL_11, Map.of(3, 100L, 4, 500L, 5, 2000L));
        PAYTABLE.put(Symbol.SYMBOL_10, Map.of(2, 10L, 3, 100L, 4, 1000L, 5, 10000L));
    }

    /**
     * Calcula todos los premios por líneas para una tirada.
     * Cada payline se procesa de forma independiente con el mismo algoritmo unificado.
     *
     * Post-procesamiento: Cell Claiming entre líneas.
     * Para evitar premios duplicados (la misma celda contribuyendo a múltiples líneas),
     * se aplica reclamación de celdas: los premios con mayor ganancia tienen prioridad,
     * y si dos premios comparten celdas, solo el de mayor ganancia se mantiene.
     */
    public List<SpinResult.Prize> calculateLinePrizes(Symbol[][] visibleMatrix, Bet bet) {
        // Step 1: Calculate all prizes from all lines
        List<SpinResult.Prize> allPrizes = new ArrayList<>();
        List<Payline> paylines = Payline.getAllPaylines();
        int activeLines = Math.min(bet.getActiveLines(), paylines.size());

        for (int i = 0; i < activeLines; i++) {
            Payline payline = paylines.get(i);
            Symbol[][] lineSymbols = payline.extractCombinedSymbols(visibleMatrix);
            SpinResult.Prize prize = calculateLinePrize(lineSymbols, bet.getBetPerLine(), payline.getName());
            if (prize != null) {
                // Traducir winningRows de índices relativos (0/1) a filas reales de la matriz
                int[] relativeRows = prize.getWinningRows();
                if (relativeRows != null) {
                    int[] actualRows = new int[relativeRows.length];
                    for (int j = 0; j < relativeRows.length; j++) {
                        actualRows[j] = payline.getActualMatrixRow(relativeRows[j]);
                    }
                    prize = new SpinResult.Prize(
                            prize.getSymbol(), prize.getCount(), prize.getMultiplier(),
                            prize.getAmount(), prize.getLineName(),
                            prize.getWinningPositions(), actualRows);
                }
                allPrizes.add(prize);
            }
        }

        // Step 2: Cell claiming - highest payout first, no overlapping cells
        // Sort by amount descending (highest payout gets priority)
        allPrizes.sort((a, b) -> Long.compare(b.getAmount(), a.getAmount()));

        List<SpinResult.Prize> claimedPrizes = new ArrayList<>();
        // Set of claimed cells: "row,col" strings
        java.util.Set<String> claimedCells = new HashSet<>();

        for (SpinResult.Prize prize : allPrizes) {
            int[][] cells = prize.getMatrixCells();
            if (cells.length == 0) {
                // No cells info (scatter or old format), keep it
                claimedPrizes.add(prize);
                continue;
            }

            // Check if all cells are unclaimed
            boolean allFree = true;
            for (int[] cell : cells) {
                String key = cell[0] + "," + cell[1];
                if (claimedCells.contains(key)) {
                    allFree = false;
                    break;
                }
            }

            if (allFree) {
                // Claim all cells and keep the prize
                for (int[] cell : cells) {
                    claimedCells.add(cell[0] + "," + cell[1]);
                }
                claimedPrizes.add(prize);
            }
            // If not all free, discard this prize (don't add to claimedPrizes)
        }

        return claimedPrizes;
    }

    public long calculateScatterPrize(Symbol bonusSymbol, int count, long betPerLine) {
        if (count < 2) return 0;

        Map<Integer, Long> symbolPaytable = PAYTABLE.get(bonusSymbol);
        if (symbolPaytable == null) return 0;

        Long multiplier = symbolPaytable.get(count);
        if (multiplier == null) return 0;

        return betPerLine * multiplier;
    }

    /**
     * Determina si el símbolo está disponible en una columna del array 2D.
     * Retorna el índice de fila (0 o 1) donde está el símbolo, o -1 si no está.
     */
    private int symbolAt(Symbol[][] lineSymbols, int col, Symbol symbol) {
        if (lineSymbols[col][0] == symbol) return 0;
        if (lineSymbols[col][1] == symbol) return 1;
        return -1;
    }

    /**
     * Determina si hay un WILD disponible en una columna del array 2D.
     * Retorna el índice de fila (0 o 1) donde está el WILD, o -1 si no hay.
     */
    private int wildAt(Symbol[][] lineSymbols, int col) {
        if (lineSymbols[col][0] == Symbol.WILD) return 0;
        if (lineSymbols[col][1] == Symbol.WILD) return 1;
        return -1;
    }

    /**
     * Algoritmo unificado de cálculo de premio para cualquier payline.
     * Recibe Symbol[5][2] donde [col][0] y [col][1] son las dos opciones por columna.
     *
     * Usa escaneo bidireccional desde cada referencia no-WILD (por posición de columna).
     * Para cada columna, prueba cada símbolo no-WILD disponible como referencia,
     * escanea hacia la izquierda y derecha contando cuántas columnas consecutivas
     * tienen el mismo símbolo o un WILD en cualquiera de las 2 filas.
     * Retorna el premio de la secuencia más larga encontrada.
     */
    private SpinResult.Prize calculateLinePrize(Symbol[][] lineSymbols, long betPerLine,
                                                 String lineName) {
        Symbol bestSymbol = null;
        int bestCount = 0;
        int bestWildCount = 0;
        int bestStart = -1;
        int[] bestWinningRows = null;

        // Para cada posición de columna, probar como referencia
        for (int i = 0; i < 5; i++) {
            // Determinar qué símbolo(s) no-WILD están en esta columna
            Symbol ref0 = lineSymbols[i][0];
            Symbol ref1 = lineSymbols[i][1];

            // Probar cada símbolo no-WILD en esta posición como referencia
            Symbol[] candidates = (ref0 != Symbol.WILD && ref1 != Symbol.WILD && ref0 == ref1)
                    ? new Symbol[]{ref0}
                    : (ref0 != Symbol.WILD && ref1 != Symbol.WILD)
                    ? new Symbol[]{ref0, ref1}
                    : (ref0 != Symbol.WILD)
                    ? new Symbol[]{ref0}
                    : (ref1 != Symbol.WILD)
                    ? new Symbol[]{ref1}
                    : new Symbol[0]; // Ambos son WILD, skip

            for (Symbol reference : candidates) {
                int count = 1;
                int wildCount = 0;
                int start = i;

                // Array para rastrear qué fila contribuyó en cada posición de la secuencia
                // La secuencia puede empezar más a la izquierda de i, así que usamos un buffer
                int[] tempRows = new int[5];
                int refRow = (lineSymbols[i][0] == reference) ? 0 : 1;
                // Temporal: guardamos desde la posición relativa
                // Primero construiremos la secuencia y luego asignamos

                // Escanear hacia la izquierda desde i-1
                int left = i - 1;
                while (left >= 0) {
                    int symRow = symbolAt(lineSymbols, left, reference);
                    if (symRow >= 0) {
                        count++;
                        left--;
                    } else {
                        int wRow = wildAt(lineSymbols, left);
                        if (wRow >= 0) {
                            count++;
                            wildCount++;
                            left--;
                        } else {
                            break;
                        }
                    }
                }
                start = left + 1;

                // Escanear hacia la derecha desde i+1
                int right = i + 1;
                while (right < 5) {
                    int symRow = symbolAt(lineSymbols, right, reference);
                    if (symRow >= 0) {
                        count++;
                        right++;
                    } else {
                        int wRow = wildAt(lineSymbols, right);
                        if (wRow >= 0) {
                            count++;
                            wildCount++;
                            right++;
                        } else {
                            break;
                        }
                    }
                }

                // Construir winningRows recorriendo toda la secuencia desde start
                int[] winRows = new int[count];
                int idx = 0;
                for (int col = start; col < start + count; col++) {
                    int symRow = symbolAt(lineSymbols, col, reference);
                    if (symRow >= 0) {
                        winRows[idx] = symRow;
                    } else {
                        winRows[idx] = wildAt(lineSymbols, col);
                    }
                    idx++;
                }

                // Si la secuencia es mejor que la anterior, guardarla
                if (count > bestCount) {
                    bestCount = count;
                    bestSymbol = reference;
                    bestWildCount = wildCount;
                    bestStart = start;
                    bestWinningRows = winRows;
                }
            }
        }

        // Si no se encontró secuencia válida, intentar con WILD puros desde la izquierda
        if (bestSymbol == null) {
            int wildCount = 0;
            int start = -1;
            int[] wildRows = new int[5];
            for (int col = 0; col < 5; col++) {
                int wRow = wildAt(lineSymbols, col);
                if (wRow >= 0) {
                    wildCount++;
                    if (start == -1) start = col;
                    wildRows[wildCount - 1] = wRow;
                } else {
                    break;
                }
            }
            if (wildCount >= 2) {
                bestSymbol = Symbol.WILD;
                bestCount = wildCount;
                bestWildCount = wildCount;
                bestStart = start;
                bestWinningRows = java.util.Arrays.copyOf(wildRows, wildCount);
            }
        }

        if (bestSymbol == null || bestCount < 2) return null;

        // WILD no cuenta para premios de 2
        if (bestCount == 2 && bestWildCount > 0) return null;

        // Buscar en paytable
        Map<Integer, Long> symbolPaytable = PAYTABLE.get(bestSymbol);
        if (symbolPaytable == null) return null;

        Long multiplier = symbolPaytable.get(bestCount);
        if (multiplier == null) return null;

        long prizeAmount = betPerLine * multiplier;

        // Calcular posiciones ganadoras
        int[] winningPositions = new int[bestCount];
        for (int i = 0; i < bestCount; i++) {
            winningPositions[i] = bestStart + i;
        }

        int[] finalWinningRows = bestWinningRows != null ? bestWinningRows : new int[bestCount];

        return new SpinResult.Prize(bestSymbol, bestCount, multiplier, prizeAmount, lineName, winningPositions, finalWinningRows);
    }

    public static Map<Integer, Long> getPaytableForSymbol(Symbol symbol) {
        return PAYTABLE.getOrDefault(symbol, Collections.emptyMap());
    }

    public static boolean hasPaytable(Symbol symbol) {
        return PAYTABLE.containsKey(symbol);
    }
}
