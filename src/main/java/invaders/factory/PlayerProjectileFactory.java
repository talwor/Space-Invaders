package invaders.factory;

import invaders.physics.Vector2D;
import invaders.strategy.ProjectileStrategy;
import javafx.scene.image.Image;

import java.io.File;
import java.io.Serializable;

public class PlayerProjectileFactory implements ProjectileFactory, Serializable {
    @Override
    public Projectile createProjectile(Vector2D position, ProjectileStrategy strategy, Image image) {
        return new PlayerProjectile(new Vector2D(position.getX(),position.getY()),strategy);
    }
}
