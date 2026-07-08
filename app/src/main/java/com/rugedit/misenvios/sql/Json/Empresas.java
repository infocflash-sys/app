package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.empresas;

import org.json.JSONException;
import org.json.JSONObject;

public class Empresas {
    public static JSONObject create(int empresa_id, String nombre) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject empresa = new JSONObject();
        empresa.put(empresas.empresa_id, empresa_id);
        empresa.put(empresas.nombre, nombre);
        empresa.put(empresas.fecha_local, timestamp);
        return empresa;
    }
}
