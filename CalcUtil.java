import java.util.Stack;

public class CalcUtil {

    private static final double EPSILON = 1e-6;

    public static boolean isValidExpression(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return false;
        }
        expression = expression.trim();
        int parenBalance = 0;
        boolean lastWasOperator = true;
        boolean lastWasOpenParen = false;
        
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (c == ' ') {
                continue;
            }
            if (c == '(') {
                parenBalance++;
                lastWasOpenParen = true;
                lastWasOperator = true;
            } else if (c == ')') {
                parenBalance--;
                if (parenBalance < 0) {
                    return false;
                }
                lastWasOpenParen = false;
                lastWasOperator = false;
            } else if (isOperator(c)) {
                if (lastWasOperator && c != '-' && c != '+') {
                    return false;
                }
                lastWasOperator = true;
                lastWasOpenParen = false;
            } else if (Character.isDigit(c)) {
                while (i + 1 < expression.length() && Character.isDigit(expression.charAt(i + 1))) {
                    i++;
                }
                lastWasOperator = false;
                lastWasOpenParen = false;
            } else {
                return false;
            }
        }
        return parenBalance == 0 && !lastWasOperator;
    }

    public static boolean usesAllNumbers(String expression, int[] numbers) {
        String expr = expression.replaceAll("[+\\-*/()\\s]", " ");
        String[] tokens = expr.split("\\s+");
        java.util.List<Integer> usedNumbers = new java.util.ArrayList<>();
        
        for (String token : tokens) {
            if (!token.isEmpty()) {
                try {
                    int num = Integer.parseInt(token);
                    usedNumbers.add(num);
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        }
        
        if (usedNumbers.size() != numbers.length) {
            return false;
        }
        
        java.util.List<Integer> expectedNumbers = new java.util.ArrayList<>();
        for (int n : numbers) {
            expectedNumbers.add(n);
        }
        
        java.util.Collections.sort(usedNumbers);
        java.util.Collections.sort(expectedNumbers);
        
        return usedNumbers.equals(expectedNumbers);
    }

    public static double calculate(String expression) {
        return evaluatePostfix(infixToPostfix(expression));
    }

    public static boolean is24(double result) {
        return Math.abs(result - 24.0) < EPSILON;
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private static int precedence(char op) {
        if (op == '+' || op == '-') {
            return 1;
        }
        if (op == '*' || op == '/') {
            return 2;
        }
        return 0;
    }

    private static String infixToPostfix(String expression) {
        Stack<Character> stack = new Stack<>();
        StringBuilder postfix = new StringBuilder();
        expression = expression.replaceAll("\\s+", "");
        
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            
            if (Character.isDigit(c)) {
                while (i < expression.length() && Character.isDigit(expression.charAt(i))) {
                    postfix.append(expression.charAt(i));
                    i++;
                }
                postfix.append(' ');
                i--;
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty()) {
                    stack.pop();
                }
            } else if (isOperator(c)) {
                if (c == '-' && (i == 0 || expression.charAt(i - 1) == '(' || isOperator(expression.charAt(i - 1)))) {
                    postfix.append('0').append(' ');
                }
                while (!stack.isEmpty() && stack.peek() != '(' && 
                       precedence(stack.peek()) >= precedence(c)) {
                    postfix.append(stack.pop()).append(' ');
                }
                stack.push(c);
            }
        }
        
        while (!stack.isEmpty()) {
            postfix.append(stack.pop()).append(' ');
        }
        
        return postfix.toString().trim();
    }

    private static double evaluatePostfix(String postfix) {
        Stack<Double> stack = new Stack<>();
        String[] tokens = postfix.split("\\s+");
        
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            try {
                double num = Double.parseDouble(token);
                stack.push(num);
            } catch (NumberFormatException e) {
                if (isOperator(token.charAt(0))) {
                    double b = stack.pop();
                    double a = stack.pop();
                    double result = applyOperator(a, b, token.charAt(0));
                    stack.push(result);
                }
            }
        }
        
        return stack.isEmpty() ? 0 : stack.pop();
    }

    private static double applyOperator(double a, double b, char op) {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (Math.abs(b) < EPSILON) {
                    return Double.NaN;
                }
                return a / b;
            default:
                return 0;
        }
    }
}
