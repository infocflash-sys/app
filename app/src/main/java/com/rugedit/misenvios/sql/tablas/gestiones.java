package com.rugedit.misenvios.sql.tablas;

public class gestiones {
    public static final String TABLE_NAME = "gestiones";
    public static final String id="id";
    public static final String empresa_id= "empresa_id";
    public static final String cartero_id= "cartero_id";
    public static final String fecha_creacion= "fecha_creacion";

    public static final String estado="estado";
    public static final String fecha_inicio= "fecha_inicio";
    public static final String fecha_fin= "fecha_fin";

    public static final String latitude_inicio="latitude_inicio";
    public static final String longitude_inicio= "longitude_inicio";
    public static final String latitude_fin="latitude_fin";
    public static final String longitude_fin= "longitude_fin";




    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            empresa_id+" INTEGER NOT NULL, " +
            cartero_id+" INTEGER NOT NULL, " +
            fecha_creacion+" TEXT NOT NULL, " +
            estado+" INTEGER NOT NULL, " +
            fecha_inicio+" TEXT NOT NULL, " +
            fecha_fin+" TEXT NOT NULL, " +
            latitude_inicio+" REAL, " +
            longitude_inicio+" REAL, " +
            latitude_fin+" REAL, " +
            longitude_fin+" REAL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;

}
