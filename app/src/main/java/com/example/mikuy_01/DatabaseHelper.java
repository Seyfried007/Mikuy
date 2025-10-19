package com.example.mikuy_01;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Mikuy.db";
    // VERSIÓN INCREMENTADA PARA ACTUALIZAR LA ESTRUCTURA
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_APELLIDO = "apellido";
    public static final String COLUMN_CORREO = "correo";
    public static final String COLUMN_CELULAR = "celular";
    public static final String COLUMN_CONTRASENA = "contrasena";
    // NUEVA COLUMNA
    public static final String COLUMN_ESTATUS = "estatus";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_USUARIOS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOMBRE + " TEXT, " +
                    COLUMN_APELLIDO + " TEXT, " +
                    COLUMN_CORREO + " TEXT UNIQUE, " +
                    COLUMN_CELULAR + " TEXT, " +
                    COLUMN_CONTRASENA + " TEXT, " +
                    // 1 = true (activo), 0 = false (inactivo)
                    COLUMN_ESTATUS + " INTEGER DEFAULT 1" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        onCreate(db);
    }

    /**
     * Comprueba si un usuario existe, la contraseña es correcta Y LA CUENTA ESTÁ ACTIVA.
     */
    public boolean checkUser(String correo, String contrasena) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = { COLUMN_ID };
        // AÑADIMOS LA CONDICIÓN DEL ESTATUS
        String selection = COLUMN_CORREO + " = ?" + " AND " + COLUMN_CONTRASENA + " = ?" + " AND " + COLUMN_ESTATUS + " = 1";
        String[] selectionArgs = { correo, contrasena };

        Cursor cursor = db.query(TABLE_USUARIOS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        // db.close(); // Se recomienda no cerrar la BD aquí para evitar errores.
        return count > 0;
    }

    public Cursor getUserByEmail(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_CORREO + " = ?";
        String[] selectionArgs = { correo };

        return db.query(TABLE_USUARIOS, null, selection, selectionArgs, null, null, null);
    }

    public int updateUser(long id, String nombre, String apellido, String correo, String celular, String contrasena) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, nombre);
        values.put(COLUMN_APELLIDO, apellido);
        values.put(COLUMN_CORREO, correo);
        values.put(COLUMN_CELULAR, celular);
        values.put(COLUMN_CONTRASENA, contrasena);

        return db.update(TABLE_USUARIOS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Desactiva un usuario cambiando su estatus a 0 (false).
     * @param correo El correo del usuario a desactivar.
     * @return el número de filas afectadas.
     */
    public int deactivateUser(String correo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ESTATUS, 0);

        return db.update(TABLE_USUARIOS, values, COLUMN_CORREO + " = ?", new String[]{correo});
    }
}
