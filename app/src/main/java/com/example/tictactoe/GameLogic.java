package com.example.tictactoe;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class GameLogic {
    private int[][] gameBoard;
    private int gameId = -1;
    public String[] playerNames = {"Player 1", "Player 2"};

    //row, col, line type
    private int[] winType = {-1, -1, -1};
    private Button playAgainBTN;
    private Button homeBTN;
    private TextView playerTurn;
    private int player = 1;
    GameLogic() {
        gameBoard = new int[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                gameBoard[r][c] = 0;
            }
        }
    }

    public boolean updateGameBoard(int row, int col){
        if (gameBoard[row-1][col-1] == 0){
            gameBoard[row-1][col-1] = player;

            if (player==1){
                //playerTurn.setText((playerNames[1]+"'s Turn"));
            }
            else {
               // playerTurn.setText((playerNames[0]+"'s Turn"));
            }

            return true;
        }
        else {
            return false;
        }
    }

    public boolean winnerCheck() {
        if (gameBoard == null) return false;
        boolean isWinner = false;

        // Kiểm tra hàng ngang
        for (int r = 0; r < 3; r++) {
            if (gameBoard[r][0] == gameBoard[r][1] && gameBoard[r][0] == gameBoard[r][2] && gameBoard[r][0] != 0) {
                winType = new int[]{r, 0, 1}; // Lưu kiểu chiến thắng
                isWinner = true;
                break;
            }
        }

        // Kiểm tra cột dọc
        for (int c = 0; c < 3; c++) {
            if (gameBoard[0][c] == gameBoard[1][c] && gameBoard[0][c] == gameBoard[2][c] && gameBoard[0][c] != 0) {
                winType = new int[]{0, c, 2}; // Lưu kiểu chiến thắng
                isWinner = true;
                break;
            }
        }

        // Kiểm tra đường chéo chính (từ trên trái đến dưới phải)
        if (gameBoard[0][0] == gameBoard[1][1] && gameBoard[0][0] == gameBoard[2][2] && gameBoard[0][0] != 0) {
            winType = new int[]{0, 0, 3};
            isWinner = true;
        }

        // Kiểm tra đường chéo phụ (từ dưới trái lên trên phải)
        if (gameBoard[2][0] == gameBoard[1][1] && gameBoard[2][0] == gameBoard[0][2] && gameBoard[2][0] != 0) {
            winType = new int[]{2, 0, 4};
            isWinner = true;
        }

        if (isWinner) {
            playAgainBTN.setVisibility(View.VISIBLE);
            homeBTN.setVisibility(View.VISIBLE);

            if (playerNames!= null && player > 0 && player <= playerNames.length) {
                //playerTurn.setText(playerNames[player - 1] + " is Winner!!!");
            } else {
                //playerTurn.setText("Invalid Player!");
            }
            winnerPlayer = player;
            return true;
        }

        // Kiểm tra nếu bàn cờ đầy mà không có người thắng
        boolean isBoardFull = true;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (gameBoard[r][c] == 0) {
                    isBoardFull = false;
                    break;
                }
            }
            if (!isBoardFull) break;
        }

        if (isBoardFull) {
            playAgainBTN.setVisibility(View.VISIBLE);
            homeBTN.setVisibility(View.VISIBLE);
            //playerTurn.setText("Tie Game!!!");
            winnerPlayer = 0;
            return true;
        }

        return false;
    }

    public void resetGame(){
        gameBoard = new int[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                gameBoard[r][c] = 0;

            }
        }

        winType = new int[]{-1,-1,-1};
        player = 1;
        playAgainBTN.setVisibility(View.GONE);
        homeBTN.setVisibility(View.GONE);
        winnerPlayer =0;
        //playerTurn.setText((playerNames[0]+"'s Turn"));

    }

    public void setPlayAgainBTN(Button playAgainBTN){
        this.playAgainBTN = playAgainBTN;
    }

    public void setHomeBTN(Button homeBTN) {
        this.homeBTN = homeBTN;
    }

    public void setPlayerTurn(TextView playerTurn) {
        this.playerTurn = playerTurn;
    }

    public void setPlayerNames(String[] playerNames) {
        //this.playerNames = playerNames;
        this.playerNames = new String[]{
                (playerNames[0] == null || playerNames[0].trim().isEmpty()) ? "Player 1": playerNames[0],
                (playerNames[0] == null || playerNames[1].trim().isEmpty()) ? "Player 2": playerNames[1]
        };
    }

    public int[][] getGameBoard(){
        return gameBoard;
    }

    public void setPlayer(int player) {
        this.player = player;
    }

    public int getPlayer() {
        return player;
    }

    public TextView getPlayerTurn() {
        return playerTurn;
    }

    public String[] getPlayerNames() {
        return playerNames;
    }

    private int winnerPlayer = 0; // 1, 2 hoặc 0 nếu hoà

    public int getWinnerPlayer() {
        return winnerPlayer;
    }


    public int[] getWinType(){
        return winType;
    }
}
