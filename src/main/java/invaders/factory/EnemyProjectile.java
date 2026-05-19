package invaders.factory;

import invaders.engine.GameEngine;
import invaders.physics.Collider;
import invaders.physics.Vector2D;
import invaders.strategy.FastProjectileStrategy;
import invaders.strategy.NormalProjectileStrategy;
import invaders.strategy.ProjectileStrategy;
import invaders.strategy.SlowProjectileStrategy;
import javafx.scene.image.Image;

import java.io.File;
import java.io.Serializable;

public class EnemyProjectile extends Projectile implements Serializable {
    private ProjectileStrategy strategy;

    public EnemyProjectile(Vector2D position, ProjectileStrategy strategy, Image image) {

        super(position,image);
        this.strategy = strategy;

    }
    public EnemyProjectile(EnemyProjectile original){
        super(original);
        this.strategy = original.strategy;
    }


    @Override
    public void update(GameEngine model) {
        try{
            strategy.update(this);
        }
        catch (Exception e){
            System.out.println(strategy);
            e.printStackTrace();
            System.exit(0);
        }



        if(this.getPosition().getY()>= model.getGameHeight() - this.getImage().getHeight()){
            this.takeDamage(1);
        }

    }

    @Override
    public String getRenderableObjectName() {
        return "EnemyProjectile";
    }

    public ProjectileStrategy getStrategy(){
        return strategy;
    }
}
