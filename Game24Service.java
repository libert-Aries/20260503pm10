import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game24Service {
    private static final double EPSILON = 1e-6;
    private static final char[] OPERATORS = {'+', '-', '*', '/'};
    private static final Random random = new Random();

    private String currentSolution;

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
        List<Double> nums = new ArrayList<>();
        for (int n : numbers) {
            nums.add((double) n);
        }
        currentSolution = null;
        boolean result = findSolution(nums, "");
        return result;
    }

    private boolean findSolution(List<Double> nums, String expr) {
        if (nums.size() == 1) {
            if (Math.abs(nums.get(0) - 24.0) < EPSILON) {
                currentSolution = expr.isEmpty() ? String.valueOf(nums.get(0).intValue()) : expr;
                return true;
            }
            return false;
        }

        for (int i = 0; i < nums.size(); i++) {
            for (int j = 0; j < nums.size(); j++) {
                if (i == j) continue;

                double a = nums.get(i);
                double b = nums.get(j);

                List<Double> remaining = new ArrayList<>();
                for (int k = 0; k < nums.size(); k++) {
                    if (k != i && k != j) {
                        remaining.add(nums.get(k));
                    }
                }

                for (char op : OPERATORS) {
                    double result;
                    String newExpr;

                    if (op == '+') {
                        result = a + b;
                        if (expr.isEmpty()) {
                            newExpr = String.format("(%d + %d)", (int) Math.round(a), (int) Math.round(b));
                        } else {
                            newExpr = String.format("(%s + %d)", expr, (int) Math.round(b));
                        }
                    } else if (op == '-') {
                        result = a - b;
                        if (expr.isEmpty()) {
                            newExpr = String.format("(%d - %d)", (int) Math.round(a), (int) Math.round(b));
                        } else {
                            newExpr = String.format("(%s - %d)", expr, (int) Math.round(b));
                        }
                    } else if (op == '*') {
                        result = a * b;
                        if (expr.isEmpty()) {
                            newExpr = String.format("(%d * %d)", (int) Math.round(a), (int) Math.round(b));
                        } else {
                            newExpr = String.format("(%s * %d)", expr, (int) Math.round(b));
                        }
                    } else {
                        if (Math.abs(b) < EPSILON) continue;
                        result = a / b;
                        if (expr.isEmpty()) {
                            newExpr = String.format("(%d / %d)", (int) Math.round(a), (int) Math.round(b));
                        } else {
                            newExpr = String.format("(%s / %d)", expr, (int) Math.round(b));
                        }
                    }

                    List<Double> nextList = new ArrayList<>(remaining);
                    nextList.add(result);

                    String nextExpr;
                    if (expr.isEmpty()) {
                        nextExpr = String.format("(%d %c %d)", (int) Math.round(a), op, (int) Math.round(b));
                    } else {
                        nextExpr = String.format("(%s %c %d)", expr, op, (int) Math.round(b));
                    }

                    if (findSolution(nextList, nextExpr)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public String findAnySolution(int[] numbers) {
        List<Double> nums = new ArrayList<>();
        for (int n : numbers) {
            nums.add((double) n);
        }
        currentSolution = null;
        findSolutionWithExpr(nums, "");
        return currentSolution;
    }

    private boolean findSolutionWithExpr(List<Double> nums, String currentExpr) {
        if (nums.size() == 1) {
            if (Math.abs(nums.get(0) - 24.0) < EPSILON) {
                currentSolution = currentExpr;
                return true;
            }
            return false;
        }

        for (int i = 0; i < nums.size(); i++) {
            for (int j = 0; j < nums.size(); j++) {
                if (i == j) continue;

                double a = nums.get(i);
                double b = nums.get(j);
                int intA = (int) Math.round(a);
                int intB = (int) Math.round(b);

                List<Double> remaining = new ArrayList<>();
                for (int k = 0; k < nums.size(); k++) {
                    if (k != i && k != j) {
                        remaining.add(nums.get(k));
                    }
                }

                String[] possibleOps = {"+", "-", "*", "/"};
                for (String op : possibleOps) {
                    double result;
                    String newExpr;

                    if (currentExpr.isEmpty()) {
                        if (remaining.isEmpty()) {
                            newExpr = String.format("%d %s %d", intA, op, intB);
                        } else {
                            newExpr = String.format("(%d %s %d)", intA, op, intB);
                        }
                    } else {
                        if (remaining.isEmpty()) {
                            newExpr = String.format("%s %s %d", currentExpr, op, intB);
                        } else {
                            newExpr = String.format("(%s %s %d)", currentExpr, op, intB);
                        }
                    }

                    if (op.equals("+")) {
                        result = a + b;
                    } else if (op.equals("-")) {
                        result = a - b;
                    } else if (op.equals("*")) {
                        result = a * b;
                    } else {
                        if (Math.abs(b) < EPSILON) continue;
                        result = a / b;
                    }

                    List<Double> nextList = new ArrayList<>(remaining);
                    nextList.add(result);

                    if (findSolutionWithExpr(nextList, newExpr)) {
                        return true;
                    }
                }
            }
        }
        return false;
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
