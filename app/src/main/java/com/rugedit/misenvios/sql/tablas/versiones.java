package com.rugedit.misenvios.sql.tablas;

public class versiones {

    private static final String DATABASE_NAME = "Spp";
    public static final String TABLE_NAME = "versiones";
    private static final String id="id";
    public static final String version_actual="version_actual";
    public static final String view_mostrar= "view_mostrar";
    public static final String view_mensaje_texto= "view_mensaje_texto";
    public static final String view_mensaje_color= "view_mensaje_color";
    public static final String boton_mostrar= "boton_mostrar";
    public static final String boton_mensaje= "boton_mensaje";
    public static final String empresas_numero= "empresas_numero";
    public static final String apk= "apk";



    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            version_actual+" REAL NOT NULL, " +
            view_mostrar+" REAL, " +
            view_mensaje_texto+" TEXT NOT NULL, " +
            view_mensaje_color+" TEXT NOT NULL, " +
            boton_mostrar+" REAL, " +
            boton_mensaje+" TEXT NOT NULL, " +
            empresas_numero+" REAL, " +
            apk+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
