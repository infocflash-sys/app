package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.gps;

import org.json.JSONArray;
import org.json.JSONException;

import java.math.BigDecimal;

public class consulta_de_gps {
    static String TAG = "sql/consultas consulta_de_gps: ";
    static Querys querys;
    public static JSONArray select_gps(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(gps.TABLE_NAME, "empresa_id = " + empresa_id + " ORDER BY " + gps.id + " ASC");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, gps.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }

    public static JSONArray insert_gpss(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(gps.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(gps.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + gps.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + gps.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e("insert_estados", "Error al consultar estados", e);
        }
        return null;
    }

    public static boolean delete_gpss(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(gps.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + gps.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e("delete__gpss", "Error al consultar", e);
        }
        return false;
    }
    public static boolean delete_gps_por_time(Context context, double time) {
        querys = new Querys(context);
        try {
            String whereClause = gps.time + " = " + new BigDecimal(time).toPlainString();//String.valueOf(time);
            int rowsAffected = querys.delete(gps.TABLE_NAME, whereClause);
            if (rowsAffected > 0) {
                Log.i(TAG, "Se eliminaron " + rowsAffected + " filas de la tabla " + gps.TABLE_NAME + " con la condición: (" + whereClause +")");
                return true;
            } else {
                Log.w(TAG, "No se encontraron filas para eliminar en " + gps.TABLE_NAME + " con la condición: (" + whereClause+ ")" );
                return false; // Devuelve false si no se borró nada.
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }
}
