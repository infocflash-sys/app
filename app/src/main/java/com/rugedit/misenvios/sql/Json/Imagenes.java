package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.imagenes;

import org.json.JSONException;
import org.json.JSONObject;

public class Imagenes {
    public static JSONObject create(String file, int empresa_id) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject gps = new JSONObject();
        gps.put(imagenes.file, file);
        gps.put(imagenes.empresa_id, empresa_id);
        gps.put(imagenes.fecha_local, timestamp);
        return gps;
    }
}
