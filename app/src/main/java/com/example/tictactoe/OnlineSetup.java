package com.example.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class OnlineSetup extends AppCompatActivity {

    private RecyclerView rvRoomList;
    private RoomAdapter roomAdapter;
    private List<Room> fullRoomList = new ArrayList<>();
    private List<Room> roomList = new ArrayList<>();

    private EditText etSearchRoom;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_online_setup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        rvRoomList = findViewById(R.id.rvRoomList);
        rvRoomList.setLayoutManager(new LinearLayoutManager(this));
        
        roomAdapter = new RoomAdapter(roomList, room -> joinOnlineGame(room.getRoomId()));
        rvRoomList.setAdapter(roomAdapter);
        
        loadAvailableRooms();

        etSearchRoom = findViewById(R.id.etSearchRoom);
        etSearchRoom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRooms(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void loadAvailableRooms() {
        DatabaseReference gamesRef = FirebaseDatabase.getInstance(
                        "https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("games");

        gamesRef.get().addOnSuccessListener(snapshot -> {
            List<Room> availableRooms = new ArrayList<>();

            for (DataSnapshot roomSnapshot : snapshot.getChildren()) {
                String roomId = roomSnapshot.getKey();

                Object hostObj = roomSnapshot.child("host").getValue();
                Object playerObj = roomSnapshot.child("player").getValue();

                String host = hostObj != null ? hostObj.toString() : null;
                String player = playerObj != null ? playerObj.toString() : null;
                if (host != null && (player == null || player.isEmpty())) {
                    availableRooms.add(new Room(roomId, host));
                }
            }

            fullRoomList.clear();
            fullRoomList.addAll(availableRooms);

            roomList.clear();
            roomList.addAll(availableRooms);

            roomAdapter.updateList(roomList);
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load rooms", Toast.LENGTH_SHORT).show();
        });
    }

    private void filterRooms(String query){
        List<Room> filteredList = new ArrayList<>();
        for (Room room : fullRoomList){
            if (room.getRoomId().toLowerCase().contains(query.toLowerCase())){
                filteredList.add(room);
            }
        }

        roomList.clear();
        roomList.addAll(filteredList);
        roomAdapter.updateList(roomList);
    }

    public void createGameOnline(View view){
        //FirebaseDatabase database = FirebaseDatabase.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app");
        DatabaseReference gamesref = database.getReference("games");

        int roomId = new Random().nextInt(9000)+1000;
        String roomCode = String.valueOf(roomId);


        List<List<Integer>> board = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < 3; j++) {
                row.add(0);
            }
            board.add(row);
        }

        Map<String, Object> roomData = new HashMap<>();

        roomData.put("host", "you");
        roomData.put("player", null);
        roomData.put("board", board);
        //roomData.put("board", new int[][]{{0,0,0},{0,0,0},{0,0,0}});
        roomData.put("turn", 1);
        roomData.put("winner", null);

        gamesref.child(roomCode).setValue(roomData).addOnSuccessListener(unused -> {
            Intent intent = new Intent(this, GameDisplay.class);
            intent.putExtra("ROOM_CODE", roomCode);
            intent.putExtra("IS_HOST", true);
            intent.putExtra("PLAYER_NAMES", new String[]{"you","opponent"});
            startActivity(intent);
        });
    }

    public void joinOnlineGame(String roomCode){
//        EditText editRoomCode = findViewById(R.id.roomCode);
//        String roomCode = editRoomCode.getText().toString().trim();

        if (roomCode.isEmpty()){
            Toast.makeText(this, "Please enter room code", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference roomRef = FirebaseDatabase.getInstance("https://tictactoe-9bae8-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("games")
                .child(roomCode);


        roomRef.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Toast.makeText(this, "Room not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String host = snapshot.child("host").getValue(String.class);
            String player = snapshot.child("player").getValue(String.class);

            if (host == null) {
                Toast.makeText(this, "Room has no host", Toast.LENGTH_SHORT).show();
                return;
            }

            if (player == null) {
                roomRef.child("player").setValue("you");
                roomRef.child("left").removeValue();
                Intent intent = new Intent(this, GameDisplay.class);
                intent.putExtra("ROOM_CODE", roomCode);
                intent.putExtra("IS_HOST", false);
                intent.putExtra("IS_JOINING", true);
                intent.putExtra("PLAYER_NAMES", new String[]{"Opponent", "You"});
                startActivity(intent);
            } else {
                Toast.makeText(this, "Room is full", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Firebase Error", Toast.LENGTH_SHORT).show();
        });
    }
}