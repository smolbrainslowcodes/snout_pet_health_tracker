package scenes;

import javafx.scene.Scene;

import java.net.URL;

public final class SceneStyles {

    private SceneStyles() {
    }

    public static void apply(Scene scene) {
        URL url = SceneStyles.class.getResource("/styles.css");
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }
}
