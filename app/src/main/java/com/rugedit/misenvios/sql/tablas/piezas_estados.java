package com.rugedit.misenvios.sql.tablas;

public class piezas_estados {
    public static final String TABLE_NAME = "piezas_estados";

    public static final String id="id";

    public static final String empresa_id= "empresa_id";
    public static final String cartero_id= "cartero_id";
    public static final String recorrido_id= "recorrido_id";
    public static final String pieza_id= "pieza_id";
    public static final String estado_id= "estado_id";
    //Imagen
    public static final String foto = "foto";
    public static final String vinculo= "vinculo";
    public static final String dni= "dni";
    public static final String recibio= "recibio";

    //GPS
    public static final String latitude="latitude";
    public static final String longitude= "longitude";
    public static final String altitude= "altitude";
    public static final String speed= "speed";
    public static final String accuracy= "accuracy";
    public static final String time= "time";
    public static final String provider= "provider";
    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            empresa_id +" INTEGER NOT NULL, " +
            cartero_id +" INTEGER NOT NULL, " +
            recorrido_id +" INTEGER NOT NULL, " +
            pieza_id +" INTEGER NOT NULL, " +
            estado_id +" INTEGER NOT NULL, " +
            foto +" TEXT, " +
            vinculo +" TEXT, " +
            dni +" TEXT, " +
            recibio +" TEXT, " +

            latitude+" REAL, " +
            longitude+" REAL, " +
            altitude+" REAL, " +
            speed+" REAL, " +
            accuracy+" REAL, " +
            time+" REAL, " +
            provider+" TEXT, " +

            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
