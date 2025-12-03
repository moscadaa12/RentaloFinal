package com.example.rentaloapp; // Asegúrate de que el paquete sea correcto

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class AuthViewModel extends AndroidViewModel {

    // Simulación de respuesta de autenticación (puedes adaptarla)
    public static class AuthResponse {
        public String token = "dummy_token";
        public User user;
    }

    // Simulación del objeto User
    public static class User {
        public String name;
        // Agrega otros campos si son necesarios
    }

    // LiveData para manejar el estado de la autenticación
    private final MutableLiveData<AuthResponse> _authResponse = new MutableLiveData<>();
    public LiveData<AuthResponse> auth() {
        return _authResponse;
    }

    // LiveData para manejar mensajes de error
    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> error() {
        return _error;
    }

    // Instancia de la base de datos (Modelo/Repositorio)
    private final DatabaseHelper dbHelper;

    public AuthViewModel(Application application) {
        super(application);
        dbHelper = new DatabaseHelper(application); // Inicializa SQLite
    }

    // Método de Registro (Simulación de la llamada a la API/DB)
    public void doRegister(String name, String email, String password, String phone, String role) {

        // Ejecutar la inserción en un hilo secundario (en un Repositorio real)
        // Aquí lo hacemos directamente ya que SQLite es local

        boolean isInserted = dbHelper.insertUser(name, email, password, phone, role);

        if (isInserted) {
            // Registro exitoso: Prepara el objeto de respuesta
            AuthResponse response = new AuthResponse();
            response.user = new User();
            response.user.name = name;

            _authResponse.postValue(response);
            _error.postValue(null); // Limpia cualquier error anterior
        } else {
            // Registro fallido (ej. email duplicado)
            _authResponse.postValue(null);
            _error.postValue("Error: El correo electrónico ya está registrado o hubo un problema en la base de datos.");
        }
    }
}