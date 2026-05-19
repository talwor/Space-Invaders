package invaders.engine;

import invaders.ConfigReader;
import invaders.builder.*;
import invaders.entities.EntityView;
import invaders.entities.Player;
import invaders.factory.*;
import invaders.gameobject.*;
import invaders.mementoUndo.*;
import invaders.observer.*;
import invaders.rendering.Renderable;
import org.json.simple.JSONObject;
import java.util.ArrayList;
import java.util.List;
import static invaders.engine.GameWindow.*;

/**
 * This class manages the main loop and logic of the game.
 */
public class GameEngine implements SubjectForObserver {
	private List<GameObject> gameObjects = new ArrayList<>(); // A list of game objects that gets updated each frame
	private List<GameObject> pendingToAddGameObject = new ArrayList<>();
	private List<GameObject> pendingToRemoveGameObject = new ArrayList<>();
	private List<Renderable> pendingToAddRenderable = new ArrayList<>();
	private List<Renderable> pendingToRemoveRenderable = new ArrayList<>();

	private List<Renderable> renderables =  new ArrayList<>();
	private Player player;

	private boolean left;
	private boolean right;
	private int gameWidth;
	private int gameHeight;
	private int timer = 45;

	private TimeObserver timeObserver;
	private ScoreObserver scoreObserver;
	private ArrayList<Observer> observersTime = new ArrayList<>();
	private ArrayList<Observer> observersScore = new ArrayList<>();
	private int score = 0;
	private int time = 0;


	private Caretaker caretaker = new Caretaker();

	/**
	 * Constructor for the GameEngine class.
	 *
	 * @param config The configuration file for the game.
	 */
	public GameEngine(String config){
		// Read the config here
		ConfigReader.parse(config);
		// Add observers
		timeObserver = new TimeObserver();
		scoreObserver = new ScoreObserver();

		observersTime.add(timeObserver);
		observersScore.add(scoreObserver);

		// Get game width and height
		gameWidth = ((Long)((JSONObject) ConfigReader.getGameInfo().get("size")).get("x")).intValue();
		gameHeight = ((Long)((JSONObject) ConfigReader.getGameInfo().get("size")).get("y")).intValue();

		// Get player info
		this.player = new Player(ConfigReader.getPlayerInfo());
		renderables.add(player);

		Director director = new Director();
		BunkerBuilder bunkerBuilder = new BunkerBuilder();
		// Get Bunkers info
		for(Object eachBunkerInfo:ConfigReader.getBunkersInfo()){
			Bunker bunker = director.constructBunker(bunkerBuilder, (JSONObject) eachBunkerInfo);
			gameObjects.add(bunker);
			renderables.add(bunker);
		}

		EnemyBuilder enemyBuilder = new EnemyBuilder();
		// Get Enemy info
		for(Object eachEnemyInfo:ConfigReader.getEnemiesInfo()){
			Enemy enemy = director.constructEnemy(this, enemyBuilder, (JSONObject) eachEnemyInfo);
			gameObjects.add(enemy);
			renderables.add(enemy);
		}
	}

