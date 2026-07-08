package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Json.Recorridos;
import com.rugedit.misenvios.sql.Json.Ultima_coneccion_novedad;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.recorridos;
import com.rugedit.misenvios.sql.tablas.ultima_coneccion_novedad;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
//consulta_de_ultima_coneccion_gps
public class consulta_de_ultima_coneccion_novedad {
    static String TAG = "sql/consultas consulta_de_ultima_coneccion_novedad: ";
    static Querys querys;
    public static JSONArray select_ultima_coneccion_novedad(Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(ultima_coneccion_novedad.TABLE_NAME, " 1");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, ultima_coneccion_novedad.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar.", e);
        }
        return json_respuesta;
    }

    public static int create_and_update_ultima_coneccion_novedad(Context context) {
        Querys querys = new Querys(context);
        int rowsAffected = 0;
        ContentValues values = new ContentValues();
        try {
            JSONArray ultimas = select_ultima_coneccion_novedad(context);
            if(ultimas.length()>0){
                JSONObject ultimo = new JSONObject();
                ultimo = ultimas.getJSONObject(0);
                int id_t = ultimo.getInt("id");
                //values.put(ultima_coneccion_novedad.id, ultimo.getInt("id"));
                values.put(ultima_coneccion_novedad.fecha_local, ultimo.getString("fecha_local"));
                String whereClause = ultima_coneccion_novedad.id + " = ? ";
                String[] whereArgs = { String.valueOf(id_t)};
                rowsAffected = querys.update_data(ultima_coneccion_novedad.TABLE_NAME, values, whereClause, whereArgs);
                if (rowsAffected > 0) {
                    Log.i(TAG, "Se actualizó");
                } else {
                    Log.w(TAG, "No se encontró");
                }
            }else{
                JSONObject json_row = new JSONObject();
                JSONArray json_rows = new JSONArray();
                json_row = Ultima_coneccion_novedad.create();
                json_rows.put(json_row);
                JSONArray ids = querys.InsertJsonArraySuper(ultima_coneccion_novedad.TABLE_NAME,json_rows);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error al actualizar", e);
            throw new RuntimeException(e);
        }
        return rowsAffected;
    }
}
