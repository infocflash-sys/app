package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.firmas_pendientes;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_firmas_pendientes {
    static String TAG = "sql/consultas consulta_de_firmas_pendientes: ";
    static Querys querys;

    public static JSONArray select_firmas_pendientes(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(firmas_pendientes.TABLE_NAME, "empresa_id = " + empresa_id + " ORDER BY " + firmas_pendientes.id + " ASC");
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar firmas pendientes", e);
        }
        return json_respuesta;
    }

    public static JSONArray insert_firma_pendiente(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(firmas_pendientes.TABLE_NAME, json_rows);
            if (ids.length() > 0) {
                Log.i(TAG, "Firma pendiente insertada: " + ids.length());
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al insertar firma pendiente", e);
            return new JSONArray();
        }
    }

    public static void delete_firma_pendiente(int pieza_id, Context context) {
        querys = new Querys(context);
        try {
            int deleted = querys.delete(firmas_pendientes.TABLE_NAME, firmas_pendientes.pieza_id + " = " + pieza_id);
            Log.i(TAG, "Firmas pendientes eliminadas para pieza " + pieza_id + ": " + deleted);
        } catch (Exception e) {
            Log.e(TAG, "Error al eliminar firma pendiente", e);
        }
    }

    public static void delete_firmas_pendientes(Context context) {
        querys = new Querys(context);
        try {
            querys.clear(firmas_pendientes.TABLE_NAME);
            Log.i(TAG, "Todas las firmas pendientes eliminadas");
        } catch (Exception e) {
            Log.e(TAG, "Error al eliminar firmas pendientes", e);
        }
    }
}