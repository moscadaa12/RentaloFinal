package com.example.rentaloapp;

import android.content.Context; // <-- ¡IMPORTACIÓN AÑADIDA!
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private final Context context; // <-- ¡AÑADIDO!
    private List<Debtor> debtors;

    // --- CONSTRUCTOR CORREGIDO ---
    // Ahora acepta (Context, List<Debtor>)
    public PaymentAdapter(Context context, List<Debtor> debtors) {
        this.context = context; // <-- Inicializa el contexto
        this.debtors = debtors;
    }

    // Método para actualizar la lista de deudores (llamado desde CalendarActivity)
    public void updateDebtors(List<Debtor> newDebtors) {
        this.debtors.clear();
        this.debtors.addAll(newDebtors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usar el contexto de la clase para inflar
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_debtor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Debtor debtor = debtors.get(position);

        holder.nameTextView.setText(debtor.getName());



        // Formatear el monto con 2 decimales y el símbolo de moneda (ej: S/)
        // Usamos Locale.getDefault() o Locale("es", "PE") si es necesario
        String amountText = String.format(Locale.getDefault(), "Monto: S/ %.2f", debtor.getAmount());
        holder.amountTextView.setText(amountText);

        holder.phoneTextView.setText("Tel. Inquilino: " + debtor.getPhoneNumber());
    }

    @Override
    public int getItemCount() {
        return debtors.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTextView;
        public TextView amountTextView;
        public TextView phoneTextView;

        public ViewHolder(View itemView) {
            super(itemView);
            // Asegúrate de que estos IDs existan en item_debtor.xml
            nameTextView = itemView.findViewById(R.id.text_debtor_name);
            amountTextView = itemView.findViewById(R.id.text_debt_amount);
            phoneTextView = itemView.findViewById(R.id.text_phone_number);
        }
    }
}