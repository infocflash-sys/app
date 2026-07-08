package com.rugedit.misenvios.sql.Json;

import org.json.JSONException;
import org.json.JSONObject;

public class Gestiones {
    public static JSONObject create(int empresa_id, int cartero_id, int estado, double latitude_inicio, double longitude_inicio) throws JSONException {
        String fechaDeHoy = (String) android.text.format.DateFormat.format("yyyy-MM-dd", new java.util.Date());
        String fecha_inicio = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject gps = new JSONObject();
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.empresa_id, empresa_id);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.cartero_id, cartero_id);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.fecha_creacion, fechaDeHoy);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.estado, estado);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.fecha_inicio, fecha_inicio);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.fecha_fin, "");
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.latitude_inicio, latitude_inicio);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.longitude_inicio, longitude_inicio);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.latitude_fin, 0);
        gps.put(com.rugedit.misenvios.sql.tablas.gestiones.longitude_fin, 0);
        return gps;
    }
}
