package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private DatabaseHelper dbHelper;
    private TextView detailHeader;
    private RecyclerView recyclerViewPayments;
    private PaymentAdapter paymentAdapter;
    private final SimpleDateFormat headerDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private long currentUserId = -1; // ID del usuario logueado
    private ArrayList<Integer> activePaymentDays; // Días de pago activos (5, 15, etc.)


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        // 1. Inicialización de Helper y Vistas
        dbHelper = new DatabaseHelper(this);
        calendarView = findViewById(R.id.calendar_view);
        detailHeader = findViewById(R.id.text_detail_header);
        recyclerViewPayments = findViewById(R.id.recycler_view_payments);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // RECUPERAR EL ID DEL PROPIETARIO/INQUILINO
        currentUserId = getIntent().getLongExtra("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Error: Usuario no identificado. No se pueden cargar pagos.", Toast.LENGTH_LONG).show();
        }

        // 2. Configurar RecyclerView y su Adaptador
        recyclerViewPayments.setLayoutManager(new LinearLayoutManager(this));
        paymentAdapter = new PaymentAdapter(this, new ArrayList<Debtor>());
        recyclerViewPayments.setAdapter(paymentAdapter);

        // 3. Cargar Días de Pago Programados (Para referencia)
        // Usamos el ID del usuario actual para obtener sus días de pago.
        activePaymentDays = dbHelper.getActivePaymentDays(currentUserId);

        // 4. Cargar detalles para el día de hoy al iniciar (Fecha por defecto del calendario)
        loadPaymentDetails(new Date());

        // 5. Listener nativo: Cuando el usuario selecciona una fecha
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, dayOfMonth);

                loadPaymentDetails(calendar.getTime());
            }
        });
    }

    /**
     * Consulta la DB para obtener los deudores para el día del mes y actualiza la lista.
     * Esta función ya no da error porque pasamos el currentUserId como el segundo argumento.
     */
    private void loadPaymentDetails(Date selectedDate) {
        if (currentUserId == -1) {
            detailHeader.setText("Error: Usuario no válido.");
            paymentAdapter.updateDebtors(new ArrayList<Debtor>());
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(selectedDate);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        // 1. Obtener los deudores para el día del mes
        // CLAVE: Usamos el método de filtrado correcto
        ArrayList<Debtor> paymentsDue = dbHelper.getPaymentsForDay(dayOfMonth, currentUserId);
        String formattedDate = headerDateFormat.format(selectedDate);

        // 2. Lógica de Mensaje y Actualización de Lista
        if (!paymentsDue.isEmpty()) {

            // Si hay pagos, el primer elemento (índice 0) contiene los detalles
            Debtor paymentDetails = paymentsDue.get(0);

            // Mostrar la información del propietario y el monto
            String monto = String.format(Locale.getDefault(), "S/ %.2f", paymentDetails.getAmount());

            detailHeader.setText("¡PAGOS PENDIENTES! (" + formattedDate + ")");

            // Mostrar Toast con los detalles del pago
            Toast.makeText(this,
                    "DEBES " + monto + " AL PROPIETARIO " + paymentDetails.getOwnerName(),
                    Toast.LENGTH_LONG).show();

            // Actualizar el adaptador con la nueva lista de deudores
            paymentAdapter.updateDebtors(paymentsDue);

        } else {
            // NO HAY PAGOS O NO ES DÍA DE PAGO PROGRAMADO

            // Verificamos si el día seleccionado DEBERÍA tener pagos (según la lista activa del dueño)
            if (activePaymentDays != null && activePaymentDays.contains(dayOfMonth)) {
                detailHeader.setText("Día " + formattedDate + ": Sin registros para hoy.");
            } else {
                detailHeader.setText("Día " + formattedDate + ": Sin pagos programados.");
            }

            // Limpiar la lista mostrada
            paymentAdapter.updateDebtors(new ArrayList<Debtor>());
        }
    }
}