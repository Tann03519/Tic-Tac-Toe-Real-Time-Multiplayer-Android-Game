package com.example.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class GameDisplay extends AppCompatActivity {

    private TicTacToeBoard ticTacToeBoard;
    private String roomCode = null;
    private boolean isHost = false;
    private boolean isOnline = false;
    private boolean isJoining = false;
    private boolean isGameReady = false;

    private int localPlayer = 1;
    private boolean isVsBot = false;
    private BotPlayer botPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.game_display);

        Button playAgainBTN = findViewById(R.id.play_again);
        Button homeBTN = findViewById(R.id.homebtn);
        TextView playerTurn = findViewById(R.id.player_display);

        playAgainBTN.setVisibility(View.GONE);
        homeBTN.setVisibility(View.GONE);

        roomCode = getIntent().getStringExtra("ROOM_CODE");
        isHost = getIntent().getBooleanExtra("IS_HOST", false);
        isOnline = (roomCode!=null);
        isJoining = getIntent().getBooleanExtra("IS_JOINING", false);

        ticTacToeBoard = findViewById(R.id.ticTacToeBoard);

        String[] playerNames = getIntent().getStringArrayExtra("PLAYER_NAMES");

        //danh voi may
        Intent intent = getIntent();
        String mode = intent.getStringExtra("mode");
        if ("vs_ai".equals(mode)) {
            isVsBot = true;

            // Lấy độ khó từ intent (được truyền từ BotOptionsActivity)
            String difficulty = intent.getStringExtra("difficulty");  // "easy", "medium", "hard"
            BotPlayer.Difficulty diffLevel = BotPlayer.Difficulty.EASY; // mặc định

            if ("medium".equals(difficulty)) {
                diffLevel = BotPlayer.Difficulty.MEDIUM;
            } else if ("hard".equals(difficulty)) {
                diffLevel = BotPlayer.Difficulty.HARD;
            }

            playerNames = new String[]{"You", "Bot"};
            // Khởi tạo AI với mức độ tương ứng
            botPlayer = new BotPlayer(diffLevel);
            ticTacToeBoard.setBotPlayer(botPlayer);
            ticTacToeBoard.setUpGame(playAgainBTN, homeBTN, playerTurn, new String[]{"You", "Bot"}, null, false, 1);
        }


        if (playerNames != null){
            //playerTurn.setText((playerNames[0]+"'s Turn"));
        }


        localPlayer = isHost ? 1 : 2;
        ticTacToeBoard.setUpGame(playAgainBTN, homeBTN, playerTurn, playerNames, roomCode, roomCode!=null, localPlayer);

        if (isOnline && isHost && !isGameReady){
            playerTurn.setText("Room ID: " + roomCode);
        }

        //xuly gameOnlie


        if (isOnline){
            DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("games").child(roomCode);

            roomRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean hasHost = snapshot.child("host").getValue()!=null;
                    boolean hasPlayer = snapshot.child("player").getValue()!=null;

                    if (hasHost && hasPlayer){
                        isGameReady = true;
                        ticTacToeBoard.setGameReady(true);
                        ticTacToeBoard.updatePlayerTurnDisplay();
                        //playerTurn.setText((localPlayer==1 ? "You" : "Opponent") + "'s Turn");
                    }
                    else {
                        isGameReady = false;
                        ticTacToeBoard.setGameReady(false);
                        playerTurn.setText("Room ID: " + roomCode);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });

            roomRef.child("lastMove").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()){
                        Long row = snapshot.child("row").getValue(Long.class);
                        Long col = snapshot.child("col").getValue(Long.class);
                        Long player = snapshot.child("player").getValue(Long.class);

                        if (row!=null && col!=null && player!=null){
                            runOnUiThread(() -> {
                                ticTacToeBoard.remoteMove(row.intValue(), col.intValue(), player.intValue());
                            });
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(GameDisplay.this, "Failed to receive move", Toast.LENGTH_SHORT).show();
                }
            });

            if (isHost){
                //playerTurn.setText("Room ID: "+ roomCode);
                roomRef.child("player").addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            //playerTurn.setText((localPlayer==1 ? "You" : "Opponent") + "'s Turn");
                            Toast.makeText(GameDisplay.this, "Player is joined!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }
            else {
                Toast.makeText(this, "You joined room", Toast.LENGTH_SHORT).show();
            }

            roomRef.child("restartRequest").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()){
                        Long requestBy = snapshot.getValue(Long.class);

                        if (isHost){
                            Map<String, Object> resetData = new HashMap<>();
                            resetData.put("turn", 1);
                            resetData.put("winner", null);
                            resetData.put("lastMove", null);
                            resetData.put("restartRequest", null);
                            roomRef.updateChildren(resetData);
                        }
                        //reset
                        if (isGameReady){
                            ticTacToeBoard.resetGame();
                            ticTacToeBoard.invalidate();
                            ticTacToeBoard.setCurrentPlayer(1);

                            //playerTurn.setText((localPlayer==1 ? "You" : "Opponent") + "'s Turn");

                        }
                        else {
                            Toast.makeText(GameDisplay.this, "Still waiting for opponent!", Toast.LENGTH_SHORT).show();
                        }
                        //xoa restartRequest
                        roomRef.child("restartRequest").removeValue();

                        //Toast.makeText(GameDisplay.this, "Restarted by Player " + player, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });

            //winner check
            roomRef.child("winner").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()){
                        Long winner = snapshot.getValue(Long.class);
                        if (winner != null){
                            if (winner == 0){
                                playerTurn.setText("Tie Game!!");
                            }
                            else{
                                if (winner.intValue() == localPlayer){
                                    playerTurn.setText("You is Winner!!");
                                }
                                else {
                                    playerTurn.setText("Opponent is Winner!!");
                                }
                            }
                            playAgainBTN.setVisibility(View.VISIBLE);
                            homeBTN.setVisibility(View.VISIBLE);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });

            //nhan lenh nut home
            roomRef.child("left").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Long playerLeft = snapshot.getValue(Long.class);

                        //Host roi phong
                        if (playerLeft == 1 && !isHost){
                            Toast.makeText(GameDisplay.this, "Host has left. You are host now.", Toast.LENGTH_SHORT).show();

                            roomRef.child("host").setValue("you");
                            roomRef.child("player").removeValue();

                            Map<String, Object> reset = new HashMap<>();
                            reset.put("turn", 1);
                            reset.put("winner", null);
                            reset.put("lastMove", null);
                            reset.put("restartRequest", null);
                            roomRef.updateChildren(reset);

                            String[] playerNames = new String[]{"You", "Opponent"};

                            isHost = true;
                            localPlayer = 1;
                            isGameReady = false;
                            ticTacToeBoard.setGameReady(false);



                            ticTacToeBoard.resetGame();
                            ticTacToeBoard.invalidate();

                            ticTacToeBoard.setUpGame(playAgainBTN, homeBTN, playerTurn, playerNames, roomCode, roomCode!=null, localPlayer);

                            ticTacToeBoard.setCurrentPlayer(1);
                            playerTurn.setText("Room ID: " + roomCode);
                            //ticTacToeBoard.updatePlayerTurnDisplay();
                        }

                        //player roi phong
                        else if (playerLeft == 2 && isHost){
                            Toast.makeText(GameDisplay.this, "Player has left the room", Toast.LENGTH_SHORT).show();

                            isGameReady = false;
                            ticTacToeBoard.setGameReady(false);
                            ticTacToeBoard.resetGame();
                            ticTacToeBoard.invalidate();
                            playerTurn.setText("Room ID: " + roomCode);

                            //firebase
                            roomRef.child("player").removeValue();

                            //roomRef.child("player2").removeValue();
                            // roomRef.child("host").setValue("you");

                            Map<String, Object> reset = new HashMap<>();
                            reset.put("turn", 1);
                            reset.put("winner", null);
                            reset.put("lastMove", null);
                            reset.put("restartRequest", null);
                            roomRef.updateChildren(reset);
                            //ticTacToeBoard.updatePlayerTurnDisplay();
                        }

                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });


        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void playAgainButtonClick(View view){
        //online
        if (roomCode!=null && isOnline){
//            FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
//                    .getReference("games")
//                    .child(roomCode)
//                    .child("restartRequest")
//                    .setValue(isHost?1:2);
            DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                    .getReference("games")
                    .child(roomCode);

            if (isHost) {
                // Host reset các giá trị Firebase
                Map<String, Object> resetData = new HashMap<>();
                resetData.put("turn", 1);
                resetData.put("winner", null);
                resetData.put("lastMove", null);
                resetData.put("restartRequest", null); // xoá cũ

                roomRef.updateChildren(resetData); // Cập nhật Firebase
            }

            // 🚀 Gửi tín hiệu yêu cầu chơi lại từ cả host và guest
            roomRef.child("restartRequest").setValue(isHost ? 1 : 2);
        }
        else {
            //offline
            ticTacToeBoard.resetGame();
            ticTacToeBoard.invalidate();
            ticTacToeBoard.updatePlayerTurnDisplay();
        }

    }

    public void homeButtonClick(View view){

        if (roomCode!=null){
            FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                    .getReference("games")
                    .child(roomCode)
                    .child("left")
                    .setValue(isHost?1:2);
        }

//        if (isHost){
//            FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
//                    .getReference("games")
//                    .child(roomCode)
//                    .removeValue();
//        }

        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}