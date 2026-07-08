package com.rugedit.misenvios.sql.tablas;

public class estados {
    public static final String TABLE_NAME = "estados";
    public static final String id="id";
    public static final String estado_id="estado_id";
    public static final String estado_nombre="estado_nombre";
    public static final String estado_requiere_foto= "estado_requiere_foto";
    public static final String estado_requiere_destinatario= "estado_requiere_destinatario";


    public static final String empresa_id= "empresa_id";

    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            estado_id+" INTEGER NOT NULL, " +
            estado_nombre+" TEXT, " +
            estado_requiere_foto+" INTEGER, " +
            estado_requiere_destinatario+" INTEGER, " +
            empresa_id+" INTEGER NOT NULL, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
