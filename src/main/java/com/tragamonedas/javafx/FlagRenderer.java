package com.tragamonedas.javafx;

import com.tragamonedas.model.Symbol;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Renderiza representaciones visuales de banderas del mundo.
 * Genera diseños programáticos basados en los colores de cada bandera
 * sin depender de archivos de imagen externos.
 */
public final class FlagRenderer {

    private FlagRenderer() {
        // Utility class
    }

    /**
     * Crea un StackPane que representa visualmente la bandera de un símbolo.
     * El resultado es un nodo con fondo de color de bandera y texto del código.
     *
     * @param symbol  El símbolo cuya bandera se va a renderizar
     * @param width   Ancho del nodo
     * @param height  Alto del nodo
     * @return StackPane con la representación visual de la bandera
     */
    public static StackPane createFlagNode(Symbol symbol, double width, double height) {
        StackPane container = new StackPane();
        container.setPrefSize(width, height);
        container.setMinSize(width, height);
        container.setMaxSize(width, height);
        container.setAlignment(Pos.CENTER);

        // Canvas para dibujar la bandera
        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        drawFlag(gc, symbol, width, height);

        // Solo la bandera, sin texto superpuesto
        container.getChildren().add(canvas);
        return container;
    }

    /**
     * Dibuja la bandera en el canvas según el tipo de país.
     */
    private static void drawFlag(GraphicsContext gc, Symbol symbol, double w, double h) {
        switch (symbol) {
            case SYMBOL_1 -> drawArgentina(gc, w, h);
            case SYMBOL_2 -> drawBrazil(gc, w, h);
            case SYMBOL_3 -> drawMexico(gc, w, h);
            case SYMBOL_4 -> drawSpain(gc, w, h);
            case SYMBOL_5 -> drawFrance(gc, w, h);
            case SYMBOL_6 -> drawItaly(gc, w, h);
            case SYMBOL_7 -> drawGermany(gc, w, h);
            case SYMBOL_8 -> drawUnitedKingdom(gc, w, h);
            case SYMBOL_9 -> drawUSA(gc, w, h);
            case SYMBOL_10 -> drawJapan(gc, w, h);
            case SYMBOL_11 -> drawChina(gc, w, h);
            case SYMBOL_12 -> drawAustralia(gc, w, h);
            case WILD -> drawWild(gc, w, h);
        }
    }

    // === Argentina: 3 franjas horizontales azul-celeste, blanco, azul-celeste ===
    private static void drawArgentina(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#74acdf"));
        gc.fillRect(0, 0, w, h / 3);
        gc.fillRect(0, h * 2 / 3, w, h / 3);
        gc.setFill(Color.WHITE);
        gc.fillRect(0, h / 3, w, h / 3);

        // Sol de Mayo (círculo amarillo)
        gc.setFill(Color.web("#f6b40e"));
        gc.fillOval(w / 2 - h / 6, h / 2 - h / 6, h / 3, h / 3);
        gc.setFill(Color.web("#85340a"));
        gc.fillOval(w / 2 - h / 8, h / 2 - h / 8, h / 4, h / 4);
    }

    // === Brasil: fondo verde, rombo amarillo, círculo azul ===
    private static void drawBrazil(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#009c3b"));
        gc.fillRect(0, 0, w, h);

        // Rombo amarillo
        double[] xPoints = {w / 2, w * 0.9, w / 2, w * 0.1};
        double[] yPoints = {h * 0.1, h / 2, h * 0.9, h / 2};
        gc.setFill(Color.web("#ffdf00"));
        gc.fillPolygon(xPoints, yPoints, 4);

        // Círculo azul
        gc.setFill(Color.web("#002776"));
        gc.fillOval(w / 2 - h * 0.22, h / 2 - h * 0.22, h * 0.44, h * 0.44);
    }

    // === México: verde-blanco-rojo verticales con escudo ===
    private static void drawMexico(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#006847"));
        gc.fillRect(0, 0, w / 3, h);
        gc.setFill(Color.WHITE);
        gc.fillRect(w / 3, 0, w / 3, h);
        gc.setFill(Color.web("#ce1126"));
        gc.fillRect(w * 2 / 3, 0, w / 3, h);

        // Escudo simplificado (águila) - óvalo marrón
        gc.setFill(Color.web("#6d3a1f"));
        gc.fillOval(w / 2 - h * 0.12, h / 2 - h * 0.12, h * 0.24, h * 0.24);
        gc.setFill(Color.web("#502810"));
        gc.fillOval(w / 2 - h * 0.08, h / 2 - h * 0.08, h * 0.16, h * 0.16);
    }

