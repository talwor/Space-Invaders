package invaders.observer;

import java.io.Serializable;

public class ScoreObserver implements Observer, Serializable {
    private int score;

    public ScoreObserver(){
        this.score = 0;
    }
    public ScoreObserver(ScoreObserver original){
        this.score = original.score;
    }
    @Override
    public void update() {
    }

    public int getScore(){
        return score;
    }
    public void setScore(int score){
        //the true update method for score observer
        this.score = score;
    }
}