	/**
	 * Updates the game/simulation.
	 */
	public void update(){
		timer += 1;
		if(player.isAlive() && !checkAllAliensDestroyed()){
			time += 1;
		}
		movePlayer();

		for(GameObject go: gameObjects){
			go.update(this);
		}

		for (int i = 0; i < renderables.size(); i++) {
			Renderable renderableA = renderables.get(i);
			for (int j = i + 1; j < renderables.size(); j++) {
				Renderable renderableB = renderables.get(j);

				if((renderableA.getRenderableObjectName().equals("Enemy") && renderableB.getRenderableObjectName().equals("EnemyProjectile"))
						||(renderableA.getRenderableObjectName().equals("EnemyProjectile") && renderableB.getRenderableObjectName().equals("Enemy"))
						||(renderableA.getRenderableObjectName().equals("EnemyProjectile") && renderableB.getRenderableObjectName().equals("EnemyProjectile"))){
				} else {
					if(renderableA.isColliding(renderableB) && (renderableA.getHealth() > 0 && renderableB.getHealth() > 0)) {
						// Non-enemy colliding with enemy.
						increaseScore(renderableA, renderableB);
						renderableA.takeDamage(1);
						renderableB.takeDamage(1);
					}
				}
			}
		}

		// Ensure that renderable foreground objects don't go off-screen
		int offset = 1;
		for(Renderable ro: renderables){
			if(!ro.getLayer().equals(Renderable.Layer.FOREGROUND)){
				continue;
			}
			if(ro.getPosition().getX() + ro.getWidth() >= gameWidth) {
				ro.getPosition().setX((gameWidth - offset) - ro.getWidth());
			}

			if(ro.getPosition().getX() <= 0) {
				ro.getPosition().setX(offset);
			}

			if(ro.getPosition().getY() + ro.getHeight() >= gameHeight) {
				ro.getPosition().setY((gameHeight - offset) - ro.getHeight());
			}

			if(ro.getPosition().getY() <= 0) {
				ro.getPosition().setY(offset);
			}
		}
		if(timeObserver != null){
			timeObserver.setTime(time);
		}
		if(scoreObserver != null){
			scoreObserver.setScore(score);
		}
	}

	/**
	 * Get the list of renderable objects.
	 *
	 * @return The list of renderable objects.
	 */
	public List<Renderable> getRenderables(){
		return renderables;
	}

	/**
	 * Get the list of game objects.
	 *
	 * @return The list of game objects.
	 */
	public List<GameObject> getGameObjects() {
		return gameObjects;
	}

	/**
	 * Get the list of pending game objects to be added.
	 *
	 * @return The list of pending game objects to be added.
	 */
	public List<GameObject> getPendingToAddGameObject() {
		return pendingToAddGameObject;
	}

	/**
	 * Get the list of pending game objects to be removed.
	 *
	 * @return The list of pending game objects to be removed.
	 */
	public List<GameObject> getPendingToRemoveGameObject() {
		return pendingToRemoveGameObject;
	}

	/**
	 * Get the list of pending renderable objects to be added.
	 *
	 * @return The list of pending renderable objects to be added.
	 */
	public List<Renderable> getPendingToAddRenderable() {
		return pendingToAddRenderable;
	}

	/**
	 * Get the list of pending renderable objects to be removed.
	 *
	 * @return The list of pending renderable objects to be removed.
	 */
	public List<Renderable> getPendingToRemoveRenderable() {
		return pendingToRemoveRenderable;
	}

	/**
	 * Handler for when the left key is released.
	 */
	public void leftReleased() {
		this.left = false;
	}

	/**
	 * Handler for when the right key is released.
	 */
	public void rightReleased(){
		this.right = false;
	}

	/**
	 * Handler for when the left key is pressed.
	 */
	public void leftPressed() {
		this.left = true;
	}

	/**
	 * Handler for when the right key is pressed.
	 */
	public void rightPressed(){
		this.right = true;
	}

	/**
	 * Check if the shoot button is pressed and handle shooting.
	 *
	 * @return True if a projectile was shot, false otherwise.
	 */
	public boolean shootPressed(){
		if(timer > 45 && player.isAlive()){
			Projectile projectile = player.shoot();
			gameObjects.add(projectile);
			renderables.add(projectile);
			timer = 0;
			return true;
		}
		return false;
	}

	/**
	 * Move the player based on the input.
	 */
	private void movePlayer(){
		if(left){
			player.left();
		}

		if(right){
			player.right();
		}
	}

	/**
	 * Get the width of the game.
	 *
	 * @return The width of the game.
	 */
	public int getGameWidth() {
		return gameWidth;
	}

	/**
	 * Get the height of the game.
	 *
	 * @return The height of the game.
	 */
	public int getGameHeight() {
		return gameHeight;
	}

