package madina_220041162.lab6220041162;

import javafx.scene.Parent;

class Ship extends Parent {
    int type;                 // length: 3, 2, or 1
    boolean vertical = true;  // true=vertical, false=horizontal
    private int health;       // remaining segments

    Ship(int type, boolean vertical) {
        this.type = type;
        this.vertical = vertical;
        this.health = type;
    }

    void hit() { health--; }

    boolean isAlive() { return health > 0; }
}
