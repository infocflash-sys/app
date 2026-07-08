package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.piezas_estados_negados;

import org.json.JSONArray;
import org.json.JSONException;

public class consulta_de_piezas_estados_negados {
    static String TAG = "sql/consultas consulta_de_piezas_estados_negados: ";
    static Querys querys;

    public static JSONArray select_pieza_estado_negado(int empresa_id, int recorrido, int pieza_id, Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(piezas_estados_negados.TABLE_NAME, "empresa_id = " + empresa_id + " and recorrido = " + recorrido +  " and pieza_id = " + pieza_id + "");
            if (json_respuesta.length() == 0) {
                Log.i(TAG, piezas_estados_negados.TABLE_NAME + " no encontrada.");
            } else {
                Log.i(TAG, "encontrados: " + json_respuesta.length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al consultar.", e);
        }
        return json_respuesta;
    }

    public static JSONArray insert_piezas_estados_negados(JSONArray json_rows, Context context) {
        querys = new Querys(context);
        try {
            JSONArray ids = querys.InsertJsonArraySuper(piezas_estados_negados.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados_negados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no insertado masiva.");
            }
            return ids;
        } catch (Exception e) {
            Log.e(TAG, "Error al insertar.", e);
        }
        return null;
    }
}
