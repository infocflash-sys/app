package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.piezas_estados_negados;

import org.json.JSONException;
import org.json.JSONObject;

public class Piezas_estados_negados {
    public static JSONObject create(int user_id, int pieza_id, int recorrido, int estado, String mensaje, int empresa_id) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject resp = new JSONObject();
        resp.put(piezas_estados_negados.user_id, user_id);
        resp.put(piezas_estados_negados.pieza_id, pieza_id);
        resp.put(piezas_estados_negados.recorrido, recorrido);
        resp.put(piezas_estados_negados.empresa_id, empresa_id);
        resp.put(piezas_estados_negados.estado, estado);
        resp.put(piezas_estados_negados.mensaje, mensaje);
        resp.put(piezas_estados_negados.fecha_local, timestamp);
        return resp;
    }
}
