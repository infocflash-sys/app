package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.destinatarios;
import com.rugedit.misenvios.sql.tablas.estados;

import org.json.JSONException;
import org.json.JSONObject;

public class Destinatarios {
    public static JSONObject create(int destinatario_id, String nombre, int empresa_id) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject destinatario = new JSONObject();
        destinatario.put(destinatarios.destinatario_id, destinatario_id);
        destinatario.put(destinatarios.nombre, nombre);
        destinatario.put(destinatarios.empresa_id, empresa_id);
        destinatario.put(estados.fecha_local, timestamp);
        return destinatario;
    }

}
