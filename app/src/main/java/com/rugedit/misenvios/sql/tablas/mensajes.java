package com.rugedit.misenvios.sql.tablas;

public class mensajes {
    public static final String TABLE_NAME = "mensajes";
    public static final String id="id";
    public static final String version= "version";
    public static final String mostrar_view_mensaje= "mostrar_view_mensaje";

    public static final String mostrar_button_view= "mostrar_button_view";
    public static final String mensaje= "mensaje";
    public static final String mensaje_color= "mensaje_color";
    public static final String bloquear_apk= "bloquear_apk";
    public static final String mensaje_button= "mensaje_button";
    public static final String numero_de_empresa= "numero_de_empresa";
    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            version+" INTEGER, " +
            mostrar_view_mensaje+" INTEGER, " +
            mostrar_button_view+" INTEGER, " +
            mensaje+" TEXT, " +
            mensaje_color+" TEXT, " +
            bloquear_apk+" INTEGER, " +
            mensaje_button+" TEXT, " +
            numero_de_empresa+" INTEGER, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
