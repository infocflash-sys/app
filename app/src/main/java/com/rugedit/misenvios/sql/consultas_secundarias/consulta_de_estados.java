package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.estados;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_estados {
    static String TAG = "sql/consultas consulta_de_estados: ";
    static Querys querys;

    public static JSONArray select_estados(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(estados.TABLE_NAME, "empresa_id = " + empresa_id);
            if (json_respuesta.length() == 0) {
                Log.i(TAG, estados.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "estados encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar estados", e);
        }
        return json_respuesta;
    }
    public static JSONArray insert_estados(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(estados.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + estados.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e("insert_estados", "Error al consultar estados", e);
        }
        return null;
    }


    public static boolean delete_estados(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(estados.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + estados.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e("delete_estados", "Error al consultar estados", e);
        }
        return false;
    }
}
