package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.estados;

import org.json.JSONException;
import org.json.JSONObject;

public class Estados {
    public static JSONObject create(int estado_id, String estado_nombre, int estado_requiere_foto, int estado_requiere_destinatario, int empresa_id) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject empresa = new JSONObject();
        empresa.put(estados.estado_id, estado_id);
        empresa.put(estados.estado_nombre, estado_nombre);
        empresa.put(estados.estado_requiere_foto, estado_requiere_foto);
        empresa.put(estados.estado_requiere_destinatario, estado_requiere_destinatario);
        empresa.put(estados.empresa_id, empresa_id);
        empresa.put(estados.fecha_local, timestamp);
        return empresa;
    }
}
