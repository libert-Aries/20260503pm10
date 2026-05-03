public class Card24 {
    private int[] numbers;
    private long startTime;
    private long endTime;
    private long elapsedTime;
    private boolean passed;
    private String playerAnswer;
    private String correctAnswer;
    private Difficulty difficulty;

    public enum Difficulty {
        EASY(60, "简单"),
        MEDIUM(45, "中等"),
        HARD(30, "困难");

        private final int timeLimit;
        private final String description;

        Difficulty(int timeLimit, String description) {
            this.timeLimit = timeLimit;
            this.description = description;
        }

        public int getTimeLimit() {
            return timeLimit;
        }

        public String getDescription() {
            return description;
        }
    }

    public Card24() {
        this.numbers = new int[4];
        this.passed = false;
        this.difficulty = Difficulty.MEDIUM;
    }

    public Card24(int[] numbers, Difficulty difficulty) {
        this.numbers = numbers.clone();
        this.passed = false;
        this.difficulty = difficulty;
    }

    public void startTimer() {
        this.startTime = System.currentTimeMillis();
    }

    public void stopTimer() {
        this.endTime = System.currentTimeMillis();
        this.elapsedTime = endTime - startTime;
    }

    public int[] getNumbers() {
        return numbers;
    }

    public void setNumbers(int[] numbers) {
        this.numbers = numbers.clone();
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(long elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    public int getElapsedSeconds() {
        return (int) (elapsedTime / 1000);
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getPlayerAnswer() {
        return playerAnswer;
    }

    public void setPlayerAnswer(String playerAnswer) {
        this.playerAnswer = playerAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getTimeLimit() {
        return difficulty.getTimeLimit();
    }

    public int getRemainingSeconds() {
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - startTime;
        int remaining = difficulty.getTimeLimit() - (int) (elapsed / 1000);
        return Math.max(0, remaining);
    }

    public boolean isTimeUp() {
        return getRemainingSeconds() <= 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Card24{");
        sb.append("numbers=[");
        for (int i = 0; i < numbers.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(numbers[i]);
        }
        sb.append("], ");
        sb.append("difficulty=").append(difficulty.getDescription());
        sb.append(", elapsed=").append(getElapsedSeconds()).append("s");
        sb.append(", passed=").append(passed);
        sb.append("}");
        return sb.toString();
    }
}
