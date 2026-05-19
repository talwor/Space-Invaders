package invaders.factory;

import invaders.gameobject.GameObject;
import invaders.physics.Collider;
import invaders.physics.Vector2D;
import invaders.rendering.Renderable;
import invaders.strategy.FastProjectileStrategy;
import invaders.strategy.NormalProjectileStrategy;
import invaders.strategy.ProjectileStrategy;
import invaders.strategy.SlowProjectileStrategy;
import javafx.scene.image.Image;

import java.io.File;
import java.io.Serializable;

public abstract class Projectile implements Renderable, GameObject, Serializable {
    private int lives = 1;
    private Vector2D position;
    private transient  Image image;

    public Projectile(Vector2D position, Image image) {
        this.image = image;

        this.position = position;


        if (image == null){
            if(getStrategy() instanceof NormalProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/player_shot.png").toURI().toString(), 20, 20, true, true));
            }
            else if(getStrategy() instanceof FastProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/alien_shot_fast.png").toURI().toString(), 20, 20, true, true));
            }
            else if(getStrategy() instanceof SlowProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/alien_shot_slow.png").toURI().toString(), 20, 20, true, true));
            }
        }

    }

    public Projectile(Projectile original){
        this.position = new Vector2D(original.getPosition().getX(),original.getPosition().getY());
        this.image = original.image;
    }

    @Override
    public Vector2D getPosition() {
        return position;
    }

    @Override
    public Image getImage() {
        if (this.image == null){
            if(getStrategy() instanceof NormalProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/player_shot.png").toURI().toString(), 20, 20, true, true));
            }
            else if(getStrategy() instanceof FastProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/alien_shot_fast.png").toURI().toString(), 20, 20, true, true));
            }
            else if(getStrategy() instanceof SlowProjectileStrategy){
                this.image = (new Image(new File("src/main/resources/alien_shot_slow.png").toURI().toString(), 20, 20, true, true));
            }
        }
        return image;
    }

    @Override
    public Layer getLayer() {
        return Layer.FOREGROUND;
    }

    @Override
    public void start() {}

    @Override
    public double getWidth() {
        return 10;
    }

    @Override
    public double getHeight() {
        return 10;
    }

    @Override
    public void takeDamage(double amount) {
        this.lives-=1;
    }

    @Override
    public double getHealth() {
        return this.lives;
    }

    @Override
    public boolean isAlive() {
        return this.lives>0;
    }

    public abstract ProjectileStrategy getStrategy();

}
