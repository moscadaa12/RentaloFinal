package com.example.rentaloapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.ArrayList;

public class AsignarInquilinoActivity extends AppCompatActivity {

    private long roomId;
    private String roomName;
    private DatabaseHelper dbHelper;
    private Room currentRoom;

    // Vistas de la interfaz (reducidas para coincidir con el XML sin fechas)
    private AutoCompleteTextView autoCompleteTenantSearch;
    private TextView textInquilinoSeleccionado;
    private EditText editMontoAlquiler, editDiaPago;
    private Button btnAsignarYGuardar;
    private Button btnEliminarContrato;

    // Eliminadas las variables de SimpleDateFormat y Calendar para las fechas de contrato

    // Variable para guardar el inquilino seleccionado completo (Nombre (email))
    private String selectedTenantInfo = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asignar_inquilino);

        dbHelper = new DatabaseHelper(this);

        // 1. Obtener datos de la habitación
        Intent intent = getIntent();
        roomId = intent.getLongExtra("ROOM_ID", -1);
        roomName = intent.getStringExtra("ROOM_NAME");

        // 2. Cargar la información completa de la habitación
        currentRoom = dbHelper.getRoomById(roomId);

        // 3. Configurar la barra de título (opcional)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestión de " + roomName);
        }

        // 4. Inicializar Vistas
        autoCompleteTenantSearch = findViewById(R.id.auto_complete_tenant_search);
        textInquilinoSeleccionado = findViewById(R.id.text_inquilino_seleccionado);

        // ELIMINADAS: textFechaInicio, textFechaFin

        editMontoAlquiler = findViewById(R.id.edit_monto_alquiler);
        editDiaPago = findViewById(R.id.edit_dia_pago);
        btnAsignarYGuardar = findViewById(R.id.btn_asignar_y_guardar);
        btnEliminarContrato = findViewById(R.id.btn_eliminar_contrato);

        // 5. Implementar Lógica de Precarga y Bloqueo
        if (currentRoom != null && "Ocupado".equalsIgnoreCase(currentRoom.status) && currentRoom.tenantId != -1) {
            setupEditMode();
        } else {
            setupAssignMode();
        }

        // 6. Listener del Botón Guardar/Editar
        btnAsignarYGuardar.setOnClickListener(v -> saveContract());

        // 7. Lógica del Botón Eliminar/Liberar
        btnEliminarContrato.setOnClickListener(v -> confirmFreeRoom());
    }

    // ... (El resto de métodos están correctos en su funcionalidad) ...


    // --- MODO: ASIGNAR (Habitación Disponible) ---
    private void setupAssignMode() {
        setupTenantAutocomplete();

        autoCompleteTenantSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equals(selectedTenantInfo)) {
                    textInquilinoSeleccionado.setText("Inquilino seleccionado: " + s.toString());
                } else {
                    textInquilinoSeleccionado.setText("Inquilino seleccionado: Ninguno");
                }
            }
        });

        autoCompleteTenantSearch.setOnItemClickListener((parent, view, position, id) -> {
            selectedTenantInfo = (String) parent.getItemAtPosition(position);
            textInquilinoSeleccionado.setText("Inquilino seleccionado: " + selectedTenantInfo);
        });

        btnAsignarYGuardar.setText("Asignar Inquilino y Guardar");

        // Precargar precio base y día de pago por defecto (5)
        editMontoAlquiler.setText(String.valueOf(currentRoom.rentPrice));
        editDiaPago.setText("5");

        // Esconder el botón de eliminar
        btnEliminarContrato.setVisibility(View.GONE);
    }

    // --- MODO: EDITAR (Habitación Ocupada) ---
    private void setupEditMode() {
        String tenantInfo = dbHelper.getTenantInfoById(currentRoom.tenantId);
        selectedTenantInfo = tenantInfo;

        // 1. Precargar y Bloquear el campo de Inquilino
        autoCompleteTenantSearch.setText(tenantInfo);
        autoCompleteTenantSearch.setEnabled(false);
        textInquilinoSeleccionado.setText("Inquilino asignado: " + tenantInfo);

        // 2. Precargar detalles del Contrato (Monto y Día de Pago)
        editMontoAlquiler.setText(String.valueOf(currentRoom.rentPrice));

        // --- PRECARGA DEL DÍA DE PAGO (CORREGIDO) ---
        // Asumiendo que currentRoom.paymentDay tiene el valor real de la DB
        editDiaPago.setText(String.valueOf(currentRoom.paymentDay));


        // 3. Cambiar el texto del botón
        btnAsignarYGuardar.setText("Guardar Cambios");

        // 4. Mostrar el botón de eliminar y ajustar el layout (Comparten espacio 50/50)
        btnEliminarContrato.setVisibility(View.VISIBLE);

        LinearLayout.LayoutParams paramsGuardar = (LinearLayout.LayoutParams) btnAsignarYGuardar.getLayoutParams();
        paramsGuardar.weight = 1;
        btnAsignarYGuardar.setLayoutParams(paramsGuardar);

        LinearLayout.LayoutParams paramsEliminar = (LinearLayout.LayoutParams) btnEliminarContrato.getLayoutParams();
        paramsEliminar.weight = 1;
        btnEliminarContrato.setLayoutParams(paramsEliminar);

        // 5. Deshabilitar Listeners innecesarios en modo edición
        autoCompleteTenantSearch.setOnItemClickListener(null);
    }

    // --- Lógica de Autocompletado (Mantiene la funcionalidad) ---
    private void setupTenantAutocomplete() {
        ArrayList<String> tenantNames = dbHelper.getTenantNamesForAutocomplete();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, tenantNames);
        autoCompleteTenantSearch.setAdapter(adapter);
        autoCompleteTenantSearch.setThreshold(3);
    }

    // --- LÓGICA DE LIBERACIÓN DE HABITACIÓN (Mantiene la funcionalidad) ---
    private void confirmFreeRoom() {
        new AlertDialog.Builder(this)
                .setTitle("Liberar Habitación")
                .setMessage("¿Estás seguro de que deseas liberar " + roomName + "?")
                .setPositiveButton("Liberar", (dialog, which) -> {
                    executeFreeRoom();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    private void executeFreeRoom() {
        boolean isFreed = dbHelper.freeRoom(roomId);

        if (isFreed) {
            Toast.makeText(this, roomName + " ha sido liberada y está Disponible.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Error: No se pudo liberar la habitación en la base de datos.", Toast.LENGTH_LONG).show();
        }
    }


    // --- Lógica de Guardar/Editar Contrato (FINAL) ---
    private void saveContract() {

        String montoStr = editMontoAlquiler.getText().toString();
        String diaPagoStr = editDiaPago.getText().toString();
        // Eliminada: String fechaInicioStr = textFechaInicio.getText().toString();

        // Validación inicial
        if (selectedTenantInfo == null || selectedTenantInfo.equals("") || textInquilinoSeleccionado.getText().toString().contains("Ninguno")) {
            Toast.makeText(this, "Debe seleccionar un inquilino válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (montoStr.isEmpty() || diaPagoStr.isEmpty()) {
            Toast.makeText(this, "Complete el monto y el día de pago.", Toast.LENGTH_SHORT).show();
            return;
        }
        /* ELIMINADA VALIDACIÓN DE FECHA: if (textFechaInicio.getText().toString().equals("Seleccionar Fecha")) { ... } */

        try {
            double monto = Double.parseDouble(montoStr);
            int diaPago = Integer.parseInt(diaPagoStr);

            if ("Ocupado".equalsIgnoreCase(currentRoom.status)) {
                // Modo Edición: Actualiza el monto y el día de pago

                boolean isPriceUpdated = dbHelper.updateRoomContractDetails(roomId, monto);

                // --- LLAMADA CRÍTICA PARA EL CALENDARIO ---
                boolean isDayUpdated = dbHelper.updateRoomPaymentDay(roomId, diaPago);

                if (isPriceUpdated || isDayUpdated) {
                    Toast.makeText(this, "Detalles de contrato actualizados. El calendario se refrescará.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error al guardar cambios.", Toast.LENGTH_LONG).show();
                }

            } else {
                // Modo Asignación Nueva: Asigna el inquilino

                String selectedEmail = extractEmailFromSelection(selectedTenantInfo);
                long tenantId = dbHelper.getUserIdByEmail(selectedEmail);

                if (tenantId == -1) {
                    Toast.makeText(this, "Error crítico: ID de inquilino no encontrado.", Toast.LENGTH_LONG).show();
                    return;
                }

                // 1. Actualiza el precio Y el día de pago
                dbHelper.updateRoomContractDetails(roomId, monto);
                dbHelper.updateRoomPaymentDay(roomId, diaPago);

                // 2. Asigna el inquilino y cambia el estado
                boolean isAssigned = dbHelper.assignTenantToRoom(roomId, tenantId, "Ocupado");

                if (isAssigned) {
                    Toast.makeText(this, "Contrato guardado y " + roomName + " Ocupado!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error al asignar inquilino.", Toast.LENGTH_LONG).show();
                }
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Formato de monto o día de pago incorrecto.", Toast.LENGTH_LONG).show();
        }
    }

    // --- Función auxiliar ---
    private String extractEmailFromSelection(String selection) {
        if (selection == null) return "";

        int start = selection.lastIndexOf('(');
        int end = selection.lastIndexOf(')');

        if (start != -1 && end != -1 && end > start) {
            return selection.substring(start + 1, end).trim();
        }
        return "";
    }
}