	/**
	 * Get the player object.
	 *
	 * @return The player object.
	 */
	public Player getPlayer() {
		return player;
	}

	/**
	 * Increase the player's score based on the collision between two objects.
	 *
	 * @param a The first object involved in the collision.
	 * @param b The second object involved in the collision.
	 */
	public void increaseScore(Renderable a, Renderable b){
		if(a.getRenderableObjectName().equals("EnemyProjectile") && b.getRenderableObjectName().equals("PlayerProjectile")){

			Projectile enemyProjectile = (Projectile) a;
			Projectile playerProjectile = (Projectile) b;

			System.out.println(enemyProjectile.getStrategy().getStrategyInString());

			if(enemyProjectile.getStrategy().getStrategyInString().equals("slow")){
				score += 1;
				System.out.println(score);
			}
			else if (enemyProjectile.getStrategy().getStrategyInString().equals("fast")) {
				score += 2;
			}
		}
		else if(a.getRenderableObjectName().equals("Enemy") && b.getRenderableObjectName().equals("PlayerProjectile")){
			Enemy enemy = (Enemy) a;
			if(enemy.getProjectileStrategy().getStrategyInString().equals("slow")){
				score += 3;
			}
			else if (enemy.getProjectileStrategy().getStrategyInString().equals("fast")) {
				score += 4;
			}
		}
	}

	/**
	 * Check if all aliens are destroyed.
	 *
	 * @return True if all aliens are destroyed, false otherwise.
	 */
	public boolean checkAllAliensDestroyed() {
		for (GameObject go : gameObjects) {
			if (go instanceof Enemy && ((Enemy) go).isAlive()) {
				// If any alien is alive, return false
				return false;
			}
		}
		// If no alive aliens are found, return true (game win condition)
		return true;
	}

	@Override
	public void attach(Observer o) {
		// I feel like use of instanceof here is not bad design because I can combine the two into one function...
		if(o instanceof ScoreObserver){
			observersScore.add(o);
		}
		else if(o instanceof TimeObserver){
			observersTime.add(o);
		}
	}

	@Override
	public void detach(Observer o) {
		if(o instanceof ScoreObserver){
			observersScore.remove(o);
		}
		else if(o instanceof TimeObserver){
			observersTime.remove(o);
		}
	}

	@Override
	public void notifyObservers() {
		for(Observer o: observersScore){
			o.update();
		}
		for(Observer o: observersTime){
			o.update();
		}
	}

	/**
	 * Get the current game time.
	 *
	 * @return The current game time.
	 */
	public int getTime(){
		if(timeObserver != null){
			return timeObserver.getTime();
		}
		return 0;
	}

	/**
	 * Get the current player score.
	 *
	 * @return The current player score.
	 */
	public int getScore(){
		if(scoreObserver != null){
			return scoreObserver.getScore();
		}
		return 0;
	}

	/**
	 * Change the game configuration.
	 *
	 * @param newConfig The new game configuration.
	 */
	public void changeConfig(String newConfig) {
		resetGameWindow();
		// Reset window before resetting the game state
		// Clear existing game state
		renderables.clear();
		gameObjects.clear();
		pendingToAddGameObject.clear();
		pendingToRemoveGameObject.clear();
		pendingToAddRenderable.clear();
		pendingToRemoveRenderable.clear();

		// Initialize the game with the new configuration
		ConfigReader.parse(newConfig);

		timeObserver = new TimeObserver();
		scoreObserver = new ScoreObserver();

		observersTime.add(timeObserver);
		observersScore.add(scoreObserver);

		// Get game width and height
		gameWidth = ((Long)((JSONObject) ConfigReader.getGameInfo().get("size")).get("x")).intValue();
		gameHeight = ((Long)((JSONObject) ConfigReader.getGameInfo().get("size")).get("y")).intValue();

		// Get player info
		this.player = new Player(ConfigReader.getPlayerInfo());
		renderables.add(player);

		Director director = new Director();
		BunkerBuilder bunkerBuilder = new BunkerBuilder();

		// Get Bunkers info
		for(Object eachBunkerInfo:ConfigReader.getBunkersInfo()){
			Bunker bunker = director.constructBunker(bunkerBuilder, (JSONObject) eachBunkerInfo);
			gameObjects.add(bunker);
			renderables.add(bunker);
		}

		EnemyBuilder enemyBuilder = new EnemyBuilder();

		// Get Enemy info
		for(Object eachEnemyInfo:ConfigReader.getEnemiesInfo()){
			Enemy enemy = director.constructEnemy(this, enemyBuilder, (JSONObject) eachEnemyInfo);
			gameObjects.add(enemy);
			renderables.add(enemy);
		}
		score = 0;
		time = 0;
	}

