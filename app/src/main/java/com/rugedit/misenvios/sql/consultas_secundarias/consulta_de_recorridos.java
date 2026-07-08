package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.recorridos;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_recorridos {
    static String TAG = "sql/consultas consulta_de_recorridos: ";
    static Querys querys;
    public static JSONArray select_recorridos(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(recorridos.TABLE_NAME, "empresa_id = " + empresa_id);
            if (json_respuesta.length() == 0) {
                Log.i(TAG, recorridos.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }

    public static JSONArray select_recorridos_sin_aceptar(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(recorridos.TABLE_NAME, "empresa_id = " + empresa_id + " and " + recorridos.aceptada + " = 0");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, recorridos.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }

    public static JSONArray insert_recorridos(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArraySuper(recorridos.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(recorridos.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + recorridos.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + recorridos.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar versiones", e);
        }
        return null;
    }

    public static boolean delete_recorridos(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(recorridos.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + recorridos.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }
    public static int update_piezas_pendientes(int empresa_id, int ruta_id, int nuevasPiezasPendientes, Context context) {
        int rowsAffected = 0;
        try {
            Querys querys = new Querys(context);
            ContentValues values = new ContentValues();
            values.put(recorridos.piezas_pendientes, nuevasPiezasPendientes);

            // 2. Define la cláusula WHERE para encontrar la fila correcta.
            String whereClause = recorridos.empresa_id + " = ? AND " + recorridos.ruta_id + " = ?";
            String[] whereArgs = { String.valueOf(empresa_id), String.valueOf(ruta_id) };

            rowsAffected = querys.update_data(recorridos.TABLE_NAME, values, whereClause, whereArgs);

            if (rowsAffected > 0) {
                Log.i(TAG, "Se actualizó piezas_pendientes para empresa_id=" + empresa_id + " y ruta_id=" + ruta_id);
            } else {
                Log.w(TAG, "No se encontró el recorrido para actualizar: empresa_id=" + empresa_id + ", ruta_id=" + ruta_id);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar piezas_pendientes", e);
        }
        return rowsAffected;
    }
    public static int update_aceptacion(int empresa_id, int ruta_id, Context context) {
        int rowsAffected = 0;
        try {
            Querys querys = new Querys(context);
            ContentValues values = new ContentValues();
            values.put(recorridos.aceptada, 1);

            // 2. Define la cláusula WHERE para encontrar la fila correcta.
            String whereClause = recorridos.empresa_id + " = ? AND " + recorridos.ruta_id + " = ?";
            String[] whereArgs = { String.valueOf(empresa_id), String.valueOf(ruta_id) };

            rowsAffected = querys.update_data(recorridos.TABLE_NAME, values, whereClause, whereArgs);

            if (rowsAffected > 0) {
                Log.i(TAG, "Se actualizó piezas_pendientes para empresa_id=" + empresa_id + " y ruta_id=" + ruta_id);
            } else {
                Log.w(TAG, "No se encontró el recorrido para actualizar: empresa_id=" + empresa_id + ", ruta_id=" + ruta_id);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar piezas_pendientes", e);
        }
        return rowsAffected;
    }
}
