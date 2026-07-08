package com.rugedit.misenvios.sql.Json;

import com.rugedit.misenvios.sql.tablas.usuarios;

import org.json.JSONException;
import org.json.JSONObject;
public class Usuarios {
    public static JSONObject create(int usuario_id, String api_token, String sucursal_id, String cartero_tipo_id, String email, String password, String apellido_nombre, int empresa_id) throws JSONException {
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONObject usuario = new JSONObject();
        usuario.put(usuarios.usuario_id, usuario_id);
        usuario.put(usuarios.api_token, api_token);
        usuario.put(usuarios.sucursal_id, sucursal_id);
        usuario.put(usuarios.cartero_tipo_id, cartero_tipo_id);
        usuario.put(usuarios.email, email);
        usuario.put(usuarios.password, password);
        usuario.put(usuarios.apellido_nombre, apellido_nombre);
        usuario.put(usuarios.empresa_id, empresa_id);
        usuario.put(usuarios.fecha_local, timestamp);
        return usuario;
    }
}
