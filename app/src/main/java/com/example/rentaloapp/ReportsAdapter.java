package com.example.rentaloapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    private final Context context;
    private List<PaymentRequest> requestList;
    private final OnValidationListener listener;
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("S/ #,##0.00");

    // Interfaz para manejar los clics de Aceptar/Rechazar en la Activity
    public interface OnValidationListener {
        void onAcceptPayment(long requestId, long roomId, long tenantId, double amount);
        void onRejectPayment(long requestId);
    }

    public ReportsAdapter(Context context, OnValidationListener listener) {
        this.context = context;
        this.requestList = new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<PaymentRequest> newRequests) {
        this.requestList = newRequests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_request, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        PaymentRequest request = requestList.get(position);

        // 1. Llenar la información del Inquilino y Habitación
        String info = String.format("%s (Habitación %s)", request.tenantName, request.roomNumber);
        holder.tenantInfoTextView.setText(info);

        // 2. Llenar el Monto y la Fecha
        holder.amountTextView.setText(CURRENCY_FORMAT.format(request.amount));
        holder.dateRequestedTextView.setText("Fecha de solicitud: " + request.dateRequested);

        // 3. Configurar Listeners para Aceptar/Rechazar
        holder.acceptButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAcceptPayment(request.id, request.roomId, request.tenantId, request.amount);
            }
        });

        holder.rejectButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectPayment(request.id);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    // ViewHolder interno
    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tenantInfoTextView;
        TextView amountTextView;
        TextView dateRequestedTextView;
        MaterialButton acceptButton;
        MaterialButton rejectButton;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            // Causa si algún ID está mal escrito en item_payment_request.xml
            tenantInfoTextView = itemView.findViewById(R.id.text_tenant_info);
            amountTextView = itemView.findViewById(R.id.text_amount);
            dateRequestedTextView = itemView.findViewById(R.id.text_date_requested);
            acceptButton = itemView.findViewById(R.id.btn_accept_payment);
            rejectButton = itemView.findViewById(R.id.btn_reject_payment);
            // Si uno de estos falla, la app hace crash antes de que ReportViewHolder termine su trabajo.
        }
    }
}