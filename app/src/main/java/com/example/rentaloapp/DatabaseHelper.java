package com.example.rentaloapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.text.DecimalFormat; // Importado para el formato de moneda (aunque no se usa aquí)
import java.time.LocalDate;
import android.util.Log;

// Clases Modelo (Asumimos que están en archivos separados en el mismo paquete)
import com.example.rentaloapp.Property;
import com.example.rentaloapp.Room;
import com.example.rentaloapp.TenantDetail;
import com.example.rentaloapp.Debtor;
import com.example.rentaloapp.TenantPaymentDetail;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "RentaloApp.db";
    public static final int DATABASE_VERSION = 7;

    // --- Tabla USERS ---
    public static final String TABLE_NAME = "users";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "FULLNAME";
    public static final String COL_3 = "EMAIL";
    public static final String COL_4 = "PASSWORD";
    public static final String COL_5 = "PHONE";
    public static final String COL_6 = "USER_ROLE";
    public static final String COL_7 = "NOTIF_MESSAGE"; // Agregado para notificaciones

    // --- Tabla PROPERTIES ---
    public static final String PROPERTY_TABLE_NAME = "properties";
    public static final String PROP_COL_1 = "ID";
    public static final String PROP_COL_2 = "USER_ID";
    public static final String PROP_COL_3 = "NAME";
    public static final String PROP_COL_4 = "ADDRESS";
    public static final String PROP_COL_5 = "DESCRIPTION";
    public static final String PROP_COL_6 = "LATITUDE";
    public static final String PROP_COL_7 = "LONGITUDE";

    // --- Tabla ROOMS (ACTÚA COMO CONTRATO) ---
    public static final String ROOM_TABLE_NAME = "rooms";
    public static final String ROOM_COL_1 = "ID";
    public static final String ROOM_COL_2 = "PROPERTY_ID";
    public static final String ROOM_COL_3 = "NAME_NUMBER";
    public static final String ROOM_COL_4 = "RENT_PRICE";
    public static final String ROOM_COL_5 = "STATUS";
    public static final String ROOM_COL_6 = "TENANT_ID";
    public static final String ROOM_COL_7 = "PAYMENT_DAY";

    // --- Tabla PAYMENT_REQUESTS ---
    public static final String PAYMENT_REQUESTS_TABLE = "payment_requests";
    public static final String PR_COL_1 = "ID";
    public static final String PR_COL_2 = "TENANT_ID";
    public static final String PR_COL_3 = "ROOM_ID";
    public static final String PR_COL_4 = "AMOUNT";
    public static final String PR_COL_5 = "DATE_REQUESTED";
    public static final String PR_COL_6 = "STATUS";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_2 + " TEXT," +
                COL_3 + " TEXT UNIQUE," +
                COL_4 + " TEXT," +
                COL_5 + " TEXT," +
                COL_6 + " TEXT," +
                COL_7 + " TEXT" + // Agregar columna de notificación
                ")";
        db.execSQL(CREATE_USER_TABLE);

        String CREATE_PROPERTY_TABLE = "CREATE TABLE " + PROPERTY_TABLE_NAME + " (" +
                PROP_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                PROP_COL_2 + " INTEGER," +
                PROP_COL_3 + " TEXT," +
                PROP_COL_4 + " TEXT," +
                PROP_COL_5 + " TEXT," +
                PROP_COL_6 + " REAL," +
                PROP_COL_7 + " REAL" +
                ")";
        db.execSQL(CREATE_PROPERTY_TABLE);

        String CREATE_ROOM_TABLE = "CREATE TABLE " + ROOM_TABLE_NAME + " (" +
                ROOM_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                ROOM_COL_2 + " INTEGER," +
                ROOM_COL_3 + " TEXT," +
                ROOM_COL_4 + " REAL," +
                ROOM_COL_5 + " TEXT DEFAULT 'Disponible'," +
                ROOM_COL_6 + " INTEGER DEFAULT -1," +
                ROOM_COL_7 + " INTEGER DEFAULT 5" +
                ")";
        db.execSQL(CREATE_ROOM_TABLE);

        String CREATE_PAYMENT_REQUESTS_TABLE = "CREATE TABLE " + PAYMENT_REQUESTS_TABLE + " (" +
                PR_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                PR_COL_2 + " INTEGER," +
                PR_COL_3 + " INTEGER," +
                PR_COL_4 + " REAL," +
                PR_COL_5 + " TEXT," +
                PR_COL_6 + " TEXT DEFAULT 'PENDIENTE'" +
                ")";
        db.execSQL(CREATE_PAYMENT_REQUESTS_TABLE);
    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + PAYMENT_REQUESTS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + ROOM_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + PROPERTY_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ---------------------- MÉTODOS DE USUARIO (USERS) ------------------------------------

    public boolean insertUser(String fullname, String email, String password, String phone, String userRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, fullname);
        contentValues.put(COL_3, email);
        contentValues.put(COL_4, password);
        contentValues.put(COL_5, phone);
        contentValues.put(COL_6, userRole);
        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_1};
        String selection = COL_3 + " = ?" + " AND " + COL_4 + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        int cursorCount = cursor.getCount();
        cursor.close();
        return cursorCount > 0;
    }

    public String getFullName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_2};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        String name = null;
        if (cursor.moveToFirst()) {
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
        }
        cursor.close();
        return name;
    }

    public String getRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_6};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(COL_6));
        }
        cursor.close();
        return role;
    }

    public long getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_1};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_1));
        }
        cursor.close();
        return userId;
    }

    /**
     * Obtiene una lista de nombres y emails de usuarios con el rol 'Inquilino' para el autocompletado.
     */
    public ArrayList<String> getTenantNamesForAutocomplete() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> tenantList = new ArrayList<>();

        String selectQuery = "SELECT " + COL_2 + ", " + COL_3 +
                " FROM " + TABLE_NAME +
                " WHERE " + COL_6 + " = ?";

        Cursor cursor = db.rawQuery(selectQuery, new String[]{"Inquilino"});

        if (cursor.moveToFirst()) {
            do {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_3));
                tenantList.add(fullName + " (" + email + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tenantList;
    }

    public String getTenantInfoById(long tenantId) {
        if (tenantId == -1) return null;

        SQLiteDatabase db = this.getReadableDatabase();
        String tenantInfo = null;
        String selectQuery = "SELECT " + COL_2 + ", " + COL_3 + " FROM " + TABLE_NAME + " WHERE " + COL_1 + " = " + tenantId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            String fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_3));
            tenantInfo = fullName + " (" + email + ")";
        }
        cursor.close();
        return tenantInfo;
    }

    /**
     * Obtiene todos los detalles de un usuario a partir de su ID.
     */
    public Cursor getUserDetailsById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_2, COL_3, COL_5, COL_6};
        String selection = COL_1 + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        return db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
    }

    /**
     * Actualiza el nombre completo y el teléfono del usuario.
     */
    public boolean updateProfile(long userId, String fullName, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_2, fullName);
        contentValues.put(COL_5, phone);

        int result = db.update(TABLE_NAME,
                contentValues,
                COL_1 + " = ?",
                new String[]{String.valueOf(userId)});

        return result > 0;
    }

    /**
     * Verifica la contraseña actual y actualiza la contraseña del usuario con el nuevo valor.
     */
    public boolean updatePassword(long userId, String currentPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        String selection = COL_1 + " = ? AND " + COL_4 + " = ?";
        String[] selectionArgs = {String.valueOf(userId), currentPassword};

        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);

        boolean passwordMatches = cursor != null && cursor.getCount() > 0;

        if (cursor != null) {
            cursor.close();
        }

        if (passwordMatches) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_4, newPassword);

            int result = db.update(TABLE_NAME,
                    contentValues,
                    COL_1 + " = ?",
                    new String[]{String.valueOf(userId)});

            return result > 0;
        } else {
            return false;
        }
    }

    /**
     * Actualiza el mensaje de notificación para un usuario específico (inquilino).
     */
    public boolean updateNotificationMessage(long userId, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_7, message);

        int result = db.update(TABLE_NAME,
                contentValues,
                COL_1 + " = ?",
                new String[]{String.valueOf(userId)});

        return result > 0;
    }

    /**
     * Obtiene el mensaje de notificación actual para un inquilino.
     */
    public String getNotificationMessage(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String message = null;
        String[] columns = {COL_7};
        String selection = COL_1 + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            message = cursor.getString(cursor.getColumnIndexOrThrow(COL_7));
        }
        cursor.close();
        return message != null ? message : "";
    }


    /**
     * Obtiene todos los inquilinos ocupados que pertenecen a propiedades de un dueño específico.
     */
    public ArrayList<TenantDetail> getOccupiedTenantsByOwner(long ownerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<TenantDetail> tenantList = new ArrayList<>();

        // Consulta que une las tres tablas y filtra por el ID del dueño.
        String selectQuery = "SELECT " +
                "T1." + ROOM_COL_3 + ", " +   // 0: Room Name/Number
                "T2." + COL_2 + ", " +        // 1: User Full Name
                "T2." + COL_3 + ", " +        // 2: User Email
                "T2." + COL_5 + ", " +        // 3: User Phone Number
                "T1." + ROOM_COL_7 +          // 4: PAYMENT_DAY
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + TABLE_NAME + " T2" + " ON T1." + ROOM_COL_6 + " = " + "T2." + COL_1 +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " WHERE T1." + ROOM_COL_6 + " != -1" +
                " AND T3." + PROP_COL_2 + " = ?";

        String[] selectionArgs = {String.valueOf(ownerId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                try {
                    String roomNumber = cursor.getString(0);
                    String fullName = cursor.getString(1);
                    String email = cursor.getString(2);
                    String phoneNumber = cursor.getString(3);
                    int paymentDay = cursor.getInt(4);

                    TenantDetail tenant = new TenantDetail(
                            fullName,
                            email,
                            phoneNumber,
                            roomNumber,
                            paymentDay
                    );
                    tenantList.add(tenant);
                } catch (Exception e) {
                    // Ignora filas con errores de datos
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tenantList;
    }


    // ---------------------- MÉTODOS DE PROPIEDAD (PROPERTIES) ----------------------------

    public boolean insertProperty(long userId, String name, String address, String description, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(PROP_COL_2, userId);
        contentValues.put(PROP_COL_3, name);
        contentValues.put(PROP_COL_4, address);
        contentValues.put(PROP_COL_5, description);
        contentValues.put(PROP_COL_6, latitude);
        contentValues.put(PROP_COL_7, longitude);
        long result = db.insert(PROPERTY_TABLE_NAME, null, contentValues);
        return result != -1;
    }

    public ArrayList<Property> getPropertiesByUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Property> propertyList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + PROPERTY_TABLE_NAME + " WHERE " + PROP_COL_2 + " = " + userId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Property prop = new Property();
                prop.id = cursor.getLong(cursor.getColumnIndexOrThrow(PROP_COL_1));
                prop.name = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_3));
                prop.address = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_4));
                prop.description = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_5));
                prop.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(PROP_COL_6));
                prop.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(PROP_COL_7));
                propertyList.add(prop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return propertyList;
    }

    public int getPropertyCount(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "SELECT COUNT(*) FROM " + PROPERTY_TABLE_NAME + " WHERE " + PROP_COL_2 + " = " + userId;
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ---------------------- MÉTODOS DE HABITACIÓN (ROOMS) -------------------------------

    public boolean insertRoom(long propertyId, String nameNumber, double rentPrice, int paymentDay) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ROOM_COL_2, propertyId);
        contentValues.put(ROOM_COL_3, nameNumber);
        contentValues.put(ROOM_COL_4, rentPrice);
        contentValues.put(ROOM_COL_5, "Disponible");
        contentValues.put(ROOM_COL_6, -1);
        contentValues.put(ROOM_COL_7, paymentDay); // Usar el valor dinámico
        long result = db.insert(ROOM_TABLE_NAME, null, contentValues);
        return result != -1;
    }

    /**
     * Obtiene todos los datos de una habitación por su ID.
     */
    public Room getRoomById(long roomId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Room room = null;
        String selectQuery = "SELECT * FROM " + ROOM_TABLE_NAME + " WHERE " + ROOM_COL_1 + " = " + roomId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            room = new Room();
            room.id = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_1));
            room.propertyId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_2));
            room.nameNumber = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_3));
            room.rentPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(ROOM_COL_4));
            room.status = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_5));
            room.tenantId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_6));
            // Asegurando lectura del día de pago (ROOM_COL_7) - Asume que Room.java tiene paymentDay
            // room.paymentDay = cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_COL_7));
        }
        cursor.close();
        return room;
    }

    public ArrayList<Room> getRoomsByProperty(long propertyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Room> roomList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + ROOM_TABLE_NAME + " WHERE " + ROOM_COL_2 + " = " + propertyId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.id = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_1));
                room.propertyId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_2));
                room.nameNumber = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_3));
                room.rentPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(ROOM_COL_4));
                room.status = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_5));
                room.tenantId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_6));
                // Aquí también debería leerse ROOM_COL_7 si el modelo Room lo tiene
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return roomList;
    }

    /**
     * Asigna un inquilino y cambia el estado de la habitación a 'Ocupado'.
     */
    public boolean assignTenantToRoom(long roomId, long tenantId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_6, tenantId);
        contentValues.put(ROOM_COL_5, status);

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }

    /**
     * Actualiza el precio de alquiler para una habitación (usado en modo edición de contrato).
     */
    public boolean updateRoomContractDetails(long roomId, double rentPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_4, rentPrice); // Actualiza solo el precio

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }

    /**
     * Actualiza el día de pago para una habitación.
     */
    public boolean updateRoomPaymentDay(long roomId, int paymentDay) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_7, paymentDay); // Actualiza la nueva columna

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }


    /**
     * Libera una habitación, restableciendo el estado a 'Disponible' y el TENANT_ID a -1.
     */
    public boolean freeRoom(long roomId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // Restablecer los valores
        contentValues.put(ROOM_COL_6, -1); // TENANT_ID = -1 (Sin inquilino)
        contentValues.put(ROOM_COL_5, "Disponible"); // STATUS = Disponible

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }

    // ---------------------- MÉTODOS DE CALENDARIO Y DEUDAS -------------------------------

    /**
     * Obtiene el monto de renta (alquiler) actual asignado al inquilino.
     * * ¡NUEVO MÉTODO REQUERIDO PARA PAYMENT ACTIVITY!
     * @param tenantId El ID del inquilino logueado.
     * @return El monto del alquiler como double. Devuelve 0.0 si no se encuentra.
     */
    public double getCurrentRentAmount(long tenantId) {
        SQLiteDatabase db = this.getReadableDatabase();
        double amount = 0.0;

        String query = "SELECT " + ROOM_COL_4 +
                " FROM " + ROOM_TABLE_NAME +
                " WHERE " + ROOM_COL_6 + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(tenantId)});

        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(ROOM_COL_4);
            if (columnIndex != -1 && !cursor.isNull(columnIndex)) {
                amount = cursor.getDouble(columnIndex);
            }
        }
        cursor.close();
        return amount;
    }

    /**
     * Calcula y devuelve una cadena de texto con el resumen de la fecha de vencimiento.
     * * ¡NUEVO MÉTODO REQUERIDO PARA PAYMENT ACTIVITY!
     * @param tenantId El ID del inquilino logueado.
     * @return Una cadena de texto con el día de vencimiento (Ej: "Día 05 de cada mes").
     */
    public String getNextDueDateString(long tenantId) {
        // Reutilizamos el método existente getPaymentDayByTenantId
        int paymentDay = getPaymentDayByTenantId(tenantId);

        if (paymentDay >= 1 && paymentDay <= 31) {
            return String.format(java.util.Locale.getDefault(), "Día %02d de cada mes", paymentDay);
        } else {
            return "Fecha no establecida";
        }
    }

    public ArrayList<Debtor> getPaymentsForDay(int dayOfMonth, long ownerId) {
        ArrayList<Debtor> payments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Consulta que une HABITACIONES (T1), USUARIOS-Inquilinos (T2), PROPIEDADES (T3) y USUARIOS-Propietarios (T4)
        String selectQuery = "SELECT " +
                "T1." + ROOM_COL_3 + ", " + // 0: Room Name/Number
                "T1." + ROOM_COL_4 + ", " + // 1: Rent Price
                "T2." + COL_2 + ", " +           // 2: User Full Name (Inquilino)
                "T2." + COL_5 + ", " +           // 3: User Phone Number (Inquilino)
                "T4." + COL_2 +                  // 4: Owner Full Name (Propietario)
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + TABLE_NAME + " T2" + " ON T1." + ROOM_COL_6 + " = " + "T2." + COL_1 +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " INNER JOIN " + TABLE_NAME + " T4" + " ON T3." + PROP_COL_2 + " = T4." + COL_1 +
                " WHERE T1." + ROOM_COL_7 + " = ?" +
                " AND T3." + PROP_COL_2 + " = ?";

        String[] selectionArgs = {String.valueOf(dayOfMonth), String.valueOf(ownerId)};
        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                String roomNumber = cursor.getString(0);
                double rentPrice = cursor.getDouble(1);
                String fullName = cursor.getString(2);
                String phoneNumber = cursor.getString(3);
                String ownerName = cursor.getString(4);

                String debtorName = fullName + " (Habitación: " + roomNumber + ")";

                payments.add(new Debtor(
                        debtorName,
                        rentPrice,
                        phoneNumber,
                        ownerName
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        return payments;
    }

    public ArrayList<Integer> getActivePaymentDays(long ownerId) {
        ArrayList<Integer> paymentDays = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT DISTINCT T1." + ROOM_COL_7 +
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " WHERE T1." + ROOM_COL_6 + " != -1" +
                " AND T3." + PROP_COL_2 + " = ?";

        String[] selectionArgs = {String.valueOf(ownerId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                int day = cursor.getInt(0);
                if (day >= 1 && day <= 31) {
                    paymentDays.add(day);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        return paymentDays;
    }

    // MÉTODO YA EXISTENTE Y CORRECTO (Para InquilinoHomeActivity)
    public int getPaymentDayByTenantId(long tenantId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int paymentDay = 5;

        String[] columns = {ROOM_COL_7};
        String selection = ROOM_COL_6 + " = ?";
        String[] selectionArgs = {String.valueOf(tenantId)};

        Cursor cursor = db.query(ROOM_TABLE_NAME, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            paymentDay = cursor.getInt(0);
        }

        cursor.close();
        return paymentDay;
    }

    /**
     * Obtiene los pagos que el inquilino debe realizar en un día específico del mes.
     */
    public ArrayList<TenantPaymentDetail> getPaymentsOwedByTenant(int dayOfMonth, long tenantId) {
        ArrayList<TenantPaymentDetail> payments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // T1: ROOMS
        // T2: PROPERTIES
        // T3: USERS (Propietarios)

        String query = "SELECT " +
                "T1." + ROOM_COL_1 + ", " +       // 0: Room ID
                "T3." + COL_2 + ", " +            // 1: Owner Name
                "T3." + COL_5 + ", " +            // 2: Owner Phone
                "T1." + ROOM_COL_4 + ", " +       // 3: Rent Price
                "T2." + PROP_COL_4 +              // 4: Property Address
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " LEFT JOIN " + PROPERTY_TABLE_NAME + " T2 ON T1." + ROOM_COL_2 + " = T2." + PROP_COL_1 +
                " LEFT JOIN " + TABLE_NAME + " T3 ON T2." + PROP_COL_2 + " = T3." + COL_1 +
                " WHERE T1." + ROOM_COL_6 + " = ? AND T1." + ROOM_COL_7 + " = ?";

        String[] selectionArgs = {String.valueOf(tenantId), String.valueOf(dayOfMonth)};
        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                long cId = cursor.getLong(0);
                String oName = cursor.getString(1);
                String oPhone = cursor.getString(2);
                double amt = cursor.getDouble(3);
                String address = cursor.getString(4);

                TenantPaymentDetail detail = new TenantPaymentDetail(cId, oName, oPhone, amt, address);
                payments.add(detail);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return payments;
    }
    public ArrayList<Room> getSearchRooms(String query) {
        ArrayList<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = "T1." + ROOM_COL_5 + " = 'Disponible'"; // STATUS = Disponible

        // Intenta parsear la query como un precio máximo
        Double maxPrice = null;
        try {
            maxPrice = Double.parseDouble(query.trim());
        } catch (NumberFormatException e) {
            // No es un número, es un texto (ciudad/barrio/nombre)
        }

        if (maxPrice != null) {
            // Filtrar por precio máximo
            selection += " AND T1." + ROOM_COL_4 + " <= " + maxPrice;
        } else if (!query.isEmpty()) {
            // Filtrar por texto (nombre de la propiedad o dirección)
            String likeQuery = "'%" + query.trim().toLowerCase() + "%'";
            selection += " AND (LOWER(T2." + PROP_COL_3 + ") LIKE " + likeQuery +
                    " OR LOWER(T2." + PROP_COL_4 + ") LIKE " + likeQuery + ")";
        }

        // Consulta que une ROOMS (T1) y PROPERTIES (T2)
        // ---------------------------------------------------------------------
        String selectQuery = "SELECT " +
                "T1." + ROOM_COL_1 + ", " +       // 0: ID del Cuarto
                "T1." + ROOM_COL_3 + ", " +       // 1: Nombre/Número del Cuarto
                "T1." + ROOM_COL_4 + ", " +       // 2: Precio de Renta
                "T2." + PROP_COL_3 + ", " +       // 3: Nombre de la Propiedad
                "T2." + PROP_COL_4 + ", " +       // 4: Dirección
                "T2." + PROP_COL_6 + ", " +       // 5: Latitud
                "T2." + PROP_COL_7 + ", " +       // 6: Longitud
                "T2." + PROP_COL_2 +              // 7: ID del Propietario
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T2" +
                " ON T1." + ROOM_COL_2 + " = T2." + PROP_COL_1 +
                " WHERE " + selection;
        // ---------------------------------------------------------------------

        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.id = cursor.getLong(0);
                room.nameNumber = cursor.getString(1);
                room.rentPrice = cursor.getDouble(2);
                room.propertyName = cursor.getString(3);
                room.address = cursor.getString(4);
                room.latitude = cursor.getDouble(5);
                room.longitude = cursor.getDouble(6);

                room.ownerId = cursor.getLong(7); // Asignación del Owner ID

                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return roomList;
    }
    /**
     * Obtiene el nombre, el email y el número de teléfono del usuario (propietario) por ID.
     * @param userId ID del propietario.
     * @return String array {Nombre, Email, Teléfono} o null si no se encuentra.
     */
    public String[] getOwnerContact(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] contactInfo = null;

        // COL_2: FULLNAME, COL_3: EMAIL, COL_5: PHONE
        String[] columns = {COL_2, COL_3, COL_5};
        String selection = COL_1 + " = ?"; // COL_1: ID
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_3));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_5));

            contactInfo = new String[]{name, email, phone};
        }
        cursor.close();
        return contactInfo;
    }
    /**
     * Obtiene el ID del usuario (propietario) asociado a una propiedad.
     * @param propertyId ID de la propiedad.
     * @return El USER_ID del propietario, o -1 si no se encuentra.
     */
    public long getOwnerIdByPropertyId(long propertyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        long ownerId = -1;

        String[] columns = {PROP_COL_2}; // PROP_COL_2 es USER_ID en la tabla PROPERTIES
        String selection = PROP_COL_1 + " = ?";
        String[] selectionArgs = {String.valueOf(propertyId)};

        Cursor cursor = db.query(PROPERTY_TABLE_NAME, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            ownerId = cursor.getLong(cursor.getColumnIndexOrThrow(PROP_COL_2));
        }
        cursor.close();
        return ownerId;
    }

    /**
     * Obtiene todas las solicitudes de pago PENDIENTES asociadas a las propiedades de un dueño específico.
     * Realiza un JOIN entre PaymentRequests, Rooms y Users (Inquilinos).
     * @param ownerId El ID del propietario logueado.
     * @return ArrayList<PaymentRequest> con las solicitudes pendientes.
     */
    public ArrayList<PaymentRequest> getPendingPaymentRequests(long ownerId) {
        ArrayList<PaymentRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // T1: PAYMENT_REQUESTS (Solicitud pendiente)
        // T2: USERS (Inquilino, para el nombre y teléfono)
        // T3: ROOMS (Habitación, para el número y ID del contrato)
        // T4: PROPERTIES (Propiedad, para filtrar por ownerId)

        String query = "SELECT " +
                "T1." + PR_COL_1 + ", " +         // 0: ID Solicitud
                "T1." + PR_COL_2 + ", " +         // 1: TENANT_ID
                "T1." + PR_COL_3 + ", " +         // 2: ROOM_ID
                "T1." + PR_COL_4 + ", " +         // 3: AMOUNT
                "T1." + PR_COL_5 + ", " +         // 4: DATE_REQUESTED
                "T2." + COL_2 + ", " +            // 5: Nombre del Inquilino (T2.FULLNAME)
                "T3." + ROOM_COL_3 + ", " +       // 6: Número de Habitación (T3.NAME_NUMBER)
                "T2." + COL_5 +                   // 7: Teléfono del Inquilino (T2.PHONE)
                " FROM " + PAYMENT_REQUESTS_TABLE + " T1" +
                " INNER JOIN " + TABLE_NAME + " T2 ON T1." + PR_COL_2 + " = T2." + COL_1 +
                " INNER JOIN " + ROOM_TABLE_NAME + " T3 ON T1." + PR_COL_3 + " = T3." + ROOM_COL_1 +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T4 ON T3." + ROOM_COL_2 + " = T4." + PROP_COL_1 +
                " WHERE T1." + PR_COL_6 + " = 'PENDIENTE'" +
                " AND T4." + PROP_COL_2 + " = ?"; // Filtra por el propietario

        String[] selectionArgs = {String.valueOf(ownerId)};

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(0);
                long tenantId = cursor.getLong(1);
                long roomId = cursor.getLong(2);
                double amount = cursor.getDouble(3);
                String dateRequested = cursor.getString(4);
                String tenantName = cursor.getString(5);
                String roomNumber = cursor.getString(6);
                String tenantPhone = cursor.getString(7);

                // Nota: El status es implícitamente 'PENDIENTE' debido al WHERE
                PaymentRequest request = new PaymentRequest(
                        id,
                        tenantId,
                        roomId,
                        amount,
                        dateRequested,
                        "PENDIENTE",
                        tenantName,
                        roomNumber,
                        tenantPhone
                );
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }
    /**
     * Actualiza el estado de una solicitud de pago (Aceptar o Rechazar).
     * @param requestId El ID de la solicitud de pago a actualizar.
     * @param status El nuevo estado ('ACEPTADO' o 'RECHAZADO').
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean updatePaymentRequestStatus(long requestId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // PR_COL_6 es la columna STATUS en la tabla PAYMENT_REQUESTS
        contentValues.put(PR_COL_6, status);

        int result = db.update(PAYMENT_REQUESTS_TABLE,
                contentValues,
                PR_COL_1 + " = ?", // PR_COL_1 es la columna ID de la solicitud
                new String[]{String.valueOf(requestId)});

        return result > 0;
    }
    public boolean recordPaymentRequest(long tenantId, long roomId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // Obtener la fecha actual
        String dateRequested = java.time.LocalDate.now().toString();

        contentValues.put(PR_COL_2, tenantId); // Correcto: Columna TENANT_ID
        contentValues.put(PR_COL_3, roomId);   // Correcto: Columna ROOM_ID
        contentValues.put(PR_COL_4, amount);
        contentValues.put(PR_COL_5, dateRequested);
        contentValues.put(PR_COL_6, "PENDIENTE");

        long result = db.insert(PAYMENT_REQUESTS_TABLE, null, contentValues);
        return result != -1;
    }
    /**
     * Obtiene el ID de la habitación asociada a un inquilino.
     * * ¡MÉTODO FALTANTE EN CÓDIGO PREVIO!
     */
    public long getRoomIdByTenantId(long tenantId) {
        SQLiteDatabase db = this.getReadableDatabase();
        long roomId = -1;
        String[] columns = {ROOM_COL_1};
        String selection = ROOM_COL_6 + " = ?";
        String[] selectionArgs = {String.valueOf(tenantId)};

        Cursor cursor = db.query(ROOM_TABLE_NAME, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            roomId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_1));
        }
        cursor.close();
        return roomId;
    }
    // Dentro de DatabaseHelper.java

    /**
     * Inserta datos de prueba requeridos para que ReportsActivity funcione.
     * **¡ELIMINAR ESTE MÉTODO UNA VEZ FINALIZADA LA PRUEBA!**
     * NOTA: Asume que el ID del propietario (ownerId) tiene una propiedad (propertyId) y esa propiedad
     * tiene una habitación (roomId) con un inquilino (tenantId).
     */
    public void insertFullTestData(long ownerId, long propertyId, long roomId, long tenantId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Insertar o actualizar el Propietario (Owner)
        ContentValues ownerValues = new ContentValues();
        ownerValues.put(COL_1, ownerId);
        ownerValues.put(COL_2, "Propietario Test");
        ownerValues.put(COL_6, "Propietario");
        db.insertWithOnConflict(TABLE_NAME, null, ownerValues, SQLiteDatabase.CONFLICT_IGNORE);

        // 2. Insertar o actualizar el Inquilino (Tenant)
        ContentValues tenantValues = new ContentValues();
        tenantValues.put(COL_1, tenantId);
        tenantValues.put(COL_2, "Inquilino Test");
        tenantValues.put(COL_6, "Inquilino");
        db.insertWithOnConflict(TABLE_NAME, null, tenantValues, SQLiteDatabase.CONFLICT_IGNORE);

        // 3. Insertar la Propiedad
        ContentValues propValues = new ContentValues();
        propValues.put(PROP_COL_1, propertyId);
        propValues.put(PROP_COL_2, ownerId);
        propValues.put(PROP_COL_4, "Direccion Test");
        db.insertWithOnConflict(PROPERTY_TABLE_NAME, null, propValues, SQLiteDatabase.CONFLICT_IGNORE);

        // 4. Insertar la Habitación y Asignar Inquilino
        ContentValues roomValues = new ContentValues();
        roomValues.put(ROOM_COL_1, roomId);
        roomValues.put(ROOM_COL_2, propertyId);
        roomValues.put(ROOM_COL_6, tenantId); // TENANT_ID
        roomValues.put(ROOM_COL_4, 400.00); // Monto
        roomValues.put(ROOM_COL_5, "Ocupado");
        db.insertWithOnConflict(ROOM_TABLE_NAME, null, roomValues, SQLiteDatabase.CONFLICT_IGNORE);

        // 5. Registrar la Solicitud de Pago (Usando el método que ya creaste)
        this.recordPaymentRequest(tenantId, roomId, 400.00);

        Log.d("DB_TEST", "Datos de prueba insertados: OwnerID=" + ownerId + ", RoomID=" + roomId);
    }
}