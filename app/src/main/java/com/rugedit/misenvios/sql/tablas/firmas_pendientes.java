package com.rugedit.misenvios.sql.tablas;

public class firmas_pendientes {
    public static final String TABLE_NAME = "firmas_pendientes";

    public static final String id = "id";
    public static final String pieza_id = "pieza_id";
    public static final String empresa_id = "empresa_id";
    public static final String nombre_archivo = "nombre_archivo";
    public static final String fecha_local = "fecha_local";

    public static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
            id + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            pieza_id + " INTEGER NOT NULL, " +
            empresa_id + " INTEGER NOT NULL, " +
            nombre_archivo + " TEXT NOT NULL, " +
            fecha_local + " TEXT NOT NULL" +
            ");";

    public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
}