	// Cheats are below

	/**
	 * Cheat: Remove all slow projectiles and earn points.
	 */
	public void cheatRemoveSlowProjectiles() {
		List<Projectile> slowProjectiles = new ArrayList<>();
		// Find and remove all slow projectiles
		for (GameObject go : gameObjects) {
			if (go instanceof EnemyProjectile) {
				EnemyProjectile projectile = (EnemyProjectile) go;
				if (projectile.getStrategy().getStrategyInString().equals("slow")) {
					slowProjectiles.add(projectile);
				}
			}
		}
		// Remove slow projectiles from the game
		for(Projectile p :slowProjectiles){
			p.takeDamage(1);
		}

		// Calculate and add scores
		int scoreToAdd = slowProjectiles.size(); // 1 score per slow projectile
		score += scoreToAdd;

		// Message to notify the player about the score earned.
		System.out.println("Cheat: Removed " + slowProjectiles.size() + " slow projectiles. Earned " + scoreToAdd + " points.");
	}

	/**
	 * Removes fast projectiles from the game and adds scores for each removed projectile.
	 */
	public void cheatRemoveFastProjectiles() {
		List<Projectile> fastProjectiles = new ArrayList<>();

		// Find and remove all fast projectiles
		for (GameObject go : gameObjects) {
			if (go instanceof EnemyProjectile) {
				EnemyProjectile projectile = (EnemyProjectile) go;
				if (projectile.getStrategy().getStrategyInString().equals("fast")) {
					fastProjectiles.add(projectile);
				}
			}
		}

		// Remove fast projectiles from the game
		for (Projectile p : fastProjectiles) {
			p.takeDamage(1);
		}

		// Calculate and add scores
		int scoreToAdd = fastProjectiles.size() * 2; // 2 score per fast projectile
		score += scoreToAdd;

		// Message to notify the player about the score earned.
		System.out.println("Cheat: Removed " + fastProjectiles.size() + " fast projectiles. Earned " + scoreToAdd + " points.");
	}

	/**
	 * Removes aliens with a specified strategy from the game and adds scores for each removed alien.
	 *
	 * @param strategyToMatch The strategy to match for removing aliens.
	 */
	public void cheatRemoveAliensWithSlowStrategy(String strategyToMatch) {
		// Choose a specific strategy (e.g., "slow") that you want to remove

		List<Enemy> aliensToRemove = new ArrayList<>();

		// Find and remove aliens with the chosen strategy
		for (GameObject go : gameObjects) {
			if (go instanceof Enemy) {
				Enemy alien = (Enemy) go;
				if (alien.getProjectileStrategy().getStrategyInString().equals(strategyToMatch)) {
					aliensToRemove.add(alien);
				}
			}
		}

		// Remove aliens with the chosen strategy from the game
		for (Enemy a : aliensToRemove) {
			a.takeDamage(1);
		}

		// Calculate and add scores
		int scoreToAdd = aliensToRemove.size() * 3; // 3 score per slow alien
		score += scoreToAdd;

		// Message to notify the player about the score earned.
		System.out.println("Cheat: Removed " + aliensToRemove.size() + " aliens with '" + strategyToMatch + "' strategy. Earned " + scoreToAdd + " points.");
	}

