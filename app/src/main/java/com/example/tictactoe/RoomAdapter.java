package com.example.tictactoe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> roomList;
    private OnJoinClickListener listener;

    public interface OnJoinClickListener {
        void onJoinClick(Room room);
    }

    public RoomAdapter(List<Room> roomList, OnJoinClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);
        holder.tvRoomId.setText("Room ID: " + room.getRoomId());
        holder.btnJoinRoom.setOnClickListener(v -> listener.onJoinClick(room));
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomId;
        Button btnJoinRoom;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomId = itemView.findViewById(R.id.tvRoomId);
            btnJoinRoom = itemView.findViewById(R.id.btnJoinRoom);
        }
    }

    public void updateList(List<Room> newList) {
        roomList = newList;
        notifyDataSetChanged();
    }
}
