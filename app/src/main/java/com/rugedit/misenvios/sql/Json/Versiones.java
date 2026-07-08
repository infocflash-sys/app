package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.versiones;

import org.json.JSONException;
import org.json.JSONObject;

public class Versiones {
    public static JSONObject create(int version_actual, int view_mostrar, String view_mensaje_texto, String view_mensaje_color, int boton_mostrar, String boton_mensaje, int empresas_numero, String apk
    ) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject version = new JSONObject();
        version.put(versiones.version_actual, version_actual);

        version.put(versiones.view_mostrar, view_mostrar);
        version.put(versiones.view_mensaje_texto, view_mensaje_texto);
        version.put(versiones.view_mensaje_color, view_mensaje_color);

        version.put(versiones.boton_mostrar, boton_mostrar);
        version.put(versiones.boton_mensaje, boton_mensaje);

        version.put(versiones.empresas_numero, empresas_numero);

        version.put(versiones.apk, apk);
        return version;
    }
}
