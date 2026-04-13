package components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Map;

public class ProfileBox extends VBox {

    public ProfileBox(String title, Map<String, String> data) {
        this.getStyleClass().add("profile-box");
        this.setSpacing(15);
        this.setMaxWidth(Double.MAX_VALUE);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("profile-box-title");

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(20);

        int row = 0;
        for (Map.Entry<String, String> entry : data.entrySet()) {
            Label label = new Label(entry.getKey());
            label.getStyleClass().add("info-label");

            Label value = new Label(entry.getValue());
            value.getStyleClass().add("info-value");
            value.setWrapText(true);
            value.setMaxWidth(200);

            grid.add(label, 0, row);
            grid.add(value, 1, row);
            row++;
        }

        this.getChildren().addAll(titleLabel, grid);
    }
}
