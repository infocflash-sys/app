package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.piezas_estados;

import org.json.JSONException;
import org.json.JSONObject;

public class EstadoDePieza {
    public static JSONObject create(int empresa_id, int cartero_id, int recorrido_id, int pieza_id, int estado_id, String foto, String vinculo, String dni, String recibio, double latitude, double longitude, double altitude, double speed, double accuracy, double time, String provider) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject Piezas_estados = new JSONObject();
        Piezas_estados.put(piezas_estados.empresa_id, empresa_id); //int
        Piezas_estados.put(piezas_estados.cartero_id, cartero_id); //int
        Piezas_estados.put(piezas_estados.recorrido_id, recorrido_id); //int
        Piezas_estados.put(piezas_estados.pieza_id, pieza_id); //int
        Piezas_estados.put(piezas_estados.estado_id, estado_id); //int
        Piezas_estados.put(piezas_estados.foto, foto); //String
        Piezas_estados.put(piezas_estados.vinculo, vinculo); //String
        Piezas_estados.put(piezas_estados.dni, dni); //String
        Piezas_estados.put(piezas_estados.recibio, recibio); //String

        Piezas_estados.put(piezas_estados.latitude, latitude); //double
        Piezas_estados.put(piezas_estados.longitude, longitude); //double
        Piezas_estados.put(piezas_estados.altitude, altitude); //double
        Piezas_estados.put(piezas_estados.speed, speed); //double
        Piezas_estados.put(piezas_estados.accuracy, accuracy); //double
        Piezas_estados.put(piezas_estados.time, time);  //double
        Piezas_estados.put(piezas_estados.provider, provider); //String
        Piezas_estados.put(piezas_estados.fecha_local, timestamp);

        return Piezas_estados;
    }
}
