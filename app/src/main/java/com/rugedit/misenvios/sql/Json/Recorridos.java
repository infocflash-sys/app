package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.recorridos;

import org.json.JSONException;
import org.json.JSONObject;

public class Recorridos {
    public static JSONObject create(int empresa_id, int ruta_id, int aceptada, int ejecuta_hoy, int piezas_totales, int piezas_pendientes, String vencimiento) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject recorrido = new JSONObject();
        recorrido.put(recorridos.empresa_id, empresa_id);
        recorrido.put(recorridos.ruta_id, ruta_id);
        recorrido.put(recorridos.aceptada, aceptada);
        recorrido.put(recorridos.ejecuta_hoy, ejecuta_hoy);
        recorrido.put(recorridos.piezas_totales, piezas_totales);
        recorrido.put(recorridos.piezas_pendientes, piezas_pendientes);
        recorrido.put(recorridos.vencimiento, vencimiento);
        recorrido.put(recorridos.fecha_local, timestamp);

        return recorrido;
    }
}
