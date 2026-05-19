package invaders;

import invaders.singletonLevelDifficulty.SingletonLevelDifficulty;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import invaders.engine.GameEngine;
import invaders.engine.GameWindow;

import java.util.Map;

public class App extends Application {

    private GameEngine model;
    private GameWindow window;
    private static Stage stage;

    public static void main(String[] args) {
        launch(args);

    }

    @Override
    public void start(Stage primaryStage) {
        SingletonLevelDifficulty singletonLevelDifficulty = SingletonLevelDifficulty.getInstance();

        GameEngine model = new GameEngine(singletonLevelDifficulty.getEasyDifficultyConfig());
        GameWindow window = new GameWindow(model);

        window.run();

        primaryStage.setTitle("Space Invaders");
        primaryStage.setScene(window.getScene());
        primaryStage.show();

        window.run();
    }

    public static void closeApplication() {
        if (stage != null) {
            stage.close();
        }
    }
}
