package invaders.mementoUndo;

public class Caretaker {
    private Memento memento;

    public Memento getMemento(){ //used in loading the given state
        return memento;
    }
    public void setMemento(Memento memento){
        this.memento = memento;
    } //new gamestate
}
