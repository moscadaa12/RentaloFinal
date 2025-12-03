package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import android.view.View; // ¡Esta es la línea que falta!

import com.google.android.material.button.MaterialButton;

import java.text.DecimalFormat;

public class PaymentActivity extends AppCompatActivity {

    private long currentUserId;
    private DatabaseHelper dbHelper;
    private TextView amountDueTextView;
    private TextView dueDateSummaryTextView;
    private MaterialButton btnConfirmPayment;

    // Formato para mostrar la moneda
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("S/ #,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment);

        dbHelper = new DatabaseHelper(this);

        // 1. Inicialización de Vistas
        amountDueTextView = findViewById(R.id.text_amount_due);
        dueDateSummaryTextView = findViewById(R.id.text_due_date_summary);
        btnConfirmPayment = findViewById(R.id.btn_confirm_payment);

        Toolbar toolbar = findViewById(R.id.toolbar_payment);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish()); // Volver atrás

        // 2. Obtener datos del Intent y Cargar información
        currentUserId = getIntent().getLongExtra("USER_ID", -1);
        loadPaymentDetails();

        // 3. Listener del Botón de Confirmar Pago
        btnConfirmPayment.setOnClickListener(v -> {
            // Lógica para procesar o registrar el pago manual
            Toast.makeText(this, "Pago manual registrado. Esperando confirmación.", Toast.LENGTH_LONG).show();
            // Aquí deberías iniciar una nueva actividad de confirmación o enviar datos al servidor.
            finish();
        });

        // Configuración de Insets (opcional, para dispositivos con bordes)
        ViewCompat.setOnApplyWindowInsetsListener((View) findViewById(R.id.toolbar_payment).getParent(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Carga el monto y la fecha de vencimiento del inquilino desde la DB.
     */
    private void loadPaymentDetails() {
        if (currentUserId == -1) {
            amountDueTextView.setText("S/ 0.00");
            dueDateSummaryTextView.setText("Usuario no válido.");
            return;
        }

        // --- LÓGICA DE CARGA DE LA BASE DE DATOS ---

        // NOTA: Asumiendo que DatabaseHelper tiene estos métodos:
        double amount = dbHelper.getCurrentRentAmount(currentUserId);
        String dueDate = dbHelper.getNextDueDateString(currentUserId);

        // --- FIN LÓGICA DE CARGA ---

        if (amount > 0) {
            amountDueTextView.setText(CURRENCY_FORMAT.format(amount));
            dueDateSummaryTextView.setText("Vence el " + dueDate);
        } else {
            amountDueTextView.setText("S/ 0.00");
            dueDateSummaryTextView.setText("No hay renta pendiente.");
            btnConfirmPayment.setEnabled(false);
        }
    }
}