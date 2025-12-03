package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Requiere que implementes ReportsAdapter.java con su interfaz OnValidationListener
import com.example.rentaloapp.ReportsAdapter.OnValidationListener;

public class ReportsActivity extends AppCompatActivity implements OnValidationListener {

    private RecyclerView recyclerView;
    private TextView pendingCountTextView;
    private TextView noReportsTextView;
    private DatabaseHelper dbHelper;
    private ReportsAdapter adapter;
    private long currentOwnerId;

    // 🚨 CONSTANTES DE PRUEBA: Usamos las mismas IDs que en DatabaseHelper
    private static final long TEST_OWNER_ID = 1;
    private static final long TEST_PROPERTY_ID = 1;
    private static final long TEST_ROOM_ID = 1;
    private static final long TEST_TENANT_ID = 2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reports);

        dbHelper = new DatabaseHelper(this);

        // Obtenemos el ID del propietario (currentOwnerId)
        currentOwnerId = getIntent().getLongExtra("USER_ID", -1);

        // 🚨 BLOQUE DE PRUEBA TEMPORAL Y CORREGIDO:
        // Llamar a la función de inserción solo si el ID es el de prueba, para que el reporte funcione.
        if (currentOwnerId == TEST_OWNER_ID) {
            insertTestDataForDebugging();
        }
        // ----------------------------------------------------------------------------------

        // 1. Inicialización de Vistas
        recyclerView = findViewById(R.id.recycler_view_reports);
        pendingCountTextView = findViewById(R.id.text_pending_count);
        noReportsTextView = findViewById(R.id.text_no_reports);

        Toolbar toolbar = findViewById(R.id.toolbar_reports);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reportes de Pagos Pendientes");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Configurar RecyclerView
        adapter = new ReportsAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 3. Cargar datos
        loadPendingRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            loadPendingRequests();
        }
    }

    // ----------------------------------------------------------------------------------
    // MÉTODO TEMPORAL DE INSERCIÓN PARA DEBUGGING
    // ----------------------------------------------------------------------------------
    private void insertTestDataForDebugging() {
        // Llama al método insertFullTestData que se implementó en DatabaseHelper.
        // Esto solo funciona si ya agregaste ese método a DatabaseHelper.
        dbHelper.insertFullTestData(TEST_OWNER_ID, TEST_PROPERTY_ID, TEST_ROOM_ID, TEST_TENANT_ID);
        // NOTA: Si este método sigue fallando, la falla está en el código SQL dentro de insertFullTestData().
    }

    // ----------------------------------------------------------------------------------
    // LÓGICA DE CARGA DE REPORTES
    // ----------------------------------------------------------------------------------

    private void loadPendingRequests() {
        if (currentOwnerId == -1) {
            Toast.makeText(this, "Error: ID de propietario no encontrado. No se pueden cargar reportes.", Toast.LENGTH_LONG).show();
            pendingCountTextView.setText("Error al cargar.");
            noReportsTextView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            return;
        }

        ArrayList<PaymentRequest> requests = dbHelper.getPendingPaymentRequests(currentOwnerId);

        adapter.updateData(requests);

        int count = requests.size();

        pendingCountTextView.setText(String.format("Tienes %d solicitudes de pago pendientes.", count));
        if (count == 0) {
            recyclerView.setVisibility(View.GONE);
            noReportsTextView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noReportsTextView.setVisibility(View.GONE);
        }
    }

    // ----------------------------------------------------------------------------------
    // IMPLEMENTACIÓN DE LA INTERFAZ REPORTSADAPTER.OnValidationListener
    // ----------------------------------------------------------------------------------

    @Override
    public void onAcceptPayment(long requestId, long roomId, long tenantId, double amount) {
        boolean success = dbHelper.updatePaymentRequestStatus(requestId, "ACEPTADO");

        if (success) {
            Toast.makeText(this, String.format("Pago #%d de S/%.2f ACEPTADO.", requestId, amount), Toast.LENGTH_LONG).show();
            loadPendingRequests();
        } else {
            Toast.makeText(this, "Error al ACEPTAR el pago. Vuelva a intentar.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRejectPayment(long requestId) {
        boolean success = dbHelper.updatePaymentRequestStatus(requestId, "RECHAZADO");

        if (success) {
            Toast.makeText(this, String.format("Pago #%d RECHAZADO.", requestId), Toast.LENGTH_LONG).show();
            loadPendingRequests();
        } else {
            Toast.makeText(this, "Error al RECHAZAR el pago. Vuelva a intentar.", Toast.LENGTH_SHORT).show();
        }
    }
}