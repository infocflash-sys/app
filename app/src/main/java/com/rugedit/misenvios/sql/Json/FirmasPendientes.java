package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.firmas_pendientes;

import org.json.JSONException;
import org.json.JSONObject;

public class FirmasPendientes {
    public static JSONObject create(int pieza_id, int empresa_id, String nombre_archivo) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject json = new JSONObject();
        json.put(firmas_pendientes.pieza_id, pieza_id);
        json.put(firmas_pendientes.empresa_id, empresa_id);
        json.put(firmas_pendientes.nombre_archivo, nombre_archivo);
        json.put(firmas_pendientes.fecha_local, timestamp);
        return json;
    }
}