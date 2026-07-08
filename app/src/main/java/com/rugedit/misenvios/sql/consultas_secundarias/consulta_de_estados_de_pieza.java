package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.piezas_estados;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_estados_de_pieza {
    static String TAG = "sql/consultas consulta_de_estados_de_pieza: ";
    static Querys querys;

    public static JSONArray select_estados_de_piezas(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(piezas_estados.TABLE_NAME, "empresa_id = " + empresa_id);
            if (json_respuesta.length() == 0) {
                Log.i(TAG, piezas_estados.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar.", e);
        }
        return json_respuesta;
    }
    public static JSONArray select_estados_de_pieza(int empresa_id,int pieza_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(piezas_estados.TABLE_NAME, "empresa_id = " + empresa_id + " and pieza_id = " + pieza_id + "");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, piezas_estados.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar.", e);
        }
        return json_respuesta;
    }
    public static JSONArray insert_estados_de_pieza(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArraySuper(piezas_estados.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al insertar.", e);
        }
        return null;
    }

    public static boolean delete_estados_de_pieza(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(piezas_estados.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + piezas_estados.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error al limpiar", e);
        }
        return false;
    }

    public static boolean delete_piezas_estados_especifica(Context context,int empresa_id,int cartero_id, int recorrido_id, int pieza_id) {
        querys = new Querys(context);
        try {
            String whereClause = piezas_estados.recorrido_id + " = " + recorrido_id + " AND " + piezas_estados.empresa_id + " = " + empresa_id + " AND " + piezas_estados.cartero_id + " = " + cartero_id + " AND " + piezas_estados.pieza_id + " = " + pieza_id;
            int rowsAffected = querys.delete(piezas_estados.TABLE_NAME, whereClause);
            if (rowsAffected > 0) {
                Log.i(TAG, "Se eliminaron " + rowsAffected + " filas de la tabla " + piezas_estados.TABLE_NAME + " con la condición: " + whereClause);
                return true;
            } else {
                Log.w(TAG, "No se encontraron filas para eliminar en " + piezas_estados.TABLE_NAME + " con la condición: " + whereClause);
                return false; // Devuelve false si no se borró nada.
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }
}
