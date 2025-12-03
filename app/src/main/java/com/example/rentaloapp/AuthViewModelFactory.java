package com.example.rentaloapp; // Asegúrate de que el paquete sea correcto

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class AuthViewModelFactory implements ViewModelProvider.Factory {

    private final Application mApplication;

    public AuthViewModelFactory(Application application) {
        mApplication = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            // Retorna una nueva instancia de AuthViewModel con el contexto de la aplicación
            return (T) new AuthViewModel(mApplication);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}