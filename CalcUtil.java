import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
            } else if (Character.isDigit(c) || isCardSymbol(c)) {
                while (i + 1 < expression.length() && 
                       (Character.isDigit(expression.charAt(i + 1)) || isCardSymbol(expression.charAt(i + 1)))) {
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

    private static boolean isCardSymbol(char c) {
        return c == 'A' || c == 'a' || 
               c == 'J' || c == 'j' || 
               c == 'Q' || c == 'q' || 
               c == 'K' || c == 'k';
    }

    public static boolean usesAllNumbers(String expression, int[] numbers) {
        if (expression == null || expression.trim().isEmpty()) {
            return false;
        }

        List<Integer> usedNumbers = parseNumbersFromExpression(expression);
        
        if (usedNumbers == null) {
            return false;
        }

        if (usedNumbers.size() != numbers.length) {
            return false;
        }

        List<Integer> expectedNumbers = new ArrayList<>();
        for (int n : numbers) {
            expectedNumbers.add(n);
        }

        Collections.sort(usedNumbers);
        Collections.sort(expectedNumbers);

        return usedNumbers.equals(expectedNumbers);
    }

    private static List<Integer> parseNumbersFromExpression(String expression) {
        List<Integer> numbers = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean lastTokenWasNumber = false;
        int parenCount = 0;

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            char prevChar = (i > 0) ? expression.charAt(i - 1) : '\0';

            if (Character.isDigit(c)) {
                currentToken.append(c);
                lastTokenWasNumber = false;
            } else if (isCardSymbol(c)) {
                currentToken.append(c);
                lastTokenWasNumber = false;
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (currentToken.length() > 0) {
                    Integer num = parseToken(currentToken.toString());
                    if (num == null) {
                        return null;
                    }
                    numbers.add(num);
                    currentToken.setLength(0);
                }

                if (c == '-') {
                    if (i == 0 || isOperatorContext(prevChar)) {
                        if (i + 1 < expression.length() && 
                            (Character.isDigit(expression.charAt(i + 1)) || isCardSymbol(expression.charAt(i + 1)))) {
                            return null;
                        }
                    }
                }
                lastTokenWasNumber = false;
            } else if (c == '(') {
                if (currentToken.length() > 0) {
                    Integer num = parseToken(currentToken.toString());
                    if (num == null) {
                        return null;
                    }
                    numbers.add(num);
                    currentToken.setLength(0);
                }
                parenCount++;
                lastTokenWasNumber = false;
            } else if (c == ')') {
                if (currentToken.length() > 0) {
                    Integer num = parseToken(currentToken.toString());
                    if (num == null) {
                        return null;
                    }
                    numbers.add(num);
                    currentToken.setLength(0);
                }
                parenCount--;
                lastTokenWasNumber = true;
            } else if (c == ' ') {
                if (currentToken.length() > 0) {
                    Integer num = parseToken(currentToken.toString());
                    if (num == null) {
                        return null;
                    }
                    numbers.add(num);
                    currentToken.setLength(0);
                }
            } else {
                return null;
            }
        }

        if (currentToken.length() > 0) {
            Integer num = parseToken(currentToken.toString());
            if (num == null) {
                return null;
            }
            numbers.add(num);
        }

        return numbers;
    }

    private static boolean isOperatorContext(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '(' || c == '\0';
    }

    private static Integer parseToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }

        String upperToken = token.toUpperCase();

        switch (upperToken) {
            case "A":
                return 1;
            case "J":
                return 11;
            case "Q":
                return 12;
            case "K":
                return 13;
            default:
                try {
                    int num = Integer.parseInt(token);
                    if (num < 1 || num > 13) {
                        return null;
                    }
                    return num;
                } catch (NumberFormatException e) {
                    return null;
                }
        }
    }

    public static double calculate(String expression) {
        String normalizedExpr = normalizeExpression(expression);
        return evaluatePostfix(infixToPostfix(normalizedExpr));
    }

    private static String normalizeExpression(String expression) {
        StringBuilder normalized = new StringBuilder();
        
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (isCardSymbol(c)) {
                int num = parseToken(String.valueOf(c));
                normalized.append(num);
            } else {
                normalized.append(c);
            }
        }
        
        return normalized.toString();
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
                    if (stack.size() < 2) {
                        return Double.NaN;
                    }
                    double b = stack.pop();
                    double a = stack.pop();
                    double result = applyOperator(a, b, token.charAt(0));
                    if (Double.isNaN(result)) {
                        return Double.NaN;
                    }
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
