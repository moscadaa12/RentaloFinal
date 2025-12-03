package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Importación necesaria para una Toolbar (buena práctica)
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class TenantCalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private RecyclerView recyclerView;
    private TextView detailTitle;
    private TenantPaymentAdapter paymentAdapter;
    private DatabaseHelper dbHelper;

    private long currentTenantId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tenant_calendar);

        // 🚨 Configurar la Toolbar si existe el ID 'toolbar_calendar' en el layout
        Toolbar toolbar = findViewById(R.id.toolbar_calendar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Inicializar vistas y helper
        dbHelper = new DatabaseHelper(this);
        calendarView = findViewById(R.id.calendar_view);
        recyclerView = findViewById(R.id.recycler_view_payments);
        detailTitle = findViewById(R.id.text_detail_section_title);

        // ----------------------------------------------------
        // 2. RECUPERAR EL ID DEL INQUILINO (¡PUNTO CRÍTICO CORREGIDO!)
        // Debe coincidir con la clave enviada desde InquilinoHomeActivity ("TENANT_ID")
        currentTenantId = getIntent().getLongExtra("TENANT_ID", -1);
        // ----------------------------------------------------

        // Configurar RecyclerView
        paymentAdapter = new TenantPaymentAdapter(this, new ArrayList<TenantPaymentDetail>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(paymentAdapter);

        // Obtener la fecha actual y cargar los detalles para ese día
        Calendar today = Calendar.getInstance();
        int currentDayOfMonth = today.get(Calendar.DAY_OF_MONTH);
        long currentMillis = today.getTimeInMillis();
        updateDetailTitle(currentMillis);

        // 3. Cargar datos o mostrar error
        if (currentTenantId > 0) {
            loadPaymentDetails(currentDayOfMonth, currentTenantId);
        } else {
            // Mostrar error en el título de la sección de detalles
            detailTitle.setText("Error: Inquilino no identificado. Por favor, reinicie la sesión.");
        }


        // 4. Manejador de eventos del calendario
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth);

                updateDetailTitle(selectedDate.getTimeInMillis());

                // 5. Usar la variable de instancia (currentTenantId) para cargar datos
                if (currentTenantId > 0) {
                    loadPaymentDetails(dayOfMonth, currentTenantId);
                } else {
                    // Si selecciona otra fecha pero el ID sigue siendo inválido, limpiar la lista.
                    paymentAdapter.updatePayments(new ArrayList<TenantPaymentDetail>());
                }
            }
        });
    }

    /**
     * Actualiza el título de la sección de detalles con la fecha seleccionada.
     */
    private void updateDetailTitle(long dateInMillis) {
        // Formato para mostrar el día y mes
        SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM yyyy", new Locale("es", "ES"));
        String formattedDate = sdf.format(dateInMillis);

        // Usamos String.format para ser flexibles con el idioma si fuera necesario
        detailTitle.setText(String.format("Pagos Programados para el %s", formattedDate));
    }

    /**
     * Carga los detalles de pago para un día específico del mes.
     */
    private void loadPaymentDetails(int dayOfMonth, long tenantId) {
        // Llama a la función de la base de datos (getPaymentsOwedByTenant)
        ArrayList<TenantPaymentDetail> paymentsOwed = dbHelper.getPaymentsOwedByTenant(dayOfMonth, tenantId);

        // Si la lista está vacía, mostramos un mensaje que indica que no hay pagos ese día.
        if (paymentsOwed.isEmpty()) {
            // No hay que cambiar el título, solo limpiar el adaptador
            // Para mostrar un mensaje en la UI, necesitarías un TextView extra sobre el RecyclerView.
        }

        // Actualiza el adaptador de la lista
        paymentAdapter.updatePayments(paymentsOwed);
    }
}