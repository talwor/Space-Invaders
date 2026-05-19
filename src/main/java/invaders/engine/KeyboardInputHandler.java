package invaders.engine;

import invaders.singletonLevelDifficulty.SingletonLevelDifficulty;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


class KeyboardInputHandler {
    private GameEngine model;
    private boolean left = false;
    private boolean right = false;
    private Set<KeyCode> pressedKeys = new HashSet<>();

    private Map<String, MediaPlayer> sounds = new HashMap<>();
    private SingletonLevelDifficulty singletonLevelDifficulty = SingletonLevelDifficulty.getInstance();

    private boolean canUseCheat1 = true;
    private boolean canUseCheat2 = true;



    KeyboardInputHandler(GameEngine model) {
        this.model = model;

        // TODO (longGoneUser): Is there a better place for this code?
        URL mediaUrl = getClass().getResource("/shoot.wav");
        String jumpURL = mediaUrl.toExternalForm();

        Media sound = new Media(jumpURL);
        MediaPlayer mediaPlayer = new MediaPlayer(sound);
        sounds.put("shoot", mediaPlayer);
    }

    void handlePressed(KeyEvent keyEvent) {
        if (pressedKeys.contains(keyEvent.getCode())) {
            return;
        }
        pressedKeys.add(keyEvent.getCode());

        if (keyEvent.getCode().equals(KeyCode.SPACE)) {
            if (model.shootPressed()) {
                MediaPlayer shoot = sounds.get("shoot");
                shoot.stop();
                shoot.play();
            }
        }

        if (keyEvent.getCode().equals(KeyCode.LEFT)) {
            left = true;
        }
        if (keyEvent.getCode().equals(KeyCode.RIGHT)) {
            right = true;
        }

        if (left) {
            model.leftPressed();
        }

        if(right){
            model.rightPressed();
        }

        if (keyEvent.getCode().equals(KeyCode.E)) {
            //reset game with new config..
            canUseCheat1 = true;
            canUseCheat2 = true;
            resetGameEasy();
        }
        if (keyEvent.getCode().equals(KeyCode.M)) {
            //reset game with new config..
            canUseCheat1 = true;
            canUseCheat2 = true;
            resetGameMedium();
        }
        if (keyEvent.getCode().equals(KeyCode.H)) {
            //reset game with new config..
            canUseCheat1 = true;
            canUseCheat2 = true;
            resetGameHard();
        }

        if (keyEvent.getCode().equals(KeyCode.S)) {
            model.saveGame();
        }
        if (keyEvent.getCode().equals(KeyCode.Z)) {
            //load saved game
            model.loadGame();
        }

        if (keyEvent.getCode().equals(KeyCode.Q)){
            //remove all slow projectiles
            model.cheatRemoveSlowProjectiles();
        }
        if (keyEvent.getCode().equals(KeyCode.W)){
            //remove all fast projectiles
            model.cheatRemoveFastProjectiles();
        }
        if (keyEvent.getCode().equals(KeyCode.O)){
            //remove all slow aliens
            if(canUseCheat1){
                model.cheatRemoveAliensWithSlowStrategy("slow");
                canUseCheat1 = false;
            }
            else{
                System.out.println("already used");
            }

        }
        if (keyEvent.getCode().equals(KeyCode.P)){
            //remove all fast aliens
            if(canUseCheat2){
                model.cheatRemoveAliensWithFastStrategy("fast");
                canUseCheat2 = false;
            }
            else{
                System.out.println("already used");
            }

        }
    }

    void handleReleased(KeyEvent keyEvent) {
        pressedKeys.remove(keyEvent.getCode());

        if (keyEvent.getCode().equals(KeyCode.LEFT)) {
            left = false;
            model.leftReleased();
        }
        if (keyEvent.getCode().equals(KeyCode.RIGHT)) {
            model.rightReleased();
            right = false;
        }
    }

    //even though these dont need to be in a method, i have chose to put them as a method as in the future,
    //it would be easier as the method
    private void resetGameEasy(){
        model.changeConfig(singletonLevelDifficulty.getEasyDifficultyConfig());
    }
    private void resetGameMedium(){
        model.changeConfig(singletonLevelDifficulty.getMediumDifficultyConfig());
    }
    private void resetGameHard(){
        model.changeConfig(singletonLevelDifficulty.getHardDifficultyConfig());
    }

}
