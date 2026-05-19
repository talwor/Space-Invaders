package invaders.observer;

import java.io.Serializable;

public class TimeObserver implements Observer, Serializable {
    private int time;



    public TimeObserver(){
        this.time = 0;
    }

    public TimeObserver(TimeObserver original){
        this.time = original.time;
    }

    @Override
    public void update() {}


    public int getTime(){
        return this.time;
    }
    //the true update method
    public void setTime(int time){
        this.time = time;
    }
}
