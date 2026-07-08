package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.mensajes;

import org.json.JSONException;
import org.json.JSONObject;

public class Mensajes {
    public static JSONObject create(int version, int mostrar_view_mensaje, int mostrar_button_view, String mensaje, String mensaje_color, int bloquear_apk, String mensaje_button, int numero_de_empresa) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject gps = new JSONObject();
        gps.put(mensajes.version, version);
        gps.put(mensajes.mostrar_view_mensaje, mostrar_view_mensaje);
        gps.put(mensajes.mostrar_button_view, mostrar_button_view);
        gps.put(mensajes.mensaje, mensaje);
        gps.put(mensajes.mensaje_color, mensaje_color);
        gps.put(mensajes.bloquear_apk, bloquear_apk);
        gps.put(mensajes.mensaje_button, mensaje_button);
        gps.put(mensajes.numero_de_empresa, numero_de_empresa);
        gps.put(mensajes.fecha_local, timestamp);
        return gps;
    }
}
