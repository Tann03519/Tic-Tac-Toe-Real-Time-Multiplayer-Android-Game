package com.example.tictactoe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotPlayer {

    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    private Difficulty difficulty;

    public BotPlayer(Difficulty difficulty){
        this.difficulty = difficulty;
    }

    public int[] getBotMove(int[][] board){
        switch (difficulty){
            case EASY:
                return getRandomMove(board);
            case MEDIUM:
                return getMediumMove(board);
            case HARD:
                return getBestMove(board); // minimax
            default:
                return getRandomMove(board);
        }
    }

    // EASY — chọn ngẫu nhiên
    private int[] getRandomMove(int[][] board) {
        List<int[]> emptyCells = new ArrayList<>();
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (board[r][c] == 0)
                    emptyCells.add(new int[]{r, c});

        if (emptyCells.isEmpty()) return null;
        return emptyCells.get(new Random().nextInt(emptyCells.size()));
    }

    // MEDIUM — thắng nếu có thể, nếu không thì chặn
    private int[] getMediumMove(int[][] board) {
        // AI là player 2
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (board[r][c] == 0) {
                    // Thử thắng
                    board[r][c] = 2;
                    if (isWinning(board, 2)) {
                        board[r][c] = 0;
                        return new int[]{r, c};
                    }
                    board[r][c] = 0;
                }

        // Thử chặn người chơi
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (board[r][c] == 0) {
                    board[r][c] = 1;
                    if (isWinning(board, 1)) {
                        board[r][c] = 0;
                        return new int[]{r, c};
                    }
                    board[r][c] = 0;
                }

        return getRandomMove(board);
    }

    // HARD — minimax
    private int[] getBestMove(int[][] board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == 0) {
                    board[r][c] = 2; // bot
                    int score = minimax(board, false);
                    board[r][c] = 0;
                    if (score > bestScore) {
                        bestScore = score;
                        bestMove = new int[]{r, c};
                    }
                }
            }
        }

        return bestMove;
    }

    private int minimax(int[][] board, boolean isMaximizing) {
        Integer winner = checkWinner(board);
        if (winner != null) {
            if (winner == 2) return 1;
            else if (winner == 1) return -1;
            else return 0;
        }

        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 3; c++)
                    if (board[r][c] == 0) {
                        board[r][c] = 2;
                        bestScore = Math.max(bestScore, minimax(board, false));
                        board[r][c] = 0;
                    }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 3; c++)
                    if (board[r][c] == 0) {
                        board[r][c] = 1;
                        bestScore = Math.min(bestScore, minimax(board, true));
                        board[r][c] = 0;
                    }
            return bestScore;
        }
    }

    // Kiểm tra thắng
    private boolean isWinning(int[][] board, int player) {
        for (int i = 0; i < 3; i++)
            if ((board[i][0] == player && board[i][1] == player && board[i][2] == player) ||
                    (board[0][i] == player && board[1][i] == player && board[2][i] == player))
                return true;
        return (board[0][0] == player && board[1][1] == player && board[2][2] == player) ||
                (board[0][2] == player && board[1][1] == player && board[2][0] == player);
    }

    // Trả về 1 nếu bot thắng, -1 nếu người thắng, 0 nếu hòa, null nếu chưa kết thúc
    private Integer checkWinner(int[][] board) {
        if (isWinning(board, 1)) return 1;
        if (isWinning(board, 2)) return 2;

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (board[r][c] == 0)
                    return null; // còn nước đi

        return 0; // hòa
    }
}
