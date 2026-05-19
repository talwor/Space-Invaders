/**
 * The GameWindow class represents the main game window for an Invaders game.
 * It handles rendering and updating game entities and provides a graphical user
 * interface for displaying game information.
 */
package invaders.engine;

import invaders.entities.EntityView;
import invaders.entities.EntityViewImpl;
import invaders.entities.SpaceBackground;
import invaders.rendering.Renderable;
import invaders.singletonLevelDifficulty.SingletonLevelDifficulty;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GameWindow {
    private final int width;
    private final int height;
    private Scene scene;
    private static Pane pane;
    private static GameEngine model;
    private static List<EntityView> entityViews = new ArrayList<EntityView>();
    private Renderable background;
    private double xViewportOffset = 0.0;
    private double yViewportOffset = 0.0;
    private Text timer;
    private Text score;

    /**
     * SingletonLevelDifficulty instance for managing game difficulty levels.
     */
    SingletonLevelDifficulty singletonLevelDifficulty = SingletonLevelDifficulty.getInstance();

    /**
     * Constructs a GameWindow with the given GameEngine model.
     *
     * @param model The GameEngine instance to associate with this GameWindow.
     */
    public GameWindow(GameEngine model) {
        this.model = model;
        this.width = model.getGameWidth();
        this.height = model.getGameHeight();

        pane = new Pane();
        scene = new Scene(pane, width, height);
        this.background = new SpaceBackground(model, pane);

        KeyboardInputHandler keyboardInputHandler = new KeyboardInputHandler(this.model);

        scene.setOnKeyPressed(keyboardInputHandler::handlePressed);
        scene.setOnKeyReleased(keyboardInputHandler::handleReleased);

        timer = new Text("Time: 0");
        timer.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: red;");
        pane.getChildren().add(timer);

        score = new Text("Score: 0");
        score.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: pink;");
        pane.getChildren().add(score);
    }

    /**
     * Starts the game loop and continuously updates the game state.
     */
    public void run() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(17), t -> this.draw()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Updates the game state, including rendering game entities, time, and score.
     */
    private void draw() {
        model.update();
        setGameEngine(model);
        displayTime();
        displayScore();

        List<Renderable> renderables = model.getRenderables();
        for (Renderable entity : renderables) {
            boolean notFound = true;
            for (EntityView view : entityViews) {
                if (view.matchesEntity(entity)) {
                    notFound = false;
                    view.update(xViewportOffset, yViewportOffset);
                    break;
                }
            }
            if (notFound) {
                EntityView entityView = new EntityViewImpl(entity);
                entityViews.add(entityView);
                pane.getChildren().add(entityView.getNode());
            }
        }

        for (Renderable entity : renderables) {
            if (!entity.isAlive()) {
                for (EntityView entityView : entityViews) {
                    if (entityView.matchesEntity(entity)) {
                        entityView.markForDelete();
                    }
                }
            }
        }

        for (EntityView entityView : entityViews) {
            if (entityView.isMarkedForDelete()) {
                pane.getChildren().remove(entityView.getNode());
            }
        }

        model.getGameObjects().removeAll(model.getPendingToRemoveGameObject());
        model.getGameObjects().addAll(model.getPendingToAddGameObject());
        model.getRenderables().removeAll(model.getPendingToRemoveRenderable());
        model.getRenderables().addAll(model.getPendingToAddRenderable());

        model.getPendingToAddGameObject().clear();
        model.getPendingToRemoveGameObject().clear();
        model.getPendingToAddRenderable().clear();
        model.getPendingToRemoveRenderable().clear();

        entityViews.removeIf(EntityView::isMarkedForDelete);
    }

    /**
     * Gets the JavaFX Scene associated with this GameWindow.
     *
     * @return The JavaFX Scene for rendering the game.
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * Displays the current game time on the user interface.
     */
    private void displayTime() {
        int timeInSeconds = model.getTime() / 120; // Divide by 120 for each second because of 120FPS
        int minutes = timeInSeconds / 60;
        int seconds = timeInSeconds % 60;
        String formattedTime = String.format("Time: %02d:%02d", minutes, seconds);
        timer.setText(formattedTime);
        timer.setX(width - 100);
        timer.setY(height - (height - 50));
    }

    /**
     * Displays the current game score on the user interface.
     */
    private void displayScore() {
        int scoreToDisplay = model.getScore();
        String formattedScore = String.format("Score: " + scoreToDisplay);
        score.setText(formattedScore);
        score.setX(width - 80);
        score.setY(height - (height - 100));
    }

    /**
     * Sets the associated GameEngine for this GameWindow.
     *
     * @param model The GameEngine to set as the model for this window.
     */
    public void setGameEngine(GameEngine model) {
        this.model = model;
    }

    /**
     * Resets the GameWindow by removing existing sprites.
     */
    public static void resetGameWindow() {
        System.out.println("yerr");
        pane.getChildren().removeAll(entityViews.stream().map(EntityView::getNode).collect(Collectors.toList()));
        entityViews.removeIf(EntityView::isMarkedForDelete);
    }

    /**
     * Resets the window for undoing actions by marking entities for deletion.
     */
    public static void resetWindowForUndo() {
        for (EntityView entityView : entityViews) {
            entityView.markForDelete();
        }

        for (EntityView entityView : entityViews) {
            if (entityView.isMarkedForDelete()) {
                pane.getChildren().remove(entityView.getNode());
            }
        }
    }

    /**
     * Repopulates the screen with EntityViews of Renderable objects.
     */
    public static void repopulateScreen() {
        List<Renderable> renderables = model.getRenderables();
        for (Renderable entity : renderables) {
            EntityView entityView = new EntityViewImpl(entity);
            entityViews.add(entityView);
            pane.getChildren().add(entityView.getNode());
        }
    }
}
