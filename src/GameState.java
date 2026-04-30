public class GameState {

    private int level;
    private int lives;
    private int score;

    public GameState() {
        reset();
    }

    public int getLevel() {
        return level;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int value) {
        score += value;
    }

    public void loseLife() {
        lives--;
    }

    public boolean isGameOver() {
        return lives <= 0;
    }

    public void nextLevel() {
        level++;
        if (level > 20) {
            level = 20;
        }
    }

    public void reset() {
        level = 1;
        lives = 3;
        score = 0;
    }
}