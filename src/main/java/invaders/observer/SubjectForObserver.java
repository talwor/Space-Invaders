package invaders.observer;
//concrete Subject is GameEngine.
public interface SubjectForObserver {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}
