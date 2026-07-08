package com.rugedit.misenvios.sql.tablas;

public class gps {
    public static final String TABLE_NAME = "GPS";
    public static final String id="id";


    public static final String empresa_id= "empresa_id";
    public static final String cartero_id= "cartero_id";
    public static final String recorrido_id="recorrido_id";

    public static final String latitude="latitude";
    public static final String longitude= "longitude";
    public static final String altitude= "altitude";
    public static final String speed= "speed";
    public static final String accuracy= "accuracy";
    public static final String time= "time";
    public static final String provider= "provider";
    public static final String fecha_local= "fecha_local";
    public static final String distance="distance";
    public static final String repeticion="repeticion";
    public static final String repeticion_fecha= "repeticion_fecha";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            empresa_id+" INTEGER NOT NULL, " +
            cartero_id+" INTEGER NOT NULL, " +
            recorrido_id+" INTEGER NOT NULL, " +
            distance+" REAL," +
            latitude+" REAL, " +
            longitude+" REAL, " +
            altitude+" REAL, " +
            speed+" REAL, " +
            accuracy+" REAL, " +
            time+" REAL, " +
            provider+" TEXT, " +
            fecha_local+" TEXT NOT NULL, " +
            repeticion+" INTEGER DEFAULT 0, " +
            repeticion_fecha+" INTEGER  DEFAULT 0 " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
