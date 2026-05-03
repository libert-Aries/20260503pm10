import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.Timer;

public class Game24GUI extends JFrame {
    private static final String DEFAULT_PLAYER = "玩家";
    
    private Card24 currentGame;
    private Game24Service gameService;
    private Card24.Difficulty currentDifficulty;
    private String playerName;
    
    private Timer gameTimer;
    private Timer updateTimer;
    private int timeRemaining;
    
    private JLabel[] cardLabels;
    private JLabel timerLabel;
    private JLabel statusLabel;
    private JTextField answerField;
    private JComboBox<Card24.Difficulty> difficultyCombo;
    private JTable leaderboardTable;
    private DefaultTableModel tableModel;
    private JLabel streakLabel;
    private JLabel statsLabel;
    
    private JButton submitButton;
    private JButton newGameButton;
    private JButton hintButton;
    private JButton exportButton;

    public Game24GUI() {
        this.playerName = DEFAULT_PLAYER;
        this.gameService = new Game24Service();
        this.currentDifficulty = Card24.Difficulty.MEDIUM;
        
        initializeUI();
        startNewGame();
    }

    private void initializeUI() {
        setTitle("24点卡牌游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        
        setLayout(new BorderLayout(10, 10));
        
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
        add(createEastPanel(), BorderLayout.EAST);
        
        updatePlayerStats();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("🎴 24点卡牌游戏", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        titleLabel.setForeground(new Color(70, 130, 180));
        titlePanel.add(titleLabel);
        
        JPanel settingsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        
        JLabel nameLabel = new JLabel("玩家名:");
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JTextField nameField = new JTextField(playerName, 10);
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        nameField.addActionListener(e -> {
            playerName = nameField.getText().trim();
            if (playerName.isEmpty()) {
                playerName = DEFAULT_PLAYER;
                nameField.setText(playerName);
            }
            updatePlayerStats();
        });
        
        JLabel diffLabel = new JLabel("难度:");
        diffLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        difficultyCombo = new JComboBox<>(Card24.Difficulty.values());
        difficultyCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        difficultyCombo.setSelectedItem(currentDifficulty);
        difficultyCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Card24.Difficulty) {
                    Card24.Difficulty diff = (Card24.Difficulty) value;
                    setText(String.format("%s (%ds)", diff.getDescription(), diff.getTimeLimit()));
                }
                return this;
            }
        });
        difficultyCombo.addActionListener(e -> {
            currentDifficulty = (Card24.Difficulty) difficultyCombo.getSelectedItem();
        });
        
        timerLabel = new JLabel("⏱ 时间: --", JLabel.CENTER);
        timerLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        timerLabel.setForeground(new Color(220, 20, 60));
        
        statsLabel = new JLabel("", JLabel.CENTER);
        statsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(100, 100, 100));
        
        streakLabel = new JLabel("🔥 连胜: 0", JLabel.CENTER);
        streakLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        streakLabel.setForeground(new Color(255, 140, 0));
        
        settingsPanel.add(nameLabel);
        settingsPanel.add(nameField);
        settingsPanel.add(Box.createHorizontalStrut(20));
        settingsPanel.add(diffLabel);
        settingsPanel.add(difficultyCombo);
        settingsPanel.add(Box.createHorizontalStrut(20));
        settingsPanel.add(timerLabel);
        settingsPanel.add(Box.createHorizontalStrut(20));
        settingsPanel.add(streakLabel);
        
        JPanel statsPanel = new JPanel();
        statsPanel.add(statsLabel);
        
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(settingsPanel, BorderLayout.CENTER);
        topPanel.add(statsPanel, BorderLayout.SOUTH);
        
        return topPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        cardLabels = new JLabel[4];
        for (int i = 0; i < 4; i++) {
            cardLabels[i] = createCardLabel("?");
            cardsPanel.add(cardLabels[i]);
        }
        
        JPanel answerPanel = new JPanel(new BorderLayout(10, 10));
        answerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel promptLabel = new JLabel("请输入算式 (使用 + - * / 和括号):", JLabel.CENTER);
        promptLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        answerField = new JTextField();
        answerField.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        answerField.setHorizontalAlignment(JTextField.CENTER);
        answerField.addActionListener(e -> submitAnswer());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        submitButton = new JButton("提交答案");
        submitButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        submitButton.addActionListener(e -> submitAnswer());
        
        newGameButton = new JButton("新游戏");
        newGameButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        newGameButton.addActionListener(e -> startNewGame());
        
        hintButton = new JButton("提示");
        hintButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        hintButton.addActionListener(e -> showHint());
        
        buttonPanel.add(submitButton);
        buttonPanel.add(newGameButton);
        buttonPanel.add(hintButton);
        
        answerPanel.add(promptLabel, BorderLayout.NORTH);
        answerPanel.add(answerField, BorderLayout.CENTER);
        answerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        statusLabel = new JLabel("欢迎来到24点游戏！", JLabel.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(answerPanel, BorderLayout.CENTER);
        centerPanel.add(statusLabel, BorderLayout.SOUTH);
        
        return centerPanel;
    }

    private JLabel createCardLabel(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 36));
        label.setPreferredSize(new Dimension(100, 140));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        
        Border outerBorder = BorderFactory.createLineBorder(new Color(180, 180, 180), 2);
        Border innerBorder = BorderFactory.createEmptyBorder(10, 10, 10, 10);
        label.setBorder(BorderFactory.createCompoundBorder(outerBorder, innerBorder));
        
        label.setForeground(new Color(50, 50, 50));
        return label;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        
        JLabel hintLabel = new JLabel("提示: 使用括号改变顺序，支持 A=1, J=11, Q=12, K=13 输入，例如: (A + 3) * (8 - 4) = 24", JLabel.CENTER);
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        hintLabel.setForeground(new Color(120, 120, 120));
        
        bottomPanel.add(hintLabel, BorderLayout.CENTER);
        
        return bottomPanel;
    }

    private JPanel createEastPanel() {
        JPanel eastPanel = new JPanel(new BorderLayout(10, 10));
        eastPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        eastPanel.setPreferredSize(new Dimension(250, 0));
        
        JLabel leaderTitle = new JLabel("🏆 排行榜", JLabel.CENTER);
        leaderTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        
        String[] columnNames = {"排名", "玩家", "正确率"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        leaderboardTable = new JTable(tableModel);
        leaderboardTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        leaderboardTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        leaderboardTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        
        exportButton = new JButton("导出排行榜");
        exportButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        exportButton.addActionListener(e -> {
            RankDataUtil.exportLeaderboardToText();
            JOptionPane.showMessageDialog(this, "排行榜已导出到 leaderboard.txt 文件");
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(exportButton);
        
        eastPanel.add(leaderTitle, BorderLayout.NORTH);
        eastPanel.add(scrollPane, BorderLayout.CENTER);
        eastPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        updateLeaderboard();
        
        return eastPanel;
    }

    private void startNewGame() {
        stopTimers();
        
        currentGame = gameService.generateNewGame(currentDifficulty);
        timeRemaining = currentDifficulty.getTimeLimit();
        
        updateCardDisplay();
        answerField.setText("");
        answerField.requestFocus();
        statusLabel.setText("新游戏开始！快速计算这四个数字如何得到24！");
        statusLabel.setForeground(new Color(70, 130, 180));
        
        startTimers();
        updatePlayerStats();
        updateLeaderboard();
    }

    private void updateCardDisplay() {
        int[] numbers = currentGame.getNumbers();
        for (int i = 0; i < 4; i++) {
            String cardText = getCardDisplayText(numbers[i]);
            cardLabels[i].setText(cardText);
            
            if (numbers[i] == 1 || numbers[i] == 11 || numbers[i] == 12 || numbers[i] == 13) {
                cardLabels[i].setForeground(new Color(220, 20, 60));
            } else {
                cardLabels[i].setForeground(new Color(50, 50, 50));
            }
        }
    }

    private String getCardDisplayText(int num) {
        switch (num) {
            case 1:
                return "A";
            case 11:
                return "J";
            case 12:
                return "Q";
            case 13:
                return "K";
            default:
                return String.valueOf(num);
        }
    }

    private void startTimers() {
        updateTimer = new Timer(100, e -> updateTimerDisplay());
        updateTimer.start();
        
        gameTimer = new Timer(1000, e -> checkTimeUp());
        gameTimer.start();
    }

    private void stopTimers() {
        if (updateTimer != null) {
            updateTimer.stop();
            updateTimer = null;
        }
        if (gameTimer != null) {
            gameTimer.stop();
            gameTimer = null;
        }
    }

    private void updateTimerDisplay() {
        if (currentGame != null) {
            int remaining = currentGame.getRemainingSeconds();
            timerLabel.setText(String.format("⏱ 时间: %ds", remaining));
            
            if (remaining <= 10) {
                timerLabel.setForeground(new Color(220, 20, 60));
            } else if (remaining <= 20) {
                timerLabel.setForeground(new Color(255, 140, 0));
            } else {
                timerLabel.setForeground(new Color(34, 139, 34));
            }
        }
    }

    private void checkTimeUp() {
        if (currentGame != null && currentGame.isTimeUp()) {
            stopTimers();
            currentGame.stopTimer();
            currentGame.setPassed(false);
            
            RankDataUtil.updatePlayerStats(playerName, false, currentGame.getElapsedTime());
            
            statusLabel.setText("时间到！正确答案可能是: " + gameService.getHint(currentGame.getNumbers()));
            statusLabel.setForeground(new Color(220, 20, 60));
            
            updatePlayerStats();
            updateLeaderboard();
            
            JOptionPane.showMessageDialog(this, 
                "时间到！本轮游戏结束。\n点击'新游戏'继续挑战！", 
                "时间耗尽", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void submitAnswer() {
        if (currentGame == null) {
            return;
        }
        
        stopTimers();
        
        String answer = answerField.getText().trim();
        Game24Service.GameResult result = gameService.validateAnswer(currentGame, answer);
        
        if (result.isSuccess()) {
            statusLabel.setText("✅ " + result.getMessage());
            statusLabel.setForeground(new Color(34, 139, 34));
            
            RankDataUtil.updatePlayerStats(playerName, true, currentGame.getElapsedTime());
            
            JOptionPane.showMessageDialog(this, 
                "恭喜，回答正确！\n用时: " + result.getElapsedSeconds() + " 秒", 
                "正确！", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            statusLabel.setText("❌ " + result.getMessage());
            statusLabel.setForeground(new Color(220, 20, 60));
            
            RankDataUtil.updatePlayerStats(playerName, false, currentGame.getElapsedTime());
            
            String hint = gameService.getHint(currentGame.getNumbers());
            JOptionPane.showMessageDialog(this, 
                result.getMessage() + "\n\n提示: 一种正确解法是: " + hint, 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        updatePlayerStats();
        updateLeaderboard();
    }

    private void showHint() {
        if (currentGame == null) {
            return;
        }
        
        String hint = gameService.getHint(currentGame.getNumbers());
        JOptionPane.showMessageDialog(this, 
            "💡 提示: 一种正确解法是:\n" + hint, 
            "提示", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void updatePlayerStats() {
        RankDataUtil.PlayerStats stats = RankDataUtil.getPlayerStats(playerName);
        statsLabel.setText(String.format("总题数: %d | 正确: %d | 正确率: %.1f%%", 
            stats.getTotalGames(), stats.getCorrectGames(), stats.getAccuracy()));
        streakLabel.setText(String.format("🔥 连胜: %d / 最佳: %d", 
            stats.getCurrentStreak(), stats.getBestStreak()));
    }

    private void updateLeaderboard() {
        tableModel.setRowCount(0);
        List<RankDataUtil.PlayerStats> leaderboard = RankDataUtil.getLeaderboard();
        
        for (int i = 0; i < leaderboard.size() && i < 10; i++) {
            RankDataUtil.PlayerStats p = leaderboard.get(i);
            Object[] row = {
                i + 1,
                p.getPlayerName(),
                String.format("%.1f%%", p.getAccuracy())
            };
            tableModel.addRow(row);
        }
    }
}
