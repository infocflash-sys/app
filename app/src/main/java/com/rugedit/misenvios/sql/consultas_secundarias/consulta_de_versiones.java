package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.versiones;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_versiones {
    static String TAG = "sql/consultas consulta_de_versiones: ";
    static Querys querys;
    public static JSONArray select_versiones(Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(versiones.TABLE_NAME, " 1 ");
            if (json_respuesta.length() == 0) {
                Log.i("select_versiones", versiones.TABLE_NAME + " no encontrada.");
            } else {
                Log.i("select_versiones", "Versiones encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e("select_versiones", "Error al consultar versiones", e);
        }
        return json_respuesta;
    }


    public static JSONArray insert_versiones(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(versiones.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(versiones.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + versiones.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + versiones.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e("insert_versiones", "Error al consultar versiones", e);
        }
        return null;
    }

    public static boolean delete_versiones(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(versiones.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + versiones.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e("delete_versiones", "Error al consultar estados", e);
        }
        return false;
    }


}