    // === España: rojo-amarillo-rojo horizontales ===
    private static void drawSpain(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#c60b1e"));
        gc.fillRect(0, 0, w, h);
        gc.setFill(Color.web("#ffc400"));
        gc.fillRect(0, h * 0.25, w, h * 0.5);

        // Escudo simplificado
        gc.setFill(Color.web("#c60b1e"));
        gc.fillOval(w / 2 - h * 0.08, h / 2 - h * 0.12, h * 0.16, h * 0.24);
    }

    // === Francia: azul-blanco-rojo verticales ===
    private static void drawFrance(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#002395"));
        gc.fillRect(0, 0, w / 3, h);
        gc.setFill(Color.WHITE);
        gc.fillRect(w / 3, 0, w / 3, h);
        gc.setFill(Color.web("#ed2939"));
        gc.fillRect(w * 2 / 3, 0, w / 3, h);
    }

    // === Italia: verde-blanco-rojo verticales ===
    private static void drawItaly(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#008c45"));
        gc.fillRect(0, 0, w / 3, h);
        gc.setFill(Color.WHITE);
        gc.fillRect(w / 3, 0, w / 3, h);
        gc.setFill(Color.web("#cd212a"));
        gc.fillRect(w * 2 / 3, 0, w / 3, h);
    }

