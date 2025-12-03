package com.example.rentaloapp;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Query;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    // Colecciones que reemplazan tus tablas SQLite
    private static final String USERS_COLLECTION = "Usuarios";
    private static final String ROOMS_COLLECTION = "Cuartos";

    public FirestoreManager() {
        this.auth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
    }

    // ----------------------------------------------------
    // A. MÉTODOS DE AUTENTICACIÓN Y REGISTRO
    // ----------------------------------------------------

    /**
     * Registra un nuevo usuario en Firebase Auth y guarda sus detalles en Firestore.
     */
    public void registerUser(String email, String password, String fullName, String phone, String role) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Guardar detalles adicionales en Firestore
                            saveUserDetails(firebaseUser.getUid(), email, fullName, phone, role);
                        }
                    } else {
                        Log.e(TAG, "Fallo en registro de Auth: " + task.getException());
                        // Aquí deberías manejar el error (ej. mostrar un Toast en la SignUpActivity)
                    }
                });
    }

    /**
     * Guarda la información detallada del usuario en la colección "Usuarios".
     */
    private void saveUserDetails(String uid, String email, String fullName, String phone, String role) {
        Map<String, Object> user = new HashMap<>();
        user.put("fullName", fullName);
        user.put("email", email);
        user.put("phone", phone);
        user.put("role", role);
        user.put("userId", uid); // ID de referencia de Firestore

        db.collection(USERS_COLLECTION).document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Detalles de usuario guardados correctamente."))
                .addOnFailureListener(e -> Log.e(TAG, "Error al guardar detalles de usuario.", e));
    }

    /**
     * Inicia sesión con email y contraseña.
     */
    public void loginUser(String email, String password, Runnable onSuccess, Runnable onFailure) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        onSuccess.run();
                    } else {
                        onFailure.run();
                    }
                });
    }

    // ----------------------------------------------------
    // B. MÉTODO DE BÚSQUEDA (Reemplaza getSearchRooms)
    // ----------------------------------------------------

    /**
     * Realiza una búsqueda de cuartos disponibles de forma ASÍNCRONA.
     * Nota: Firestore no soporta búsquedas LIKE nativas, requiere filtros exactos o startsWith.
     */
    public void buscarCuartos(String query, FirestoreCallback callback) {
        // Asumimos que la query está diseñada para filtrar por precio exacto
        Query firestoreQuery = db.collection(ROOMS_COLLECTION)
                .whereEqualTo("status", "Disponible");

        // Si hay una query, la aplicamos. Nota: La lógica compleja de SQL LIKE debe simplificarse aquí.
        // Ejemplo simplificado: buscar por cuartos cuyo precio es menor o igual al valor.
        try {
            double maxPrice = Double.parseDouble(query.trim());
            firestoreQuery = firestoreQuery.whereLessThanOrEqualTo("rentPrice", maxPrice);
        } catch (NumberFormatException e) {
            // Si no es un número, omite el filtro de precio.
        }

        firestoreQuery.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                ArrayList<Room> rooms = new ArrayList<>();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    // Mapear el documento de Firestore a tu modelo Room
                    Room room = document.toObject(Room.class);
                    rooms.add(room);
                }
                callback.onRoomsLoaded(rooms);
            } else {
                callback.onFailure(task.getException());
            }
        });
    }
}