package com.rugedit.misenvios.sql.tablas;

public class usuarios {
    public static final String TABLE_NAME = "usuarios";
    public static final String id="id";
    public static final String usuario_id="usuario_id";
    public static final String api_token= "api_token";
    public static final String sucursal_id= "sucursal_id";
    public static final String cartero_tipo_id= "cartero_tipo_id";
    //private static final String UFecha= "UFecha";
    public static final String email= "email";
    public static final String password= "password";
    public static final String apellido_nombre= "apellido_nombre";
    public static final String empresa_id= "empresa_id";
    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            usuario_id+" INTEGER, " +
            apellido_nombre+" TEXT, " +
            api_token+" TEXT NOT NULL, " +
            sucursal_id+" TEXT NOT NULL, " +
            cartero_tipo_id+" TEXT NOT NULL, " +
            email+" TEXT NOT NULL, " +
            password+" TEXT NOT NULL, " +
            empresa_id+" INTEGER NOT NULL, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
