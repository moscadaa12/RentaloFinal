package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import android.view.View;

public class NotificationActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getLongExtra("USER_ID", -1);

        Toolbar toolbar = findViewById(R.id.toolbar_notification);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notificación");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Inicializar vistas
        TextView titleTextView = findViewById(R.id.text_status_title);
        TextView messageTextView = findViewById(R.id.text_notification_message);
        ImageView statusIcon = findViewById(R.id.icon_status);
        MaterialButton closeButton = findViewById(R.id.btn_close_notification);

        // 1. Cargar y Mostrar el Mensaje
        loadNotificationStatus(titleTextView, messageTextView, statusIcon);

        // 2. Listener para cerrar
        closeButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void loadNotificationStatus(TextView title, TextView message, ImageView icon) {
        String notificationMessage = dbHelper.getNotificationMessage(currentUserId);

        // Definimos variables de estado
        String statusText;
        int color;

        // --- 1. Caso: Sin mensajes pendientes ---
        if (notificationMessage == null || notificationMessage.isEmpty()) {
            title.setText("Sin Mensajes Pendientes");
            message.setText("No hay actualizaciones sobre tus solicitudes de pago.");

            // Usamos color neutro (asumiendo que R.color.gray_neutral existe)
            color = ContextCompat.getColor(this, R.color.gray_neutral);

            // Ocultamos el ícono si no hay mensaje
            icon.setVisibility(View.GONE);

            title.setTextColor(color);
            return;
        }

        // El ícono es visible si hay mensaje
        icon.setVisibility(View.VISIBLE);

        // --- 2. Determinar el estado y los recursos ---

        if (notificationMessage.contains("ACEPTADA") || notificationMessage.contains("confirmada")) {
            statusText = "¡Solicitud Aceptada! 🎉";
            color = ContextCompat.getColor(this, R.color.green_success);

        } else if (notificationMessage.contains("RECHAZADA")) {
            statusText = "Solicitud Rechazada ❌";
            color = ContextCompat.getColor(this, R.color.red_error);

        } else {
            // Caso: Mensaje desconocido o general
            statusText = "Mensaje Nuevo";
            color = ContextCompat.getColor(this, R.color.blue_info);
        }

        // --- 3. Actualizar la Interfaz con los recursos definidos ---
        title.setText(statusText);
        message.setText(notificationMessage);

        // Aplicar color al título y al filtro del icono
        title.setTextColor(color);
        icon.setColorFilter(color);

        // 4. LIMPIAR LA NOTIFICACIÓN después de mostrarla
        // Nota: Asumiendo que el método updateNotificationMessage(long, String) puede recibir null
        // para limpiar el campo COL_7 en la base de datos.
        dbHelper.updateNotificationMessage(currentUserId, null);
    }
}