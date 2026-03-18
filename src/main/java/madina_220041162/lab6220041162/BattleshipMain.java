package madina_220041162.lab6220041162;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Random;

public class BattleshipMain extends Application {

    // Profiles
    private static final String PLAYER_IMG =
            "C:\\Users\\MADINA Akbari\\Desktop\\M3- Important\\photos.vedios\\ALL.PIC\\1000091961.jpg";
    private static final String ENEMY_IMG  =
            "C:\\Users\\MADINA Akbari\\Desktop\\M3- Important\\photos.vedios\\ALL.PIC\\1000091217.jpg"; // ALI
    private static final String PLAYER_NAME = "MADINA";
    private static final String ENEMY_NAME  = "ALI";

    private boolean running = false;
    private Board enemyBoard, playerBoard;

    // Player must place 3 ships: 3, 2, 1
    private final Ship[] shipsToPlace = { new Ship(3, true), new Ship(2, true), new Ship(1, true) };
    private int shipIndex = 0;

    private boolean enemyTurn = false;
    private final Random random = new Random();

    // Orientation
    private boolean placeVertical = true;
    private final Text orientationText = new Text();

    // Roots & UI
    private BorderPane root;
    private StackPane layeredRoot;
    private Text countdownText;

    private Text title, subtitle;
    private Text controlsTitle, help;
    private VBox rightPanel;
    private Label turnBanner;

    // Theme toggle (top-right)
    private ToggleButton themeToggle;
    private boolean darkMode = true;

    // Global match timer (top-left): player must win before timeout.
    private static final int MATCH_SECONDS = 30;
    private StackPane matchTimerBadge;
    private Label matchTimerLabel;
    private Timeline matchTimerTL;

