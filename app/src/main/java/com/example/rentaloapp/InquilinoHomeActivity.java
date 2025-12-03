package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class InquilinoHomeActivity extends AppCompatActivity {

    private long currentUserId = -1;
    private DatabaseHelper dbHelper;
    private TextView greetingTextView;
    private Button btnBuscarCuartos;
    private TextView dueDateTextView;
    private BottomNavigationView bottomNavigationView;

    private CardView cardRentalStatus;

    // Variables para almacenar datos del contrato (útil para pasar a otras actividades)
    private int effectivePaymentDay = -1;
    private double currentRentAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inquilino_home);

        dbHelper = new DatabaseHelper(this);

        // 2. Inicialización de Vistas
        greetingTextView = findViewById(R.id.text_greeting_inquilino);
        bottomNavigationView = findViewById(R.id.bottom_navigation_inquilino);
        btnBuscarCuartos = findViewById(R.id.btn_buscar_cuartos);
        dueDateTextView = findViewById(R.id.text_due_date);
        cardRentalStatus = findViewById(R.id.card_rental_status);

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_inquilino_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 3. Obtener el ID del inquilino logueado
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUserId = extras.getLong("USER_ID", -1);
            String userName = extras.getString("USER_NAME");

            if (userName != null && !userName.isEmpty()) {
                greetingTextView.setText("Hola, " + userName);
            } else {
                greetingTextView.setText("Hola, Inquilino");
            }
        } else {
            greetingTextView.setText("Hola, Inquilino");
            currentUserId = -1;
        }

        // 4. Cargar y guardar el estado de la renta
        loadRentalStatus();

        // 5. Listener del Botón "Buscar Otros Cuartos"
        if (btnBuscarCuartos != null) {
            btnBuscarCuartos.setOnClickListener(v -> {
                Intent searchIntent = new Intent(InquilinoHomeActivity.this, SearchActivity.class);
                searchIntent.putExtra("USER_ID", currentUserId);
                startActivity(searchIntent);
            });
        }

        // 6. Listener Clic en la Tarjeta de Renta Morada (Pago)
        if (cardRentalStatus != null) {
            cardRentalStatus.setOnClickListener(v -> {
                Intent paymentIntent = new Intent(InquilinoHomeActivity.this, PaymentActivity.class);
                paymentIntent.putExtra("USER_ID", currentUserId);

                // Pasamos datos del contrato para que PaymentActivity no consulte la DB de nuevo
                paymentIntent.putExtra("RENT_AMOUNT", currentRentAmount);
                paymentIntent.putExtra("PAYMENT_DAY", effectivePaymentDay);

                startActivity(paymentIntent);
            });
        }

        // 7. Configuración de la barra de navegación inferior
        bottomNavigationView.setSelectedItemId(R.id.nav_home_inquilino);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home_inquilino) {
                return true;
            } else if (itemId == R.id.nav_calendar_inquilino) {
                // NAVEGACIÓN AL CALENDARIO
                Intent intent = new Intent(InquilinoHomeActivity.this, TenantCalendarActivity.class);
                intent.putExtra("TENANT_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile_inquilino) {
                Intent intent = new Intent(InquilinoHomeActivity.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat_inquilino) {
                // 🚨 CÓDIGO CORREGIDO: Abrir NotificationActivity en lugar del Toast
                Intent notificationIntent = new Intent(InquilinoHomeActivity.this, NotificationActivity.class);
                notificationIntent.putExtra("USER_ID", currentUserId); // Pasamos el ID para cargar el mensaje
                startActivity(notificationIntent);
                return true;
            }
            return false;
        });
    }

    // ---------------------------------------------------------------------
    // Método loadRentalStatus (Actualizado para guardar variables)
    // ---------------------------------------------------------------------

    private void loadRentalStatus() {
        if (dbHelper == null) {
            dueDateTextView.setText("Error: Base de datos no disponible.");
            return;
        }

        // Obtenemos el monto del alquiler para usarlo en el Intent
        currentRentAmount = dbHelper.getCurrentRentAmount(currentUserId);

        final int PAYMENT_DAY_OF_MONTH = (currentUserId != -1)
                ? dbHelper.getPaymentDayByTenantId(currentUserId)
                : 5;

        // Guardamos el día de pago efectivo en la variable de clase
        effectivePaymentDay = (PAYMENT_DAY_OF_MONTH < 1 || PAYMENT_DAY_OF_MONTH > 31)
                ? 5 : PAYMENT_DAY_OF_MONTH;

        try {
            int targetDay = effectivePaymentDay;

            LocalDate today = LocalDate.now();
            LocalDate nextDueDate;

            int currentDay = today.getDayOfMonth();
            int currentMonth = today.getMonthValue();
            int currentYear = today.getYear();

            try {
                if (currentDay <= targetDay) {
                    nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay);
                } else {
                    nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay).plusMonths(1);
                }
            } catch (java.time.DateTimeException e) {
                nextDueDate = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1).withDayOfMonth(targetDay > 28 ? 1 : targetDay);
            }

            long daysRemaining = ChronoUnit.DAYS.between(today, nextDueDate);

            String dateText;
            if (daysRemaining > 1) {
                dateText = daysRemaining + " Días (Día " + targetDay + " de cada mes)";
            } else if (daysRemaining == 1) {
                dateText = "Mañana (Día " + targetDay + " de cada mes)";
            } else if (daysRemaining == 0) {
                dateText = "¡HOY! Pagar Ahora (Día " + targetDay + " de cada mes)";
            } else {
                dateText = "VENCIDO - Contactar a Propietario";
            }

            dueDateTextView.setText(dateText);

        } catch (Exception e) {
            dueDateTextView.setText("Error al cargar estado de renta.");
            e.printStackTrace();
        }
    }
}