	/**
	 * Removes aliens with a specified strategy from the game and adds scores for each removed alien.
	 *
	 * @param strategyToMatch The strategy to match for removing aliens.
	 */
	public void cheatRemoveAliensWithFastStrategy(String strategyToMatch) {
		List<Enemy> aliensToRemove = new ArrayList<>();

		// Find and remove aliens with the chosen strategy
		for (GameObject go : gameObjects) {
			if (go instanceof Enemy) {
				Enemy alien = (Enemy) go;
				if (alien.getProjectileStrategy().getStrategyInString().equals(strategyToMatch)) {
					aliensToRemove.add(alien);
				}
			}
		}

		// Remove aliens with the chosen strategy from the game
		for (Enemy a : aliensToRemove) {
			a.takeDamage(1);
		}

		// Calculate and add scores
		int scoreToAdd = aliensToRemove.size() * 4; // 4 score per fast alien
		score += scoreToAdd;

		// Message to notify the player about the score earned.
		System.out.println("Cheat: Removed " + aliensToRemove.size() + " aliens with '" + strategyToMatch + "' strategy. Earned " + scoreToAdd + " points.");
	}

	/**
	 * Saves the current game state using a Memento.
	 */
	public void saveGame() {
		caretaker.setMemento(saveState());
	}

	/**
	 * Loads a saved game state from a Memento and updates the game state.
	 */
	public void loadGame() {
		resetWindowForUndo();
		if (caretaker.getMemento() == null) {
			System.out.println("There is currently no save file");
			return;
		}
		recoverState(caretaker.getMemento());
		repopulateScreen();
	}

	/**
	 * Creates a Memento object containing a deep copy of the current game state.
	 *
	 * @return A Memento object representing the current game state.
	 */
	/**
	 * Saves the current game state using a Memento.
	 *
	 * @return A Memento object representing the current game state.
	 */
	public Memento saveState() {
		// Create deep copies of game state components
		List<GameObject> copiedGameObjects = deepCopyGameObject(gameObjects);
		List<GameObject> copiedPendingToAddGameObject = deepCopyGameObject(pendingToAddGameObject);
		List<GameObject> copiedPendingToRemoveGameObject = deepCopyGameObject(pendingToRemoveGameObject);
		List<Renderable> copiedRenderables = deepCopyRenderable(renderables);
		List<Renderable> copiedPendingToAddRenderable = deepCopyRenderable(pendingToAddRenderable);
		List<Renderable> copiedPendingToRemoveRenderable = deepCopyRenderable(pendingToRemoveRenderable);
		Player copiedPlayer = new Player(player); // Assuming Player class has a copy constructor
		TimeObserver copiedTimeObserver = new TimeObserver(timeObserver); // Assuming TimeObserver has a copy constructor
		ScoreObserver copiedScoreObserver = new ScoreObserver(scoreObserver); // Assuming ScoreObserver has a copy constructor
		ArrayList<Observer> copiedObserversTime = new ArrayList<>(observersTime);
		ArrayList<Observer> copiedObserversScore = new ArrayList<>(observersScore);

		// Create a new Memento object with the deep copies
		Memento memento = new Memento(copiedGameObjects, copiedPendingToAddGameObject, copiedPendingToRemoveGameObject,
				copiedPendingToAddRenderable, copiedPendingToRemoveRenderable, copiedRenderables,
				copiedPlayer, left, right, gameWidth, gameHeight, timer, copiedTimeObserver,
				copiedScoreObserver, copiedObserversTime, copiedObserversScore, score, time);
		return memento;
	}

