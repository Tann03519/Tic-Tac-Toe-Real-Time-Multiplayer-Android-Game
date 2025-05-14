package com.example.tictactoe;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.ktx.Firebase;

import java.util.HashMap;
import java.util.Map;

public class TicTacToeBoard extends View {

    private int localPlayer = 1;
    private String roomCode = null;
    private boolean isOnline = false;
    private boolean isVsBot = false;
    private BotPlayer botPlayer;
    private boolean isGameReady = false;
    private boolean hasWinner = false;
    private final int boardColor;
    private final int XColor;
    private final int OColor;
    private final int WinningLineColor;


    private boolean winningLine = false;
    private int cellSize = getWidth()/3;

    private final Paint paint = new Paint();

    private final GameLogic game;

    public TicTacToeBoard(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        game = new GameLogic();

        TypedArray a = context.getTheme().obtainStyledAttributes(attrs,
                R.styleable.TicTacToeBoard, 0,0);

        try {
            boardColor = a.getInteger(R.styleable.TicTacToeBoard_boardColor, 0);
            XColor = a.getInteger(R.styleable.TicTacToeBoard_XColor, 0);
            OColor = a.getInteger(R.styleable.TicTacToeBoard_OColor, 0);
            WinningLineColor = a.getInteger(R.styleable.TicTacToeBoard_WinningLineColor, 0);
        } finally {
            a.recycle();
        }
    }

    @Override
    protected void onMeasure(int width, int height){
        super.onMeasure(width,height);

        int dimensions = Math.min(getMeasuredWidth(), getMeasuredHeight());
        cellSize = dimensions/3;


        setMeasuredDimension(dimensions, dimensions);
    }

    @Override
    protected void onDraw(Canvas canvas){
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);

        drawGameBoard(canvas);

        drawMarkers(canvas);

