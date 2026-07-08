package com.rugedit.misenvios.sql.consultas_secundarias;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.empresas;

import org.json.JSONArray;

public class consulta_de_empresas {

    public static JSONArray select_empresas(Context context) {
        JSONArray json_respuesta = new JSONArray();
        try {
            Querys querys = new Querys(context);
            json_respuesta = querys.get_data(empresas.TABLE_NAME, "1=1"); // condición universal
            if (json_respuesta != null && json_respuesta.length() > 0) {
                Log.i("select_empresas", "Empresas encontradas: " + json_respuesta.length());
            } else {
                Log.i("select_empresas", "No se encontraron empresas.");
            }
        } catch (Exception e) {
            Log.e("select_empresas", "Error al consultar empresas", e);
        }
        return json_respuesta;
    }
}