	/**
	 * Recovers the game state from a Memento by applying the saved state.
	 *
	 * @param memento The Memento object containing the saved game state.
	 */
	public void recoverState(Memento memento) {
		// Clear existing game state
		gameObjects.clear();
		renderables.clear();
		pendingToAddGameObject.clear();
		pendingToRemoveGameObject.clear();
		pendingToAddRenderable.clear();
		pendingToRemoveRenderable.clear();

		// Populate game state with data from the Memento
		gameObjects.addAll(memento.getGameObjects());
		renderables.addAll(memento.getRenderables());
		pendingToAddGameObject.addAll(memento.getPendingToAddGameObject());
		pendingToRemoveGameObject.addAll(memento.getPendingToRemoveGameObject());
		pendingToAddRenderable.addAll(memento.getPendingToAddRenderable());
		pendingToRemoveRenderable.addAll(memento.getPendingToRemoveRenderable());

		player = memento.getPlayer();
		renderables.add(player);

		left = memento.isLeft();
		right = memento.isRight();
		gameWidth = memento.getGameWidth();
		gameHeight = memento.getGameHeight();
		timer = memento.getTimer();
		timeObserver = memento.getTimeObserver();
		scoreObserver = memento.getScoreObserver();
		observersTime = memento.getObserversTime();
		observersScore = memento.getObserversScore();
		score = memento.getScore();
		time = memento.getTime();
	}


	/**
	 * Creates deep copies of GameObjects for saving the game state.
	 *
	 * @param originalObjects The original GameObjects to be copied.
	 * @return A list of deep copies of the original GameObjects.
	 */
	private List<GameObject> deepCopyGameObject(List<GameObject> originalObjects) {
		List<GameObject> copiedObjects = new ArrayList<>();
		for (GameObject originalObject : originalObjects) {
			if (originalObject instanceof Bunker) {
				Bunker originalBunker = (Bunker) originalObject;
				Bunker copiedBunker = new Bunker(originalBunker);
				copiedObjects.add(copiedBunker);
			} else if (originalObject instanceof Enemy) {
				Enemy originalEnemy = (Enemy) originalObject;
				Enemy copiedEnemy = new Enemy(originalEnemy);
				copiedObjects.add(copiedEnemy);
			} else if (originalObject instanceof PlayerProjectile) {
				PlayerProjectile originalProjectile = (PlayerProjectile) originalObject;
				PlayerProjectile copiedProjectile = new PlayerProjectile(originalProjectile);
				copiedObjects.add(copiedProjectile);
			} else if (originalObject instanceof EnemyProjectile) {
				EnemyProjectile originalProjectile = (EnemyProjectile) originalObject;
				EnemyProjectile copiedProjectile = new EnemyProjectile(originalProjectile);
				copiedObjects.add(copiedProjectile);
			}
		}
		return copiedObjects;
	}

	/**
	 * Creates deep copies of Renderable objects for saving the game state.
	 *
	 * @param originalRenderables The original Renderable objects to be copied.
	 * @return A list of deep copies of the original Renderable objects.
	 */
	private List<Renderable> deepCopyRenderable(List<Renderable> originalRenderables) {
		List<Renderable> copiedRenderables = new ArrayList<>();
		for (Renderable originalRenderable : originalRenderables) {
			if (originalRenderable instanceof Bunker) {
				Bunker originalBunker = (Bunker) originalRenderable;
				Bunker copiedBunker = new Bunker(originalBunker);
				copiedRenderables.add(copiedBunker);
			} else if (originalRenderable instanceof Enemy) {
				Enemy originalEnemy = (Enemy) originalRenderable;
				Enemy copiedEnemy = new Enemy(originalEnemy);
				copiedRenderables.add(copiedEnemy);
			} else if (originalRenderable instanceof PlayerProjectile) {
				PlayerProjectile originalProjectile = (PlayerProjectile) originalRenderable;
				PlayerProjectile copiedProjectile = new PlayerProjectile(originalProjectile);
				copiedRenderables.add(copiedProjectile);
			} else if (originalRenderable instanceof EnemyProjectile) {
				EnemyProjectile originalProjectile = (EnemyProjectile) originalRenderable;
				EnemyProjectile copiedProjectile = new EnemyProjectile(originalProjectile);
				copiedRenderables.add(copiedProjectile);
			}
		}
		return copiedRenderables;
	}
}