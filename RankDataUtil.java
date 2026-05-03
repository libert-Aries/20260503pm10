import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class RankDataUtil {
    private static final String DATA_FILE = "game_stats.dat";
    private static final String RANK_FILE = "leaderboard.txt";

    public static class PlayerStats implements Comparable<PlayerStats>, Serializable {
        private static final long serialVersionUID = 1L;
        private String playerName;
        private int totalGames;
        private int correctGames;
        private long totalTime;
        private int bestStreak;
        private int currentStreak;
        private Date lastPlayed;

        public PlayerStats(String playerName) {
            this.playerName = playerName;
            this.totalGames = 0;
            this.correctGames = 0;
            this.totalTime = 0;
            this.bestStreak = 0;
            this.currentStreak = 0;
            this.lastPlayed = new Date();
        }

        public double getAccuracy() {
            if (totalGames == 0) return 0.0;
            return (double) correctGames / totalGames * 100;
        }

        public double getAverageTime() {
            if (correctGames == 0) return 0.0;
            return (double) totalTime / correctGames / 1000;
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getTotalGames() {
            return totalGames;
        }

        public void setTotalGames(int totalGames) {
            this.totalGames = totalGames;
        }

        public int getCorrectGames() {
            return correctGames;
        }

        public void setCorrectGames(int correctGames) {
            this.correctGames = correctGames;
        }

        public long getTotalTime() {
            return totalTime;
        }

        public void setTotalTime(long totalTime) {
            this.totalTime = totalTime;
        }

        public int getBestStreak() {
            return bestStreak;
        }

        public void setBestStreak(int bestStreak) {
            this.bestStreak = bestStreak;
        }

        public int getCurrentStreak() {
            return currentStreak;
        }

        public void setCurrentStreak(int currentStreak) {
            this.currentStreak = currentStreak;
        }

        public Date getLastPlayed() {
            return lastPlayed;
        }

        public void setLastPlayed(Date lastPlayed) {
            this.lastPlayed = lastPlayed;
        }

        public void incrementTotal() {
            this.totalGames++;
            this.lastPlayed = new Date();
        }

        public void recordCorrect(long timeMs) {
            this.correctGames++;
            this.totalTime += timeMs;
            this.currentStreak++;
            if (this.currentStreak > this.bestStreak) {
                this.bestStreak = this.currentStreak;
            }
        }

        public void resetStreak() {
            this.currentStreak = 0;
        }

        @Override
        public int compareTo(PlayerStats other) {
            if (this.correctGames != other.correctGames) {
                return other.correctGames - this.correctGames;
            }
            if (Math.abs(this.getAccuracy() - other.getAccuracy()) > 0.01) {
                return Double.compare(other.getAccuracy(), this.getAccuracy());
            }
            if (this.totalGames != other.totalGames) {
                return other.totalGames - this.totalGames;
            }
            return this.playerName.compareTo(other.playerName);
        }

        @Override
        public String toString() {
            return String.format("%s | 总题数:%d | 正确:%d | 正确率:%.1f%% | 平均耗时:%.1fs | 最佳连胜:%d",
                    playerName, totalGames, correctGames, getAccuracy(), getAverageTime(), bestStreak);
        }
    }

    public static Map<String, PlayerStats> loadAllStats() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return new LinkedHashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            @SuppressWarnings("unchecked")
            Map<String, PlayerStats> stats = (Map<String, PlayerStats>) ois.readObject();
            return stats;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("加载数据失败: " + e.getMessage());
            return new LinkedHashMap<>();
        }
    }

    public static void saveAllStats(Map<String, PlayerStats> stats) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(stats);
        } catch (IOException e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }

    public static PlayerStats getPlayerStats(String playerName) {
        Map<String, PlayerStats> stats = loadAllStats();
        return stats.computeIfAbsent(playerName, k -> new PlayerStats(playerName));
    }

    public static void updatePlayerStats(String playerName, boolean correct, long timeMs) {
        Map<String, PlayerStats> stats = loadAllStats();
        PlayerStats playerStats = stats.computeIfAbsent(playerName, k -> new PlayerStats(playerName));
        
        playerStats.incrementTotal();
        if (correct) {
            playerStats.recordCorrect(timeMs);
        } else {
            playerStats.resetStreak();
        }
        
        saveAllStats(stats);
    }

    public static List<PlayerStats> getLeaderboard() {
        Map<String, PlayerStats> stats = loadAllStats();
        List<PlayerStats> list = new ArrayList<>(stats.values());
        Collections.sort(list);
        return list;
    }

    public static void exportLeaderboardToText() {
        List<PlayerStats> leaderboard = getLeaderboard();
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(RANK_FILE), StandardCharsets.UTF_8))) {
            
            writer.write("========================================");
            writer.newLine();
            writer.write("          24点游戏排行榜");
            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.newLine();
            
            if (leaderboard.isEmpty()) {
                writer.write("暂无数据");
                writer.newLine();
            } else {
                for (int i = 0; i < leaderboard.size(); i++) {
                    PlayerStats p = leaderboard.get(i);
                    writer.write(String.format("第%d名: %s", i + 1, p.getPlayerName()));
                    writer.newLine();
                    writer.write(String.format("  总题数: %d, 正确: %d, 正确率: %.1f%%",
                            p.getTotalGames(), p.getCorrectGames(), p.getAccuracy()));
                    writer.newLine();
                    writer.write(String.format("  平均耗时: %.1fs, 最佳连胜: %d",
                            p.getAverageTime(), p.getBestStreak()));
                    writer.newLine();
                    writer.write("----------------------------------------");
                    writer.newLine();
                }
            }
            
            writer.write("========================================");
            writer.newLine();
            System.out.println("排行榜已导出到: " + RANK_FILE);
            
        } catch (IOException e) {
            System.err.println("导出排行榜失败: " + e.getMessage());
        }
    }

    public static void resetPlayerStats(String playerName) {
        Map<String, PlayerStats> stats = loadAllStats();
        stats.remove(playerName);
        saveAllStats(stats);
    }

    public static void clearAllStats() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            file.delete();
        }
    }
}