        if (winningLine){
            paint.setColor(WinningLineColor);
            drawWinningLine(canvas);
        }
    }



    @Override
    public boolean onTouchEvent(MotionEvent event){

        if (!isGameReady) {
            Toast.makeText(getContext(), "Waiting for opponent...", Toast.LENGTH_SHORT).show();
            return true;
        }

        float x = event.getX();
        float y =event.getY();

        int action = event.getAction();

        if (action == MotionEvent.ACTION_DOWN){
            int row = (int) Math.ceil(y/cellSize);
            int col = (int) Math.ceil(x/cellSize);

//            if (!winningLine){
//                if (game.updateGameBoard(row,col)){
//                    invalidate();
//
//                    if (isOnline && roomCode != null){
//                        DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
//                                .getReference("games").child(roomCode);
//
//                        Map<String, Object> move = new HashMap<>();
//                        move.put("row", row);
//                        move.put("col", col);
//                        move.put("player", game.getPlayer());
//                        roomRef.child("lastMove").setValue(move);
//                    }
//
//                    if (game.winnerCheck()){
//                        winningLine = true;
//                        invalidate();
//                    }
//
////                    if (game.getPlayer() % 2 == 0){
////                        game.setPlayer(game.getPlayer()-1);
////                    }
////                    else {
////                        game.setPlayer(game.getPlayer()+1);
////                    }
//                    game.setPlayer((game.getPlayer() == 1) ? 2 : 1);
//
//                }
//            }
            if (isOnline && roomCode!=null){
                DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                                .getReference("games").child(roomCode);

                roomRef.child("turn").get().addOnSuccessListener(snapshot -> {
                    Long turn = snapshot.getValue(Long.class);

                    if (turn != null && turn == localPlayer) {
                        // ✅ Đúng lượt → xử lý đánh
                        processMove(row, col);
                    } else {
                        // ❌ Không đúng lượt → báo lỗi
                        Toast.makeText(getContext(), "Not your turn!", Toast.LENGTH_SHORT).show();
                    }
                });
                return true;
            }
            if (!isOnline && !winningLine){
                processMove(row, col);
            }
            //invalidate();

            return true;
        }
        return false;
    }

    private void processMove(int row, int col) {
        if (!winningLine && game.updateGameBoard(row, col)) {
            invalidate();

            if (isOnline && roomCode != null) {
                DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                        .getReference("games").child(roomCode);

                // Gửi nước đi lên Firebase
                Map<String, Object> move = new HashMap<>();
                move.put("row", row);
                move.put("col", col);
                move.put("player", game.getPlayer());
                roomRef.child("lastMove").setValue(move);

                // Đổi lượt trên Firebase
                int nextTurn = (game.getPlayer() == 1) ? 2 : 1;
                roomRef.child("turn").setValue(nextTurn);
            }

            if (game.winnerCheck()) {
                winningLine = true;
                hasWinner = true;
                invalidate();

                if (isOnline && roomCode != null && game.getWinnerPlayer() >= 0){
                    DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                            .getReference("games").child(roomCode);

                    roomRef.child("winner").setValue(game.getWinnerPlayer());
                }

                TextView playerTurn = game.getPlayerTurn();
                String[] names = game.getPlayerNames();
                if (playerTurn != null && names != null) {
                    int winner = game.getWinnerPlayer(); // cần thêm getter này
                    if (winner > 0) {
                        playerTurn.setText(names[winner - 1] + " is Winner!!!");
                    } else {
                        playerTurn.setText("Tie Game!!!");
                    }
                }
                return;
            }

            // Đổi lượt local
            game.setPlayer((game.getPlayer() == 1) ? 2 : 1);
            updatePlayerTurnDisplay();

            //doi luot vsBot
            if (!isOnline && isVsBot && game.getPlayer()==2 && !hasWinner){
                postDelayed(()->{
                    int[] botMove = botPlayer.getBotMove(game.getGameBoard());
                    if (botMove != null && botMove[0] >= 0 && botMove[1] >= 0){
                        processMove(botMove[0]+1, botMove[1]+1);
                    }
                    else{
                        if (game.winnerCheck()){
                            winningLine = true;
                            hasWinner = true;
                            invalidate();
                        }
                    }
                }, 500);
            }
        }
    }

    private void drawGameBoard(Canvas canvas) {
        paint.setColor(boardColor);
        paint.setStrokeWidth(16);

        for (int c=1; c<3; c++){
            canvas.drawLine(cellSize*c, 0, cellSize*c, canvas.getWidth(), paint);
        }
        for (int r=1; r<3; r++){
            canvas.drawLine(0, cellSize*r, canvas.getWidth(), cellSize*r ,paint);
        }
    }

    private void drawMarkers(Canvas canvas) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (game.getGameBoard()[r][c] != 0){
                    if (game.getGameBoard()[r][c] == 1){
                        drawX(canvas, r,c);
                    }
                    else {
                        drawO(canvas, r,c);
                    }
                }
            }
        }
    }
    private void drawX(Canvas canvas, int row, int col){
        paint.setColor(XColor);

        canvas.drawLine((float)((col+1)*cellSize - cellSize*0.2),
                        (float) (row*cellSize + cellSize*0.2),
                        (float) (col*cellSize + cellSize*0.2),
                        (float) ((row+1)*cellSize - cellSize*0.2),
                        paint);

        canvas.drawLine((float) (col*cellSize + cellSize*0.2),
                        (float) (row*cellSize + cellSize*0.2),
                        (float) ((col+1)*cellSize - cellSize*0.2),
                        (float) ((row+1)*cellSize -cellSize*0.2),
                        paint);
    }

    private void drawO(Canvas canvas, int row, int col){
        paint.setColor(OColor);

        canvas.drawOval((float) (col*cellSize + cellSize*0.2),
                        (float) (row*cellSize + cellSize*0.2),
                        (float) ((col*cellSize + cellSize) - cellSize*0.2),
                        (float) ((row*cellSize + cellSize) - cellSize*0.2),
                        paint);
    }

    private void drawHorizontalLine(Canvas canvas, int row, int col){
        canvas.drawLine(col, row*cellSize + (float)cellSize/2,
                cellSize*3, row*cellSize+ (float)cellSize/2,
                paint);
    }

    private void drawVerticalLine(Canvas canvas, int row, int col){
        canvas.drawLine(col*cellSize + (float)cellSize/2, row,
                col*cellSize + (float)cellSize/2, cellSize*3,
                paint);
    }

    private void drawDiagonalLinePos(Canvas canvas){
        canvas.drawLine(0,cellSize*3,
                cellSize*3, 0,
                paint);
    }

    private void drawDiagonalLineNeg(Canvas canvas){
        canvas.drawLine(0,0,
                cellSize*3, cellSize*3,
                paint);
    }

    private void drawWinningLine(Canvas canvas){
        int row = game.getWinType()[0];
        int col = game.getWinType()[1];

        switch (game.getWinType()[2]){
            case 1: drawHorizontalLine(canvas, row, col);
            break;

            case 2: drawVerticalLine(canvas, row, col);
            break;

            case 3: drawDiagonalLineNeg(canvas);
            break;

            case 4: drawDiagonalLinePos(canvas);
            break;

            default: break;
        }
    }

    //
    public void setUpGame(Button playAgain, Button home, TextView playerDisplay, String[] names, String roomCode, boolean isOnline, int localPlayer){
        game.setPlayAgainBTN(playAgain);
        game.setHomeBTN(home);
        game.setPlayerTurn(playerDisplay);
        game.setPlayerNames(names);

        this.roomCode = roomCode;
        this.isOnline = isOnline;
        this.localPlayer = localPlayer;

        if (!isOnline){
            isGameReady = true;
            updatePlayerTurnDisplay();
        }
    }

    //hien thi doi luot
    public void updatePlayerTurnDisplay() {
        if (hasWinner) return;

        TextView playerTurn = game.getPlayerTurn();
        if (!isGameReady && playerTurn != null && roomCode != null) {
            playerTurn.setText("Room ID: " + roomCode);
            return;
        }

        String[] names = game.getPlayerNames();
        int currentPlayer = game.getPlayer();

        if (playerTurn != null && names != null && names.length == 2) {
            playerTurn.setText(names[currentPlayer - 1] + "'s Turn");
        }
    }


    public void setGameReady(boolean ready){
        this.isGameReady = ready;
    }
    public void remoteMove(int row, int col, int player){

        if (player == localPlayer){
            return;
        }

        game.setPlayer(player);

        boolean updated = game.updateGameBoard(row, col);

        //if (game.updateGameBoard(row,col)){
        if (updated){
            invalidate();

            if (game.winnerCheck()){
                winningLine = true;
                hasWinner = true;
                invalidate();

                TextView playerTurn = game.getPlayerTurn();
                String[] names = game.getPlayerNames();

                if (playerTurn != null && names != null) {
                    int winner = game.getWinnerPlayer();
                    if (winner > 0) {
                        playerTurn.setText(names[winner - 1] + " is Winner!!!");
                    } else {
                        playerTurn.setText("Tie Game!!!");
                    }
                }

                return;
            }

            game.setPlayer((player==1)?2:1);
            updatePlayerTurnDisplay();
        }
    }

    public void setCurrentPlayer(int player) {
        game.setPlayer(player);
    }

    public void setBotPlayer(BotPlayer botPlayer){
        this.botPlayer = botPlayer;
        this.isVsBot = (botPlayer!=null);
    }
    public void resetGame(){
        game.resetGame();
        winningLine = false;
        game.setPlayer(1);
        updatePlayerTurnDisplay();
        hasWinner = false;
//        DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
//                .getReference("games").child(roomCode);
//        roomRef.child("winner").removeValue();
    }
}