    // === Alemania: negro-rojo-dorado horizontales ===
    private static void drawGermany(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, w, h / 3);
        gc.setFill(Color.web("#dd0000"));
        gc.fillRect(0, h / 3, w, h / 3);
        gc.setFill(Color.web("#ffcc00"));
        gc.fillRect(0, h * 2 / 3, w, h / 3);
    }

    // === Reino Unido: Union Jack simplificada ===
    private static void drawUnitedKingdom(GraphicsContext gc, double w, double h) {
        // Fondo azul
        gc.setFill(Color.web("#012169"));
        gc.fillRect(0, 0, w, h);

        // Diagonales blancas
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.min(w, h) * 0.08);
        gc.strokeLine(0, 0, w, h);
        gc.strokeLine(w, 0, 0, h);

        // Cruz roja central
        gc.setFill(Color.web("#c8102e"));
        gc.fillRect(w / 2 - w * 0.06, 0, w * 0.12, h);
        gc.fillRect(0, h / 2 - h * 0.06, w, h * 0.12);

        // Borde blanco cruz
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.min(w, h) * 0.02);
        gc.strokeRect(w / 2 - w * 0.07, 0, w * 0.14, h);
        gc.strokeRect(0, h / 2 - h * 0.07, w, h * 0.14);
    }

    // === Estados Unidos: barras y estrellas ===
    private static void drawUSA(GraphicsContext gc, double w, double h) {
        // 13 franjas
        double stripeHeight = h / 13;
        for (int i = 0; i < 13; i++) {
            gc.setFill(i % 2 == 0 ? Color.web("#b22234") : Color.WHITE);
            gc.fillRect(0, i * stripeHeight, w, stripeHeight);
        }

        // Cantón azul
        gc.setFill(Color.web("#3c3b6e"));
        gc.fillRect(0, 0, w * 0.4, h * 7 / 13);

        // Estrellas (representadas como puntos blancos)
        gc.setFill(Color.WHITE);
        double starSize = Math.min(w, h) * 0.04;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                double x = w * 0.03 + col * w * 0.06;
                double y = h * 0.02 + row * h * 0.1;
                gc.fillOval(x, y, starSize, starSize);
            }
        }
    }

    // === Japón: fondo blanco con sol rojo ===
    private static void drawJapan(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, w, h);
        gc.setFill(Color.web("#bc002d"));
        gc.fillOval(w / 2 - h * 0.25, h / 2 - h * 0.25, h * 0.5, h * 0.5);
    }

    // === China: fondo rojo con estrellas amarillas ===
    private static void drawChina(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#de2910"));
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.web("#ffde00"));
        // Estrella grande
        double bigStarX = w * 0.2;
        double bigStarY = h * 0.3;
        double bigStarSize = Math.min(w, h) * 0.25;
        drawStar(gc, bigStarX, bigStarY, bigStarSize);

        // Estrellas pequeñas
        double smallSize = Math.min(w, h) * 0.1;
        drawStar(gc, w * 0.4, h * 0.15, smallSize);
        drawStar(gc, w * 0.45, h * 0.3, smallSize);
        drawStar(gc, w * 0.45, h * 0.5, smallSize);
        drawStar(gc, w * 0.4, h * 0.65, smallSize);
    }

    // === Australia: azul con Union Jack y estrellas ===
    private static void drawAustralia(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#00008b"));
        gc.fillRect(0, 0, w, h);

        // Union Jack simplificada en esquina
        double uw = w * 0.35;
        double uh = h * 0.45;
        gc.setFill(Color.web("#012169"));
        gc.fillRect(0, 0, uw, uh);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(uh * 0.05);
        gc.strokeLine(0, 0, uw, uh);
        gc.strokeLine(uw, 0, 0, uh);
        gc.setFill(Color.web("#c8102e"));
        gc.fillRect(uw / 2 - uw * 0.04, 0, uw * 0.08, uh);
        gc.fillRect(0, uh / 2 - uh * 0.04, uw, uh * 0.08);

        // Estrella de Commonwealth (blanca grande abajo-derecha)
        gc.setFill(Color.WHITE);
        drawStar(gc, w * 0.7, h * 0.7, Math.min(w, h) * 0.15);
    }

    // === WILD: planeta Tierra ===
    private static void drawWild(GraphicsContext gc, double w, double h) {
        // Fondo azul oscuro (océano)
        gc.setFill(Color.web("#1a3a6e"));
        gc.fillRect(0, 0, w, h);

        // Continentes verdes (simplificados)
        gc.setFill(Color.web("#2d8b2d"));
        // América del Norte
        gc.fillOval(w * 0.1, h * 0.1, w * 0.35, h * 0.4);
        // América del Sur
        gc.fillOval(w * 0.2, h * 0.45, w * 0.25, h * 0.35);
        // Europa/África
        gc.fillOval(w * 0.5, h * 0.15, w * 0.2, h * 0.5);
        // Asia
        gc.fillOval(w * 0.65, h * 0.1, w * 0.25, h * 0.35);
        // Australia
        gc.fillOval(w * 0.7, h * 0.6, w * 0.2, h * 0.25);

        // Brillo atmosférico
        gc.setFill(Color.web("#4488ff", 0.25));
        gc.fillOval(w * 0.05, h * 0.05, w * 0.9, h * 0.9);

        // Borde azul brillante
        gc.setStroke(Color.web("#4488ff"));
        gc.setLineWidth(3);
        gc.strokeRect(1, 1, w - 2, h - 2);
    }

    /**
     * Dibuja una estrella de 5 puntas.
     */
    private static void drawStar(GraphicsContext gc, double cx, double cy, double size) {
        double[] xPoints = new double[10];
        double[] yPoints = new double[10];
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 5;
            double radius = (i % 2 == 0) ? size / 2 : size / 5;
            xPoints[i] = cx + radius * Math.cos(angle);
            yPoints[i] = cy - radius * Math.sin(angle);
        }
        gc.fillPolygon(xPoints, yPoints, 10);
    }

    /**
     * Crea la etiqueta con el código del país.
     */
    private static Label createCodeLabel(Symbol symbol, double height) {
        Label label = new Label(symbol.getShortCode());
        label.setFont(Font.font("Arial", FontWeight.BOLD, Math.max(10, height * 0.28)));
        label.setTextFill(Color.WHITE);
        label.setAlignment(Pos.CENTER);
        label.setMinWidth(30);
        return label;
    }

    /**
     * Crea una etiqueta de símbolo simple (sin canvas, solo color de fondo).
     * Usado para animaciones donde se necesita algo más ligero.
     */
    public static Label createSimpleFlagLabel(Symbol symbol, double width, double height) {
        Label label = new Label(symbol.getShortCode());
        label.setPrefSize(width, height);
        label.setMinSize(width, height);
        label.setMaxSize(width, height);
        label.setAlignment(Pos.CENTER);
        label.setFont(Font.font("Arial", FontWeight.BOLD, Math.max(10, height * 0.28)));
        label.setTextFill(Color.WHITE);

        // Estilo dinámico según colores de la bandera
        Color primary = symbol.getPrimaryColor();
        String bgColor = String.format("#%02x%02x%02x",
                (int) (primary.getRed() * 255),
                (int) (primary.getGreen() * 255),
                (int) (primary.getBlue() * 255));

        label.setStyle(String.format(
                "-fx-background-color: %s; -fx-background-radius: 6; " +
                "-fx-border-color: #ffd700; -fx-border-width: 2; -fx-border-radius: 6; " +
                "-fx-text-fill: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 3, 0, 0, 1);",
                bgColor
        ));

        return label;
    }
}
