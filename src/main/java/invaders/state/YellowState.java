package invaders.state;
import invaders.gameobject.Bunker;
import javafx.scene.image.Image;
import java.io.File;
import java.io.Serializable;

public class YellowState implements BunkerState, Serializable {
    private Bunker bunker;

    public YellowState(Bunker bunker){
        this.bunker = bunker;
    }

    @Override
    public void takeDamage() {
        bunker.setImage(new Image(new File("src/main/resources/bunkerRed.png").toURI().toString()));
        bunker.setState(new RedState(bunker));
    }
}