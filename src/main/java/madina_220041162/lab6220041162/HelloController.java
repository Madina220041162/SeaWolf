package madina_220041162.lab6220041162;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

public class HelloController {

    @FXML private GridPane topBoard;     // firing board (top)
    @FXML private GridPane bottomBoard;  // placement board (bottom)
    @FXML private Label orientationLabel;

    private static final int SIZE = 10;
    private boolean vertical = true;

    @FXML
    private void initialize() {
        buildBoard(topBoard, true);
        buildBoard(bottomBoard, false);
        updateOrientationLabel();
    }

    private void buildBoard(GridPane grid, boolean isTop) {
        grid.getChildren().clear();

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Pane cell = new Pane();
                cell.setPrefSize(36, 36);
                // Keep the cells neutral; the GridPane shows grid lines per FXML.
                cell.setStyle("-fx-background-color: transparent;");

                final int row = r;
                final int col = c;

                if (isTop) {
                    cell.setOnMouseClicked(e -> fireAt(row, col));
                } else {
                    cell.setOnMouseClicked(e -> placeAt(row, col));
                }

                grid.add(cell, col, row);
            }
        }
    }

    private void updateOrientationLabel() {
        if (orientationLabel != null) {
            orientationLabel.setText(
                    "Orientation: " + (vertical ? "Vertical" : "Horizontal") + " (press R to switch)"
            );
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R) {
            vertical = !vertical;
            updateOrientationLabel();
        }
    }

    // --- Handlers for clicks (stubbed; plug in your game logic as needed) ---

    private void fireAt(int row, int col) {
        System.out.println("Fire at: " + row + "," + col);
        // TODO: implement firing logic / visual feedback
    }

    private void placeAt(int row, int col) {
        System.out.println("Place at: " + row + "," + col +
                " (" + (vertical ? "Vertical" : "Horizontal") + ")");
        // TODO: implement placement validation & drawing of ship cells
    }
}
