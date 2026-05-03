import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("        24点卡牌游戏");
        System.out.println("========================================");
        System.out.println();
        System.out.println("游戏规则:");
        System.out.println("  1. 系统随机发放4张牌（数字1~13）");
        System.out.println("  2. 每张牌对应一个数字: A=1, J=11, Q=12, K=13");
        System.out.println("  3. 使用 + - * / 和括号进行运算");
        System.out.println("  4. 每张牌必须使用且只能使用一次");
        System.out.println("  5. 计算结果必须等于24");
        System.out.println();
        System.out.println("难度设置:");
        System.out.println("  简单: 60秒");
        System.out.println("  中等: 45秒 (默认)");
        System.out.println("  困难: 30秒");
        System.out.println();
        System.out.println("正在启动GUI界面...");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("使用默认界面风格");
        }

        SwingUtilities.invokeLater(() -> {
            Game24GUI gui = new Game24GUI();
            gui.setVisible(true);
            System.out.println("游戏界面已启动！");
        });
    }
}
