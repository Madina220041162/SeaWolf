package madina_220041162.lab6220041162;

import javafx.scene.Scene;

public class ThemeManager {

    private static boolean darkMode = false;

    public static void toggleTheme(Scene scene) {
        if (darkMode) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    ThemeManager.class.getResource("light.css").toExternalForm()
            );
        } else {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(
                    ThemeManager.class.getResource("dark.css").toExternalForm()
            );
        }
        darkMode = !darkMode;
    }
}

