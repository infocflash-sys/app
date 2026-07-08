package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.piezas;

import org.json.JSONException;
import org.json.JSONObject;

public class Piezas {
    public static JSONObject create(int empresa_id, int user_id, int recorrido_id, int pieza_id, int estado_id, String estado_nombre, double latitud, double longitud, String destinatario, String domicilio, String codigo_postal, String localidad, String mail_dest, String celular_dest, int orden_de_recorrido, int omitir_gestion, int omitir_orden, int omitir_ubicacion) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject pieza = new JSONObject();

        pieza.put(piezas.empresa_id, empresa_id);
        pieza.put(piezas.user_id, user_id);
        pieza.put(piezas.recorrido_id, recorrido_id);
        pieza.put(piezas.pieza_id, pieza_id);
        pieza.put(piezas.estado_id, estado_id);
        pieza.put(piezas.estado_nombre, estado_nombre);
        pieza.put(piezas.latitud, latitud);
        pieza.put(piezas.longitud, longitud);
        pieza.put(piezas.destinatario, destinatario);
        pieza.put(piezas.domicilio, domicilio);
        pieza.put(piezas.codigo_postal, codigo_postal);
        pieza.put(piezas.localidad, localidad);
        pieza.put(piezas.mail_dest, mail_dest);
        pieza.put(piezas.celular_dest, celular_dest);
        pieza.put(piezas.orden_de_recorrido, orden_de_recorrido);
        pieza.put(piezas.omitir_gestion, omitir_gestion);
        pieza.put(piezas.omitir_orden, omitir_orden);
        pieza.put(piezas.omitir_ubicacion, omitir_ubicacion);
        pieza.put(piezas.fecha_local, timestamp);

        return pieza;
    }
}
