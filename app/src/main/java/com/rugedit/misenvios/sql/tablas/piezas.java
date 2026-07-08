package com.rugedit.misenvios.sql.tablas;

public class piezas {
    public static final String TABLE_NAME = "Piezas";


    public static final String id="id";


    public static final String empresa_id= "empresa_id";
    public static final String user_id="user_id";
    public static final String recorrido_id = "recorrido_id";
    public static final String pieza_id= "pieza_id";
    public static final String estado_id= "estado_id";
    public static final String estado_nombre= "estado_nombre";

    public static final String latitud = "latitud";
    public static final String longitud = "longitud";
    public static final String destinatario= "destinatario";
    public static final String domicilio= "domicilio";
    public static final String codigo_postal= "codigo_postal";
    public static final String localidad= "localidad";
    public static final String mail_dest = "mail_dest";
    public static final String celular_dest = "celular_dest";
    public static final String orden_de_recorrido = "orden_de_recorrido";
    public static final String omitir_gestion = "omitir_gestion";
    public static final String omitir_orden = "omitir_orden";
    public static final String omitir_ubicacion = "omitir_ubicacion";
    public static final String fecha_local= "fecha_local";
    /*
    public static final String pieza_barcode_externo= "pieza_barcode_externo";
    public static final String pieza_datos_varios_uno = "pieza_datos_varios_uno";
    public static final String pieza_estado = "pieza_estado";
    public static final String pieza_tipo_de_estado_id = "pieza_tipo_de_estado_id";
    public static final String pieza_geo_codificado= "pieza_geo_codificado";
    public static final String pieza_cliente = "pieza_cliente";
    */

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +

            empresa_id+" INTEGER NOT NULL, " +
            user_id+" INTEGER NOT NULL , " +
            recorrido_id+" INTEGER, " +
            pieza_id+" INTEGER, " +
            estado_id+" INTEGER, " +
            estado_nombre+" TEXT, " +
            latitud+" REAL, " +
            longitud+" REAL, " +
            destinatario+" TEXT, " +
            domicilio+" TEXT, " +
            codigo_postal+" TEXT, " +
            localidad+" TEXT, " +
            mail_dest +" TEXT, " +
            celular_dest+" TEXT, " +
            orden_de_recorrido+" INTEGER, " +
            omitir_gestion+" INTEGER, " +
            omitir_orden+" INTEGER, " +
            omitir_ubicacion+" INTEGER, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";

            /*
            pieza_barcode_externo+" TEXT, " +
            pieza_datos_varios_uno+" TEXT, " +
            pieza_estado+" TEXT, " +
            pieza_tipo_de_estado_id+" INTEGER, " +
            pieza_geo_codificado+" INTEGER, " +
            pieza_cliente+" TEXT, " +
            */
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
