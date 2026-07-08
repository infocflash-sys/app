package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.gestiones;

import org.json.JSONArray;
import org.json.JSONException;

import java.math.BigDecimal;

public class consulta_de_gestiones {
    static String TAG = "sql/consultas consulta_de_gestiones: ";
    static Querys querys;


    public static JSONArray select_gestiones_completadas(Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            String whereClause = gestiones.estado + " IN (1, 3)" +
                    " ORDER BY " + gestiones.id + " ASC";
            json_respuesta = querys.get_data(gestiones.TABLE_NAME, whereClause);
            if (json_respuesta.length() == 0) {
                Log.i(TAG, gestiones.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }






    public static JSONArray select_gestiones_del_dia(int empresa_id, int cartero_id, Context context) {//, int estado
        String fechaDeHoy = (String) android.text.format.DateFormat.format("yyyy-MM-dd", new java.util.Date());
        String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            String whereClause = gestiones.empresa_id + " = " + empresa_id +
                    " AND " + gestiones.cartero_id + " = " + cartero_id +
                    " AND " + gestiones.fecha_creacion + " = '" + fechaDeHoy + "'" +
                    " AND " + gestiones.estado + " in (1, 2)" +
                    " ORDER BY " + gestiones.id + " ASC";
            json_respuesta = querys.get_data(gestiones.TABLE_NAME, whereClause);
            //json_respuesta = querys.get_data(gestiones.TABLE_NAME, "empresa_id = " + empresa_id + " and cartero_id = " + cartero_id + " and fecha_local = " ...+ " ORDER BY " + gestiones.id + " ASC");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, gestiones.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return json_respuesta;
    }
    /*
    JSONObject json_row = new JSONObject();
    JSONArray json_rows = new JSONArray();
    json_row = Gestiones.create(empresa_id, cartero_id, ruta_id, location.getLatitude(), location.getLongitude(), location.getAltitude(), location.getSpeed(), location.getAccuracy(), location.getTime(), location.getProvider(), distanceInMeters, 0, 0);
    json_rows.put(json_row);
    consulta_de_gestiones.insert_gestiones(json_rows, context);
    * */
    public static JSONArray insert_gestiones(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArray(gestiones.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(gestiones.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + gestiones.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + gestiones.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return null;
    }

    public static int update_gestiones(int empresa_id, int cartero_id, double latitude_fin, double longitude_fin, int estado, Context context) {
        int rowsAffected = 0;
        String fechaDeHoy = (String) android.text.format.DateFormat.format("yyyy-MM-dd", new java.util.Date());
        String fecha_fin = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        try {
            Querys querys = new Querys(context);
            ContentValues values = new ContentValues();
            values.put(gestiones.estado, estado);
            values.put(gestiones.fecha_fin, fecha_fin);
            values.put(gestiones.latitude_fin, latitude_fin);
            values.put(gestiones.longitude_fin, longitude_fin);

            // 2. Define la cláusula WHERE para encontrar la fila correcta.
            String whereClause = gestiones.empresa_id + " = ? AND " + gestiones.cartero_id + " = ? AND " + gestiones.estado + " = ? AND " + gestiones.fecha_creacion + " = ?";
            String[] whereArgs = { String.valueOf(empresa_id), String.valueOf(cartero_id) , String.valueOf(2), String.valueOf(fechaDeHoy)};

            rowsAffected = querys.update_data(gestiones.TABLE_NAME, values, whereClause, whereArgs);

            if (rowsAffected > 0) {
                Log.i(TAG, "Se actualizó " + gestiones.TABLE_NAME + " para " + whereClause);
            } else {
                Log.w(TAG, "No se encontró " + gestiones.TABLE_NAME + " para " + whereClause);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar " + gestiones.TABLE_NAME , e);
        }
        return rowsAffected;
    }
    public static int update_estado_gestiones(String id, int estado, Context context) {
        int rowsAffected = 0;
        String fechaDeHoy = (String) android.text.format.DateFormat.format("yyyy-MM-dd", new java.util.Date());
        String fecha_fin = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
        try {
            Querys querys = new Querys(context);
            ContentValues values = new ContentValues();
            values.put(gestiones.estado, estado);
            // 2. Define la cláusula WHERE para encontrar la fila correcta.
            //String whereClause = gestiones.empresa_id + " = ? AND " + gestiones.cartero_id + " = ? AND " + gestiones.estado + " = ? AND " + gestiones.fecha_creacion + " = ?";
            String whereClause = gestiones.id + " = ? AND " + gestiones.fecha_creacion + " = ?";
            String[] whereArgs = { String.valueOf(id), String.valueOf(fechaDeHoy)};

            rowsAffected = querys.update_data(gestiones.TABLE_NAME, values, whereClause, whereArgs);

            if (rowsAffected > 0) {
                Log.i(TAG, "Se actualizó " + gestiones.TABLE_NAME + " para " + whereClause);
            } else {
                Log.w(TAG, "No se encontró " + gestiones.TABLE_NAME + " para " + whereClause);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar " + gestiones.TABLE_NAME , e);
        }
        return rowsAffected;
    }

    public static boolean delete_gestiones_por_id(Context context, String id) {
        querys = new Querys(context);
        try {
            String whereClause = gestiones.id + " = '" + id + "'";
            int rowsAffected = querys.delete(gestiones.TABLE_NAME, whereClause);
            if (rowsAffected > 0) {
                Log.i(TAG, "Se eliminaron " + rowsAffected + " filas de la tabla " + gestiones.TABLE_NAME + " con la condición: (" + whereClause +")");
                return true;
            } else {
                Log.w(TAG, "No se encontraron filas para eliminar en " + gestiones.TABLE_NAME + " con la condición: (" + whereClause+ ")" );
                return false; // Devuelve false si no se borró nada.
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }

    public static boolean delete_gestiones_empresa_cartero(Context context, int empresa_id, int cartero_id) {
        querys = new Querys(context);
        try {
            String whereClause = gestiones.empresa_id + " = " + empresa_id + " AND " + gestiones.cartero_id + " = " + cartero_id;
            int rowsAffected = querys.delete(gestiones.TABLE_NAME, whereClause);
            if (rowsAffected > 0) {
                Log.i(TAG, "Se eliminaron " + rowsAffected + " filas de la tabla " + gestiones.TABLE_NAME + " con la condición: (" + whereClause +")");
                return true;
            } else {
                Log.w(TAG, "No se encontraron filas para eliminar en " + gestiones.TABLE_NAME + " con la condición: (" + whereClause+ ")" );
                return false; // Devuelve false si no se borró nada.
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar", e);
        }
        return false;
    }

    public static boolean delete_gestiones(Context context) {
        querys = new Querys(context);
        try {
            if(querys.clear(gestiones.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + gestiones.TABLE_NAME + " Limpiada");
            }
            return true;
        } catch (Exception e) {
            Log.e("delete__gpss", "Error al consultar", e);
        }
        return false;
    }

}
