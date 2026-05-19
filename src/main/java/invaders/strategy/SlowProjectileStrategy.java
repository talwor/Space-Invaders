package invaders.strategy;

import invaders.factory.Projectile;

import java.io.Serializable;

public class SlowProjectileStrategy implements ProjectileStrategy, Serializable {
    @Override
    public void update(Projectile p) {
        double newYPos = p.getPosition().getY() + 1;
        p.getPosition().setY(newYPos);
    }

    @Override
    public String getStrategyInString() {
        return "slow";
    }
}
