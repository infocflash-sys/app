package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.ultima_coneccion_novedad;

import org.json.JSONException;
import org.json.JSONObject;

public class Ultima_coneccion_novedad {
    public static JSONObject create() throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject resp = new JSONObject();
        resp.put(ultima_coneccion_novedad.fecha_local, timestamp);
        return resp;
    }
}
