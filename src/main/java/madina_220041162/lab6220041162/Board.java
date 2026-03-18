package madina_220041162.lab6220041162;

import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.scene.Parent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;

class Board extends Parent {
    private final VBox rows = new VBox();
    private final boolean enemy;

    // We play with 3 ships total (sizes 3,2,1)
    int ships = 3;

    Board(boolean enemy, EventHandler<? super MouseEvent> clickHandler) {
        this.enemy = enemy;

        for (int y = 0; y < 10; y++) {
            HBox row = new HBox();
            for (int x = 0; x < 10; x++) {
                Cell cell = new Cell(x, y, this);
                cell.setOnMouseClicked(clickHandler);
                row.getChildren().add(cell);
            }
            rows.getChildren().add(row);
        }
        getChildren().add(rows);
    }

    /** Place ship with its head at (x,y). Vertical -> down, Horizontal -> right. */
    boolean placeShip(Ship ship, int x, int y) {
        if (!canPlaceShip(ship, x, y)) return false;

        for (int i = 0; i < ship.type; i++) {
            int dx = ship.vertical ? 0 : i;
            int dy = ship.vertical ? i : 0;

            Cell cell = getCell(x + dx, y + dy);
            cell.ship = ship;

            if (!enemy) {
                // show player's ships
                cell.setFill(Color.web("#2f577d"));
                cell.setStroke(Color.web("#5df0ff"));
            }
        }
        return true;
    }

    Cell getCell(int x, int y) {
        return (Cell) ((HBox) rows.getChildren().get(y)).getChildren().get(x);
    }

    /** Check bounds + no overlap + no orthogonal touching. */
    private boolean canPlaceShip(Ship ship, int x, int y) {
        for (int i = 0; i < ship.type; i++) {
            int dx = ship.vertical ? 0 : i;
            int dy = ship.vertical ? i : 0;
            int nx = x + dx, ny = y + dy;

            if (!isValidPoint(nx, ny)) return false;

            Cell cell = getCell(nx, ny);
            if (cell.ship != null) return false;

            for (Cell n : getNeighbors(nx, ny)) {
                if (n.ship != null) return false;
            }
        }
        return true;
    }

    private List<Cell> getNeighbors(int x, int y) {
        Point2D[] around = new Point2D[] {
                new Point2D(x - 1, y),
                new Point2D(x + 1, y),
                new Point2D(x, y - 1),
                new Point2D(x, y + 1)
        };
        List<Cell> result = new ArrayList<>();
        for (Point2D p : around) {
            if (isValidPoint(p)) {
                result.add(getCell((int) p.getX(), (int) p.getY()));
            }
        }
        return result;
    }

    private boolean isValidPoint(Point2D p) { return isValidPoint(p.getX(), p.getY()); }
    private boolean isValidPoint(double x, double y) { return x >= 0 && x < 10 && y >= 0 && y < 10; }

    /** One grid cell. */
    class Cell extends Rectangle {
        final int x, y;
        Ship ship = null;
        boolean wasShot = false;
        private final Board board;

        Cell(int x, int y, Board board) {
            super(30, 30);
            this.x = x;
            this.y = y;
            this.board = board;

            setArcWidth(8);
            setArcHeight(8);
            setFill(Color.web("#0f1f36"));
            setStroke(Color.web("#2a4f77"));
        }

        /** Returns true if hit; colors: RED hit, BLACK miss; decrements ships when a ship sinks. */
        boolean shoot() {
            if (wasShot) return false;
            wasShot = true;

            if (ship != null) {
                ship.hit();
                setFill(Color.web("#ff4b3e"));
                setStroke(Color.web("#ffd166"));
                if (!ship.isAlive()) {
                    board.ships--;
                }
                return true;
            } else {
                setFill(Color.web("#14324f"));
                setStroke(Color.web("#4aa3d8"));
                return false;
            }
        }
    }
}



