package com.example.rentaloapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.text.NumberFormat;
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private final ArrayList<Room> roomList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Room item);
    }

    public RoomAdapter(ArrayList<Room> roomList, OnItemClickListener listener) {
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
        holder.bind(room, listener);
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        public ImageView iconRoom;
        public TextView nameNumber, rentPrice, roomStatus;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            iconRoom = itemView.findViewById(R.id.icon_room);
            nameNumber = itemView.findViewById(R.id.text_room_name);
            rentPrice = itemView.findViewById(R.id.text_rent_price);
            roomStatus = itemView.findViewById(R.id.text_room_status);
        }

        public void bind(final Room item, final OnItemClickListener listener) {
            nameNumber.setText(item.nameNumber);

            // Formatear el precio a moneda local (S/)
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
            rentPrice.setText(formatter.format(item.rentPrice));

            // Icono estático de la habitación
            iconRoom.setImageResource(R.drawable.ic_room_24);

            // --- LÓGICA DE ESTADO DINÁMICO (Corrección clave) ---
            if ("Ocupado".equalsIgnoreCase(item.status)) {
                roomStatus.setText("Ocupado");
                roomStatus.setBackgroundResource(R.drawable.bg_status_occupied);
            } else {
                roomStatus.setText("Disponible");
                roomStatus.setBackgroundResource(R.drawable.bg_status_available);
            }
            // ----------------------------------------------------

            // Lógica para manejar clics en cada ítem de la lista
            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }

}