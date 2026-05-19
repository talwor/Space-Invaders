package invaders.mementoUndo;

import invaders.entities.Player;
import invaders.gameobject.GameObject;
import invaders.observer.Observer;
import invaders.observer.ScoreObserver;
import invaders.observer.TimeObserver;
import invaders.rendering.Renderable;

import java.util.ArrayList;
import java.util.List;

public class Memento {
    private List<GameObject> gameObjects; // A list of game objects that gets updated each frame
    private List<GameObject> pendingToAddGameObject;
    private List<GameObject> pendingToRemoveGameObject;

    private List<Renderable> pendingToAddRenderable;
    private List<Renderable> pendingToRemoveRenderable;

    private List<Renderable> renderables;

    private Player player;
    private boolean left;
    private boolean right;
    private int gameWidth;
    private int gameHeight;
    private int timer = 45;

    private TimeObserver timeObserver;
    private ScoreObserver scoreObserver;
    private ArrayList<Observer> observersTime;
    private ArrayList<Observer> observersScore;
    private int score = 0;
    private int time = 0;

    //big constructor because we save the whole state of gameengine. need all the fields.

    public Memento(List<GameObject> gameObjects, List<GameObject> pendingToAddGameObject,
                   List<GameObject> pendingToRemoveGameObject,
                   List<Renderable> pendingToAddRenderable, List<Renderable> pendingToRemoveRenderable, List<Renderable> renderables,
                   Player player, boolean left, boolean right, int gameWidth, int gameHeight, int timer,
                   TimeObserver timeObserver, ScoreObserver scoreObserver, ArrayList<Observer> observersTime,
                   ArrayList<Observer> observersScore, int score, int time) {
        this.gameObjects = gameObjects;
        this.pendingToAddGameObject = pendingToAddGameObject;
        this.pendingToRemoveGameObject = pendingToRemoveGameObject;
        this.pendingToAddRenderable = pendingToAddRenderable;
        this.pendingToRemoveRenderable = pendingToRemoveRenderable;
        this.renderables = renderables;
        this.player = player;
        this.left = left;
        this.right = right;
        this.gameWidth = gameWidth;
        this.gameHeight = gameHeight;
        this.timer = timer;
        this.timeObserver = timeObserver;
        this.scoreObserver = scoreObserver;
        this.observersTime = observersTime;
        this.observersScore = observersScore;
        this.score = score;
        this.time = time;
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    public List<GameObject> getPendingToAddGameObject() {
        return pendingToAddGameObject;
    }

    public List<GameObject> getPendingToRemoveGameObject() {
        return pendingToRemoveGameObject;
    }

    public List<Renderable> getPendingToAddRenderable() {
        return pendingToAddRenderable;
    }

    public List<Renderable> getPendingToRemoveRenderable() {
        return pendingToRemoveRenderable;
    }

    public List<Renderable> getRenderables() {
        return renderables;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }

    public int getGameWidth() {
        return gameWidth;
    }

    public int getGameHeight() {
        return gameHeight;
    }

    public int getTimer() {
        return timer;
    }

    public TimeObserver getTimeObserver() {
        return timeObserver;
    }

    public ScoreObserver getScoreObserver() {
        return scoreObserver;
    }

    public ArrayList<Observer> getObserversTime() {
        return observersTime;
    }

    public ArrayList<Observer> getObserversScore() {
        return observersScore;
    }

    public int getScore() {
        return score;
    }

    public int getTime() {
        return time;
    }
}
