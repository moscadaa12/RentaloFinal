package com.example.rentaloapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button; // 👈 ¡IMPORTACIÓN NECESARIA AÑADIDA!
import androidx.annotation.NonNull;
import android.widget.Toast; // 👈 ¡ESTA ES LA LÍNEA SOLUCIÓN!
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

// Nota: Asume que OnRoomClickListener ha sido actualizado para incluir onContactClick(long ownerId).
public class SearchRoomAdapter extends RecyclerView.Adapter<SearchRoomAdapter.RoomViewHolder> {

    private final Context context;
    private List<Room> rooms;
    private final OnRoomClickListener listener;

    // Interfaz actualizada para manejar ambos clics
    public interface OnRoomClickListener {
        void onRoomClick(Room room);      // Para el mapa (clic en la tarjeta completa)
        void onContactClick(long ownerId); // Para el contacto (clic en el botón)
    }

    public SearchRoomAdapter(Context context, List<Room> rooms, OnRoomClickListener listener) {
        this.context = context;
        this.rooms = rooms;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room_card, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);

        // 1. Asignación de Datos
        holder.propertyName.setText(room.propertyName);
        holder.roomName.setText(room.nameNumber);
        holder.roomPrice.setText(String.format(Locale.getDefault(), "S/ %.2f", room.rentPrice));

        // 2. Ubicación Detallada
        String locationText = extractLocationFromAddress(room.address);
        holder.roomLocation.setText(locationText);

        // 3. Lógica de clic en la Tarjeta (Lanza el mapa)
        holder.itemView.setOnClickListener(v -> listener.onRoomClick(room));

        // 4. LÓGICA DEL BOTÓN DE CONTACTO (¡NUEVO!)
        // Asume que Room.java tiene el campo public long ownerId;
        final long ownerId = room.ownerId;

        holder.contactOwnerButton.setOnClickListener(v -> {
            if (ownerId > 0) {
                // Delega la acción de contacto a la Activity
                listener.onContactClick(ownerId);
            } else {
                // Mensaje simple si el propietario no está asociado al cuarto
                // Nota: Esto generalmente no debería ocurrir si la DB está bien configurada.
                // Usamos Context del ViewHolder para el Toast
                Context itemViewContext = holder.itemView.getContext();
                Toast.makeText(itemViewContext, "Propietario no asignado.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Intenta extraer el Distrito y la Ciudad de la dirección completa (separada por comas).
     */
    private String extractLocationFromAddress(String address) {
        if (address == null || address.isEmpty()) return "Ubicación desconocida";

        String[] parts = address.split(",");
        if (parts.length >= 2) {
            String part1 = parts[parts.length - 2].trim();
            String part2 = parts[parts.length - 1].trim();
            return part1 + ", " + part2;
        } else {
            return parts[0].trim();
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    public void updateRooms(List<Room> newRooms) {
        this.rooms = newRooms;
        notifyDataSetChanged();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {

        TextView propertyName, roomLocation;
        TextView roomName, roomPrice, roomAddress;
        Button contactOwnerButton; // <-- ¡El campo ya está definido!

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);

            roomName = itemView.findViewById(R.id.text_room_name);
            roomPrice = itemView.findViewById(R.id.text_room_price);
            roomAddress = itemView.findViewById(R.id.text_room_address);

            propertyName = itemView.findViewById(R.id.text_property_name);
            roomLocation = itemView.findViewById(R.id.text_room_location);
            contactOwnerButton = itemView.findViewById(R.id.btn_contact_room_owner); // <-- ¡Enlace Final!
        }
    }
}