    private Parent createContent() {
        root = new BorderPane();
        root.setPrefSize(1200, 650);

        // ===== Background =====
        root.setStyle(
            "-fx-background-color: " +
                "radial-gradient(center 30% 20%, radius 80%, #244a73 0%, #11253f 40%, #07111e 100%);"
        );

        // ===== Title (centered) =====
        title = new Text("SeaWolf");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 48));
        title.setEffect(new DropShadow(30, Color.color(0,0,0,0.9)));

        subtitle = new Text("Battleship fury — no mercy");
        subtitle.setFont(Font.font("Verdana", 16));
        subtitle.setEffect(new DropShadow(10, Color.color(0,0,0,0.8)));

        // Turn banner under subtitle
        turnBanner = new Label("PLACE YOUR SHIPS");
        turnBanner.setPadding(new Insets(6, 14, 6, 14));
        turnBanner.setStyle("-fx-background-radius: 8;");
        turnBanner.setFont(Font.font("Verdana", FontWeight.BOLD, 14));

        VBox titleColumn = new VBox(2, title, subtitle, turnBanner);
        titleColumn.setAlignment(Pos.CENTER);
        StackPane topStack = new StackPane(titleColumn);
        topStack.setPadding(new Insets(10, 12, 4, 12));
        root.setTop(topStack);

        // ===== Controls (slim) =====
        orientationText.setText(currentOrientationLabel());
        orientationText.setFont(Font.font(13));

        controlsTitle = new Text("CONTROLS");
        controlsTitle.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 14));

        help = new Text(
                "How to play:\n" +
                        "• Place 3 ships on the left board: sizes 3, 2, 1\n" +
                        "• Press R to toggle orientation (Vertical/Horizontal)\n" +
                        "• Click left board to place a ship\n" +
                "• Click right board to fire once the game starts\n" +
                "• Win in 30 seconds or you lose"
        );
        help.setFont(Font.font(12));
        help.setWrappingWidth(300);

        rightPanel = new VBox(8, controlsTitle, orientationText, help);
        rightPanel.setAlignment(Pos.TOP_LEFT);
        rightPanel.setPadding(new Insets(14));
        rightPanel.setMaxWidth(320);
        BorderPane.setMargin(rightPanel, new Insets(10, 16, 16, 0));
        root.setRight(rightPanel);

        // ===== Boards + profiles (profiles under boards) =====
        VBox myBadge    = smallProfile(PLAYER_IMG, PLAYER_NAME);
        VBox enemyBadge = smallProfile(ENEMY_IMG, ENEMY_NAME);

        // Player board (placement only)
        playerBoard = new Board(false, event -> {
            if (running) return;
            if (shipIndex >= shipsToPlace.length) return;

            Board.Cell cell = (Board.Cell) event.getSource();
            Ship ship = shipsToPlace[shipIndex];
            ship.vertical = placeVertical;

            if (playerBoard.placeShip(ship, cell.x, cell.y)) {
                shipIndex++;
                if (shipIndex == shipsToPlace.length) {
                    playerBoard.setMouseTransparent(true);
                    enemyBoard.setMouseTransparent(false);
                    showCountdown(this::startGame);
                }
            }
        });

        // Enemy board (firing during play by YOU)
        enemyBoard = new Board(true, event -> {
            if (!running) return;

            Board.Cell cell = (Board.Cell) event.getSource();
            if (cell.wasShot) return;

            boolean hit = cell.shoot();
            enemyTurn = !hit; // miss -> enemy AI gets a turn

            if (enemyBoard.ships == 0) {
                stopMatchTimer(); // you already won
                showEndDialog("YOU WIN!");
                return;
            }

            updateTurnBanner();

            if (enemyTurn) {
                // enemy AI takes one shot (or chain with short pauses on hits)
                enemyBoard.setMouseTransparent(true);
                enemyStep();
            }
        });

        // board sizing & shadow
        playerBoard.setScaleX(0.92); playerBoard.setScaleY(0.92);
        enemyBoard.setScaleX(0.92);  enemyBoard.setScaleY(0.92);
        String boardShadow =
            "-fx-background-color: rgba(5,15,30,0.45);" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,195,255,0.45), 22, 0.2, 0, 0);";
        playerBoard.setStyle(boardShadow);
        enemyBoard.setStyle(boardShadow);

        enemyBoard.setMouseTransparent(true); // disabled until game starts

        VBox leftCol  = new VBox(8, playerBoard, myBadge);
        VBox rightCol = new VBox(8, enemyBoard, enemyBadge);
        leftCol.setAlignment(Pos.TOP_CENTER);
        rightCol.setAlignment(Pos.TOP_CENTER);

        HBox boardsRow = new HBox(40, leftCol, rightCol);
        boardsRow.setAlignment(Pos.CENTER);
        boardsRow.setPadding(new Insets(6, 10, 10, 16));
        root.setCenter(boardsRow);

        // ===== Overlay: countdown + theme toggle + GLOBAL enemy timer =====
        layeredRoot = new StackPane(root);

        // Countdown overlay
        countdownText = new Text();
        countdownText.setFont(Font.font("Verdana", FontWeight.BOLD, 120));
        countdownText.setOpacity(0);
        countdownText.setMouseTransparent(true);
        StackPane.setAlignment(countdownText, Pos.CENTER);
        layeredRoot.getChildren().add(countdownText);

        // Theme toggle (floats top-right)
        themeToggle = new ToggleButton("Light Mode");
        themeToggle.setOnAction(e -> {
            darkMode = !darkMode;
            themeToggle.setText(darkMode ? "Light Mode" : "Dark Mode");
            applyTheme();
        });
        StackPane.setAlignment(themeToggle, Pos.TOP_RIGHT);
        StackPane.setMargin(themeToggle, new Insets(10, 16, 0, 0));
        layeredRoot.getChildren().add(themeToggle);

        // Match timer badge (top-left) mm:ss
        matchTimerLabel = new Label("");
        matchTimerLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        matchTimerLabel.setTextFill(Color.WHITE);
        matchTimerBadge = new StackPane(matchTimerLabel);
        matchTimerBadge.setPrefSize(76, 40);
        matchTimerBadge.setMinSize(76, 40);
        matchTimerBadge.setMaxSize(76, 40);
        matchTimerBadge.setStyle(
            "-fx-background-radius: 100;" +
                "-fx-background-color: linear-gradient(to right, rgba(0,170,255,0.85), rgba(0,85,170,0.85));" +
                "-fx-border-color: rgba(255,255,255,0.8);" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 100;"
        );
        matchTimerBadge.setVisible(false);
        StackPane.setAlignment(matchTimerBadge, Pos.TOP_LEFT);
        StackPane.setMargin(matchTimerBadge, new Insets(12, 0, 0, 16));
        layeredRoot.getChildren().add(matchTimerBadge);

        applyTheme();
        updateTurnBanner();

        return layeredRoot;
    }

    /** small round profile with bold name and guaranteed circular crop */
    private VBox smallProfile(String path, String name) {
        Image img;
        try { img = new Image(new File(path).toURI().toString()); }
        catch (Exception e) { img = null; }
        ImageView iv = new ImageView();
        if (img != null) iv.setImage(img);
        iv.setFitWidth(76);
        iv.setFitHeight(76);
        iv.setPreserveRatio(false);           // fill square region
        iv.setClip(new Circle(38, 38, 38));   // perfect circle

        StackPane avatar = new StackPane(iv);
        avatar.setPrefSize(76, 76);
        avatar.setStyle("-fx-background-color: rgba(0,0,0,0.35); -fx-background-radius: 40;");

        Label label = new Label(name);
        label.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        label.setTextFill(Color.WHITE);

        StackPane pill = new StackPane();
        pill.setStyle("-fx-background-color: rgba(0,0,0,0.35); -fx-background-radius: 40;");
        pill.setPadding(new Insets(10, 28, 10, 28));

        VBox badge = new VBox(6, avatar, label);
        badge.setAlignment(Pos.CENTER);
        pill.getChildren().add(badge);

        VBox box = new VBox(pill);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** apply dark/light theme */
    private void applyTheme() {
        if (darkMode) {
            title.setFill(Color.WHITE);
            subtitle.setFill(Color.WHITE);
            controlsTitle.setFill(Color.WHITE);
            orientationText.setFill(Color.WHITE);
            help.setFill(Color.WHITE);
            rightPanel.setStyle(
                    "-fx-background-color: rgba(0,0,0,0.45);" +
                            "-fx-background-radius: 10;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0.3, 0, 8);"
            );
            turnBanner.setTextFill(Color.WHITE);
            turnBanner.setStyle("-fx-background-color: rgba(255,128,0,0.85); -fx-background-radius: 8;");
                matchTimerBadge.setStyle(
                    "-fx-background-radius: 100;" +
                        "-fx-background-color: linear-gradient(to right, rgba(0,170,255,0.85), rgba(0,85,170,0.85));" +
                        "-fx-border-color: rgba(255,255,255,0.8);" +
                        "-fx-border-width: 1.2;" +
                        "-fx-border-radius: 100;"
                );
        } else {
            Color darkText = Color.web("#111");
            title.setFill(darkText);
            subtitle.setFill(darkText);
            controlsTitle.setFill(darkText);
            orientationText.setFill(darkText);
            help.setFill(darkText);
            rightPanel.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.85);" +
                            "-fx-background-radius: 10;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 14, 0.2, 0, 6);"
            );
            turnBanner.setTextFill(darkText);
            turnBanner.setStyle("-fx-background-color: rgba(255,200,0,0.95); -fx-background-radius: 8;");
            matchTimerBadge.setStyle(
                    "-fx-background-radius: 100;" +
                            "-fx-background-color: linear-gradient(to right, rgba(0,130,205,0.9), rgba(0,60,120,0.9));" +
                            "-fx-border-color: rgba(0,0,0,0.6);" +
                            "-fx-border-width: 1.2;" +
                            "-fx-border-radius: 100;"
            );
        }
    }

    private void updateTurnBanner() {
        if (!running) { turnBanner.setText("PLACE YOUR SHIPS"); return; }
        turnBanner.setText(enemyTurn ? "ENEMY'S TURN" : "YOUR TURN");
    }

    // ===== Enemy AI (no timer logic here; timer is GLOBAL) =====
    private void enemyStep() {
        if (!enemyTurn || !running) {
            enemyBoard.setMouseTransparent(false);
            return;
        }

        int x = random.nextInt(10), y = random.nextInt(10);
        Board.Cell cell = playerBoard.getCell(x, y);
        if (cell.wasShot) { enemyStep(); return; } // pick a fresh cell quickly

        boolean keepsTurn = cell.shoot(); // hit => keep shooting after a short pause
        if (playerBoard.ships == 0) {
            stopMatchTimer();
            showEndDialog("YOU LOSE!");
            return;
        }

        enemyTurn = keepsTurn;
        updateTurnBanner();

        if (enemyTurn) {
            // chain next shot with a tiny delay
            new Timeline(new KeyFrame(Duration.millis(350), e -> enemyStep())).play();
        } else {
            enemyBoard.setMouseTransparent(false);
        }
    }

    // ===== Match timer (from START until player wins or timer expires) =====
    private void startMatchTimer() {
        stopMatchTimer();
        matchTimerBadge.setVisible(true);
        matchTimerTL = new Timeline();
        for (int i = 0; i <= MATCH_SECONDS; i++) {
            int remaining = MATCH_SECONDS - i;
            matchTimerTL.getKeyFrames().add(new KeyFrame(
                    Duration.seconds(i),
                    e -> matchTimerLabel.setText(formatSeconds(remaining))
            ));
        }
        matchTimerTL.setOnFinished(e -> {
            if (running && enemyBoard.ships > 0) {
                showEndDialog("YOU LOSE! Time is up.");
            }
        });
        matchTimerTL.playFromStart();
    }

    private void stopMatchTimer() {
        if (matchTimerTL != null) matchTimerTL.stop();
        matchTimerBadge.setVisible(false);
    }

    private String formatSeconds(int s) {
        int m = s / 60, sec = s % 60;
        return String.format("%d:%02d", m, sec);
    }

    // ===== Countdown 3-2-1-START before the game begins =====
    private void showCountdown(Runnable onFinished) {
        if (running) return;

        String[] steps = {"3", "2", "1", "START!"};
        Timeline timeline = new Timeline();
        Duration step = Duration.seconds(0.9);

        for (int i = 0; i < steps.length; i++) {
            final int idx = i;
            KeyFrame kfIn = new KeyFrame(step.multiply(i), e -> {
                countdownText.setText(steps[idx]);
                countdownText.setScaleX(1); countdownText.setScaleY(1);
                countdownText.setOpacity(0);
            });
            KeyFrame kfFadeIn = new KeyFrame(step.multiply(i).add(Duration.seconds(0.1)),
                    new KeyValue(countdownText.opacityProperty(), 1));
            KeyFrame kfZoom = new KeyFrame(step.multiply(i).add(Duration.seconds(0.7)),
                    new KeyValue(countdownText.scaleXProperty(), 1.2),
                    new KeyValue(countdownText.scaleYProperty(), 1.2));
            KeyFrame kfFadeOut = new KeyFrame(step.multiply(i + 1),
                    new KeyValue(countdownText.opacityProperty(), 0));
            timeline.getKeyFrames().addAll(kfIn, kfFadeIn, kfZoom, kfFadeOut);
        }
        timeline.setOnFinished(e -> {
            layeredRoot.getChildren().remove(countdownText);
            onFinished.run();            // -> startGame()
            updateTurnBanner();
        });
        timeline.play();
    }

    private void startGame() {
        // enemy places 3,2,1
        Ship[] enemyShips = { new Ship(3, true), new Ship(2, true), new Ship(1, true) };
        for (Ship ship : enemyShips) {
            while (true) {
                int x = random.nextInt(10), y = random.nextInt(10);
                ship.vertical = Math.random() < 0.5;
                if (enemyBoard.placeShip(ship, x, y)) break;
            }
        }
        running = true;
        enemyTurn = false; // player shoots first
        playerBoard.setMouseTransparent(true);
        enemyBoard.setMouseTransparent(false);
        updateTurnBanner();

        // Start 30-second timer right after START.
        startMatchTimer();
    }

    private void showEndDialog(String message) {
        running = false;
        stopMatchTimer();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        System.exit(0);
    }

    private String currentOrientationLabel() {
        return "Orientation: " + (placeVertical ? "Horizontal" : "Vertical") + " (press R to switch)";
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(createContent());
        scene.setOnKeyPressed(e -> {
            if (!running && e.getCode() == KeyCode.R) {
                placeVertical = !placeVertical;
                orientationText.setText(currentOrientationLabel());
            }
        });
        stage.setTitle("Battleship - SeaWolf");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}

