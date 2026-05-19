package invaders.gameobject;

import invaders.engine.GameEngine;
import invaders.factory.EnemyProjectileFactory;
import invaders.factory.Projectile;
import invaders.factory.ProjectileFactory;
import invaders.physics.Collider;
import invaders.physics.Vector2D;
import invaders.rendering.Renderable;
import invaders.strategy.FastProjectileStrategy;
import invaders.strategy.ProjectileStrategy;
import invaders.strategy.SlowProjectileStrategy;
import javafx.scene.image.Image;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

public class Enemy implements GameObject, Renderable, Serializable {
    private Vector2D position;
    private int lives = 1;
    private transient Image image;
    private int xVel = -1;

    private ArrayList<Projectile> enemyProjectile;
    private ArrayList<Projectile> pendingToDeleteEnemyProjectile;
    private ProjectileStrategy projectileStrategy;
    private ProjectileFactory projectileFactory;
    private transient Image projectileImage;
    private Random random = new Random();

    public Enemy(Vector2D position) {
        this.position = position;
        this.projectileFactory = new EnemyProjectileFactory();
        this.enemyProjectile = new ArrayList<>();
        this.pendingToDeleteEnemyProjectile = new ArrayList<>();
    }
    public Enemy(Enemy original){
        this.position = new Vector2D(original.getPosition().getX(),original.getPosition().getY());
        this.projectileFactory = original.projectileFactory;
        this.enemyProjectile = original.enemyProjectile;
        this.pendingToDeleteEnemyProjectile = original.pendingToDeleteEnemyProjectile;
        this.image = original.image;
        this.projectileStrategy = original.projectileStrategy;
    }

    @Override
    public void start() {}

    @Override
    public void update(GameEngine engine) {
        if(image == null){
            if(getProjectileStrategy() instanceof FastProjectileStrategy){
                setImage((new Image(new File("src/main/resources/fast_alien.png").toURI().toString(), 20, 20, true, true)));
            }
            else if (getProjectileStrategy() instanceof SlowProjectileStrategy) {
                setImage((new Image(new File("src/main/resources/slow_alien.png").toURI().toString(), 20, 20, true, true)));
            }
        }

        if(projectileImage == null){
            if(getProjectileStrategy() instanceof FastProjectileStrategy){
                setProjectileImage((new Image(new File("src/main/resources/alien_shot_fast.png").toURI().toString(), 20, 20, true, true)));
            }
            else if (getProjectileStrategy() instanceof SlowProjectileStrategy) {
                setProjectileImage((new Image(new File("src/main/resources/alien_shot_slow.png").toURI().toString(), 20, 20, true, true)));
            }
        }

        if(enemyProjectile.size()<3){
            if(this.isAlive() &&  random.nextInt(120)==20){
                Projectile p = projectileFactory.createProjectile(new Vector2D(position.getX() + this.image.getWidth() / 2, position.getY() + image.getHeight() + 2),projectileStrategy, projectileImage);
                enemyProjectile.add(p);
                engine.getPendingToAddGameObject().add(p);
                engine.getPendingToAddRenderable().add(p);
            }
        }else{
            pendingToDeleteEnemyProjectile.clear();
            for(Projectile p : enemyProjectile){
                if(!p.isAlive()){
                    engine.getPendingToRemoveGameObject().add(p);
                    engine.getPendingToRemoveRenderable().add(p);
                    pendingToDeleteEnemyProjectile.add(p);
                }
            }

            for(Projectile p: pendingToDeleteEnemyProjectile){
                enemyProjectile.remove(p);
            }
        }

        if(this.position.getX()<=this.image.getWidth() || this.position.getX()>=(engine.getGameWidth()-this.image.getWidth()-1)){
            this.position.setY(this.position.getY()+25);
            xVel*=-1;
        }

        this.position.setX(this.position.getX() + xVel);

        if((this.position.getY()+this.image.getHeight())>=engine.getPlayer().getPosition().getY()){
            engine.getPlayer().takeDamage(Integer.MAX_VALUE);
        }

        /*
        Logic TBD
         */

    }

    public ProjectileStrategy getProjectileStrategy(){
        return projectileStrategy;
    }

    @Override
    public Image getImage() {
        return this.image;
    }

    @Override
    public double getWidth() {
        return this.image.getWidth();
    }

    @Override
    public double getHeight() {
       return this.image.getHeight();
    }

    @Override
    public Vector2D getPosition() {
        return this.position;
    }

    @Override
    public Layer getLayer() {
        return Layer.FOREGROUND;
    }

    public void setPosition(Vector2D position) {
        this.position = position;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public void setProjectileImage(Image projectileImage) {
        this.projectileImage = projectileImage;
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
    public String getRenderableObjectName() {
        return "Enemy";
    }

    @Override
    public boolean isAlive() {
        return this.lives>0;
    }

    public void setProjectileStrategy(ProjectileStrategy projectileStrategy) {
        this.projectileStrategy = projectileStrategy;
    }

}
