package com.rugedit.misenvios.sql.Json;

import org.json.JSONException;
import org.json.JSONObject;

public class GPSs {
    public static JSONObject create(int empresa_id, int cartero_id, int recorrido_id, double latitude, double longitude, double altitude, double speed, float accuracy, long time, String provider, float distance, int repeticion, int repeticion_fecha) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject gps = new JSONObject();
        gps.put(com.rugedit.misenvios.sql.tablas.gps.empresa_id, empresa_id);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.cartero_id, cartero_id);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.recorrido_id, recorrido_id);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.latitude, latitude);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.longitude, longitude);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.altitude, altitude);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.speed, speed);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.accuracy, accuracy);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.time, time);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.provider, provider);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.distance, distance);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.repeticion, repeticion);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.repeticion_fecha, repeticion_fecha);
        gps.put(com.rugedit.misenvios.sql.tablas.gps.fecha_local, timestamp);
        return gps;
    }
}
