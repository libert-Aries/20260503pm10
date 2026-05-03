import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game24Service {
    private static final double EPSILON = 1e-6;
    private static final Random random = new Random();

    private static class NumberWithExpr {
        double value;
        String expression;

        NumberWithExpr(double value, String expression) {
            this.value = value;
            this.expression = expression;
        }
    }

    private String foundSolution;

    public Card24 generateNewGame(Card24.Difficulty difficulty) {
        int[] numbers;
        do {
            numbers = generateRandomNumbers();
        } while (!hasSolution(numbers));

        Card24 game = new Card24(numbers, difficulty);
        game.startTimer();
        return game;
    }

    private int[] generateRandomNumbers() {
        int[] numbers = new int[4];
        for (int i = 0; i < 4; i++) {
            numbers[i] = random.nextInt(13) + 1;
        }
        return numbers;
    }

    public boolean hasSolution(int[] numbers) {
        List<NumberWithExpr> list = new ArrayList<>();
        for (int n : numbers) {
            list.add(new NumberWithExpr(n, String.valueOf(n)));
        }
        foundSolution = null;
        return findSolution(list);
    }

    private boolean findSolution(List<NumberWithExpr> nums) {
        if (nums.size() == 1) {
            if (Math.abs(nums.get(0).value - 24.0) < EPSILON) {
                foundSolution = nums.get(0).expression;
                return true;
            }
            return false;
        }

        for (int i = 0; i < nums.size(); i++) {
            for (int j = i + 1; j < nums.size(); j++) {
                NumberWithExpr a = nums.get(i);
                NumberWithExpr b = nums.get(j);

                List<NumberWithExpr> remaining = new ArrayList<>();
                for (int k = 0; k < nums.size(); k++) {
                    if (k != i && k != j) {
                        remaining.add(nums.get(k));
                    }
                }

                List<NumberWithExpr> results = computeAllCombinations(a, b);
                for (NumberWithExpr result : results) {
                    List<NumberWithExpr> nextList = new ArrayList<>(remaining);
                    nextList.add(result);
                    
                    if (findSolution(nextList)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private List<NumberWithExpr> computeAllCombinations(NumberWithExpr a, NumberWithExpr b) {
        List<NumberWithExpr> results = new ArrayList<>();

        results.add(new NumberWithExpr(a.value + b.value, "(" + a.expression + " + " + b.expression + ")"));

        results.add(new NumberWithExpr(a.value - b.value, "(" + a.expression + " - " + b.expression + ")"));
        results.add(new NumberWithExpr(b.value - a.value, "(" + b.expression + " - " + a.expression + ")"));

        results.add(new NumberWithExpr(a.value * b.value, "(" + a.expression + " * " + b.expression + ")"));

        if (Math.abs(b.value) > EPSILON) {
            results.add(new NumberWithExpr(a.value / b.value, "(" + a.expression + " / " + b.expression + ")"));
        }
        if (Math.abs(a.value) > EPSILON) {
            results.add(new NumberWithExpr(b.value / a.value, "(" + b.expression + " / " + a.expression + ")"));
        }

        return results;
    }

    public String findAnySolution(int[] numbers) {
        List<NumberWithExpr> list = new ArrayList<>();
        for (int n : numbers) {
            list.add(new NumberWithExpr(n, String.valueOf(n)));
        }
        foundSolution = null;
        findSolution(list);
        return foundSolution;
    }

    public GameResult validateAnswer(Card24 game, String answer) {
        game.stopTimer();
        game.setPlayerAnswer(answer);

        if (answer == null || answer.trim().isEmpty()) {
            game.setPassed(false);
            return new GameResult(false, "请输入答案！", game.getElapsedSeconds());
        }

        String trimmedAnswer = answer.trim();

        if (!CalcUtil.isValidExpression(trimmedAnswer)) {
            game.setPassed(false);
            return new GameResult(false, "表达式格式不合法！", game.getElapsedSeconds());
        }

        if (!CalcUtil.usesAllNumbers(trimmedAnswer, game.getNumbers())) {
            game.setPassed(false);
            return new GameResult(false, "必须使用且仅使用所有4个数字各一次！", game.getElapsedSeconds());
        }

        try {
            double result = CalcUtil.calculate(trimmedAnswer);
            if (Double.isNaN(result)) {
                game.setPassed(false);
                return new GameResult(false, "计算错误，除数不能为零！", game.getElapsedSeconds());
            }

            if (CalcUtil.is24(result)) {
                game.setPassed(true);
                return new GameResult(true, "恭喜，回答正确！用时 " + game.getElapsedSeconds() + " 秒", 
                        game.getElapsedSeconds());
            } else {
                game.setPassed(false);
                return new GameResult(false, String.format("计算结果为 %.2f，不是 24！", result), 
                        game.getElapsedSeconds());
            }
        } catch (Exception e) {
            game.setPassed(false);
            return new GameResult(false, "表达式计算错误：" + e.getMessage(), game.getElapsedSeconds());
        }
    }

    public String getHint(int[] numbers) {
        if (!hasSolution(numbers)) {
            return "这组数字无解（但游戏中不应出现这种情况）";
        }
        return findAnySolution(numbers);
    }

    public static class GameResult {
        private boolean success;
        private String message;
        private int elapsedSeconds;

        public GameResult(boolean success, String message, int elapsedSeconds) {
            this.success = success;
            this.message = message;
            this.elapsedSeconds = elapsedSeconds;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getElapsedSeconds() {
            return elapsedSeconds;
        }
    }
}
