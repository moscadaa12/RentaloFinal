package com.example.rentaloapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

// ************************************************
// ¡IMPORTACIÓN CLAVE FALTANTE!
// Esto asegura que se reconozca la Activity donde está el método loadRooms().
import com.example.rentaloapp.PropertyDetailsActivity;
// ************************************************

public class AddRoomDialogFragment extends DialogFragment {

    private static final String ARG_PROPERTY_ID = "property_id";
    private long propertyId;
    private DatabaseHelper dbHelper;

    public static AddRoomDialogFragment newInstance(long propertyId) {
        AddRoomDialogFragment fragment = new AddRoomDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_PROPERTY_ID, propertyId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        // Obligatorio llamar a super.onCreate() primero
        super.onCreate(savedInstanceState);

        // Inicializar el DatabaseHelper con el contexto requerido
        dbHelper = new DatabaseHelper(requireContext());

        if (getArguments() != null) {
            propertyId = getArguments().getLong(ARG_PROPERTY_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Asegúrate de que R.layout.dialog_add_room exista
        return inflater.inflate(R.layout.activity_add_room_dialog_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etName = view.findViewById(R.id.edit_text_room_name);
        EditText etPrice = view.findViewById(R.id.edit_text_rent_price);
        Button btnCancel = view.findViewById(R.id.button_cancel);
        Button btnSave = view.findViewById(R.id.button_save_room);

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(requireContext(), "Completa el nombre y el precio.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                saveRoomToDb(name, price);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Precio no válido.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Dentro de AddRoomDialogFragment.java

    private void saveRoomToDb(String name, double price) {
        // Definimos el día de pago a insertar. Usamos 5 como valor predeterminado,
        // ya que no hay un campo específico para esto en el diálogo.
        int paymentDay = 5;

        // --- CORRECCIÓN CLAVE ---
        boolean isInserted = dbHelper.insertRoom(propertyId, name, price, paymentDay);
        // Ahora pasamos 4 argumentos (long, string, double, int)

        if (isInserted) {
            Toast.makeText(requireContext(), "Habitación guardada.", Toast.LENGTH_SHORT).show();

            // Notificar a la actividad padre que la lista debe recargarse
            if (getActivity() instanceof PropertyDetailsActivity) {
                ((PropertyDetailsActivity) getActivity()).loadRooms();
            }

            dismiss(); // Cerrar el diálogo
        } else {
            Toast.makeText(requireContext(), "Error al guardar habitación.", Toast.LENGTH_SHORT).show();
        }
    }
}