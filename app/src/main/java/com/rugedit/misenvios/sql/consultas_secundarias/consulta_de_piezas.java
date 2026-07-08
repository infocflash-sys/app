package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.piezas;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_piezas {
    static String TAG = "sql/consultas consulta_de_piezas: ";
    static Querys querys;

    public static JSONArray select_piezas_por_recorrido_y_empresa(Context context, int recorrido_id, int empresa_id) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(piezas.TABLE_NAME, piezas.empresa_id + " = " + empresa_id + " and " + piezas.recorrido_id + " = " + recorrido_id + "" );
            if (json_respuesta.length() == 0) {
                Log.i(TAG, piezas.TABLE_NAME + " no encontrada. para: " + piezas.empresa_id + " = " + empresa_id + " and " + piezas.recorrido_id + " = " + recorrido_id + "" );
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }

    public static JSONArray select_piezas(int empresa_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(piezas.TABLE_NAME, "empresa_id = " + empresa_id);
            if (json_respuesta.length() == 0) {
                Log.i(TAG, piezas.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }

    public static JSONArray insert_piezas(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArraySuper(piezas.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar versiones", e);
        }
        return null;
    }

    public static boolean delete_piezas(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(piezas.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + piezas.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;

    }

    public static boolean delete_piezas_por_recorrido_y_empresa(Context context, int recorrido_id, int empresa_id) {
        querys = new Querys(context);
        try {
            String whereClause = piezas.recorrido_id + " = " + recorrido_id + " AND " + piezas.empresa_id + " = " + empresa_id;
            int rowsAffected = querys.delete(piezas.TABLE_NAME, whereClause);
            if (rowsAffected > 0) {
                Log.i(TAG, "Se eliminaron " + rowsAffected + " filas de la tabla " + piezas.TABLE_NAME + " con la condición: " + whereClause);
                return true;
            } else {
                Log.w(TAG, "No se encontraron filas para eliminar en " + piezas.TABLE_NAME + " con la condición: " + whereClause);
                return false; // Devuelve false si no se borró nada.
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }

    public static int update_piezas_estado(Context context, int empresa_id, int ruta_id, int pieza_id, int estado_id, String estado) {
        int rowsAffected = 0;
        try {
            Querys querys = new Querys(context);
            ContentValues values = new ContentValues();
            values.put(piezas.estado_id, estado_id);
            values.put(piezas.estado_nombre, estado);

            // 2. Define la cláusula WHERE para encontrar la fila correcta.
            String whereClause = piezas.empresa_id + " = ? AND " + piezas.recorrido_id + " = ? AND "+ piezas.pieza_id + " = ?";
            String[] whereArgs = { String.valueOf(empresa_id), String.valueOf(ruta_id) , String.valueOf(pieza_id)};

            rowsAffected = querys.update_data(piezas.TABLE_NAME, values, whereClause, whereArgs);

            if (rowsAffected > 0) {
                Log.i(TAG, "Se actualizó pieza para empresa_id=" + empresa_id + " y ruta_id=" + ruta_id + " y pieza_id=" + pieza_id);
            } else {
                Log.w(TAG, "No se encontró la pieza para actualizar: empresa_id=" + empresa_id + ", ruta_id=" + ruta_id + " y pieza_id=" + pieza_id);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar pieza", e);
        }
        return rowsAffected;
    }

}
