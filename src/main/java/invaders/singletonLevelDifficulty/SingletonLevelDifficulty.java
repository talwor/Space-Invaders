package invaders.singletonLevelDifficulty;

public class SingletonLevelDifficulty {
    private String difficultyConfig;
    private static SingletonLevelDifficulty instance = null;
    /**
     * Private constructor to prevent direct instantiation of this class.
     */
    private SingletonLevelDifficulty(){}

    /**
     * Returns the single instance of `SingletonLevelDifficulty` using lazy initialization.
     *
     * @return The singleton instance of `SingletonLevelDifficulty`.
     */
    public static SingletonLevelDifficulty getInstance(){
        if(instance == null){
            instance = new SingletonLevelDifficulty();
        }
        return instance;
    }

    //each method returns the file path for each .json file
    public String getEasyDifficultyConfig(){
        return "src/main/resources/config_easy.json";
    }

    public String getMediumDifficultyConfig(){
        return "src/main/resources/config_medium.json";
    }

    public String getHardDifficultyConfig(){
        return "src/main/resources/config_hard.json";
    }
}
