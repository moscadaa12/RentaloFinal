package com.example.rentaloapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    // Lista de propiedades
    private final ArrayList<Property> propertyList;
    private final OnPropertyClickListener listener;

    // Interfaz para manejar el evento de clic en la actividad principal
    public interface OnPropertyClickListener {
        void onPropertyClick(Property item);
    }

    // Constructor
    public PropertyAdapter(ArrayList<Property> propertyList, OnPropertyClickListener listener) {
        this.propertyList = propertyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Asegúrate de que el layout item_property.xml exista
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_property, parent, false);
        return new PropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        Property property = propertyList.get(position);
        holder.bind(property, listener); // Pasar el listener al ViewHolder
    }

    @Override
    public int getItemCount() {
        return propertyList.size();
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        public TextView name, address, description;
        // La variable ownerNameTextView se elimina del ViewHolder para prevenir errores
        // ya que el nombre del dueño es el mismo para todas las tarjetas en esta lista.
        // public TextView ownerNameTextView;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.text_property_name);
            address = itemView.findViewById(R.id.text_property_address);
            description = itemView.findViewById(R.id.text_property_description);

            // Si necesitas inicializar una vista, hazlo aquí (ej. si item_property.xml
            // tuviera un TextView para el dueño, lo inicializarías aquí:
            // ownerNameTextView = itemView.findViewById(R.id.text_owner_name);
        }

        // El método bind es quien asigna los valores a los TextViews
        public void bind(final Property item, final OnPropertyClickListener listener) {
            name.setText(item.name);
            address.setText(item.address);
            description.setText(item.description);

            // Lógica para manejar clics
            itemView.setOnClickListener(v -> listener.onPropertyClick(item));
        }
    }
}