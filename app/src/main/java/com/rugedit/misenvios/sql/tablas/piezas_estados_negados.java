package com.rugedit.misenvios.sql.tablas;

public class piezas_estados_negados {
    public static final String TABLE_NAME = "piezas_estados_negados";
    public static final String id="id";
    public static final String user_id="user_id";
    public static final String pieza_id= "pieza_id";
    public static final String recorrido = "recorrido";
    public static final String empresa_id= "empresa_id";
    public static final String estado= "estado";
    public static final String mensaje= "mensaje";
    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            user_id+" INTEGER NOT NULL , " +
            pieza_id+" INTEGER NOT NULL , " +
            recorrido+" INTEGER NOT NULL , " +
            estado+" INT(1) DEFAULT 0, " +
            mensaje+" TEXT, " +
            empresa_id+" INTEGER NOT NULL, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
