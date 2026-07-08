package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.destinatarios;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_destinatarios {
    static String TAG = "sql/consultas consulta_de_destinatarios: ";
    static Querys querys;

    public static JSONArray select_destinatarios(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(destinatarios.TABLE_NAME, "empresa_id = " + empresa_id);
            if (json_respuesta.length() == 0) {
                Log.i("select_destinatarios", destinatarios.TABLE_NAME + " no encontrada.");
            } else {
                Log.i("select_destinatarios", "destinatarios encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e("select_destinatarios", "Error al consultar destinatarios", e);
        }
        return json_respuesta;
    }
    public static JSONArray insert_destinatarios(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(destinatarios.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(destinatarios.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + destinatarios.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + destinatarios.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e("select_destinatarios", "Error al consultar destinatarios", e);
        }
        return null;
    }


    public static boolean delete_destinatarios(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(destinatarios.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + destinatarios.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e("select_destinatarios", "Error al consultar destinatarios", e);
        }
        return false;
    }
}
