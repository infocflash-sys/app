package com.rugedit.misenvios.sql;

import android.content.Context;
import android.util.Log;


import com.rugedit.misenvios.sql.Json.Empresas;
import com.rugedit.misenvios.sql.tablas.empresas;

import com.rugedit.misenvios.sql.Json.Usuarios;
import com.rugedit.misenvios.sql.tablas.usuarios;

import com.rugedit.misenvios.sql.Json.Recorridos;
import com.rugedit.misenvios.sql.tablas.recorridos;

import com.rugedit.misenvios.sql.Json.Estados;
import com.rugedit.misenvios.sql.tablas.estados;

import com.rugedit.misenvios.sql.Json.Destinatarios;
import com.rugedit.misenvios.sql.tablas.destinatarios;

import com.rugedit.misenvios.sql.Json.GPSs;
import com.rugedit.misenvios.sql.tablas.gps;

import com.rugedit.misenvios.sql.Json.Imagenes;
import com.rugedit.misenvios.sql.tablas.imagenes;

import com.rugedit.misenvios.sql.Json.Mensajes;
import com.rugedit.misenvios.sql.tablas.mensajes;

import com.rugedit.misenvios.sql.Json.Piezas;
import com.rugedit.misenvios.sql.tablas.piezas;

import com.rugedit.misenvios.sql.Json.Piezas_estados;
import com.rugedit.misenvios.sql.tablas.piezas_estados;

import com.rugedit.misenvios.sql.Json.Piezas_estados_negados;
import com.rugedit.misenvios.sql.tablas.piezas_estados_negados;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class sqltest {
    static String TAG = "Log My_sqltest: ";
    static Querys querys;
    public static void ejecutar_test_empresas_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(empresas.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + empresas.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Empresas.create(1,"Correoflash");
            JSONObject id_row = querys.InsertJson(empresas.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(empresas.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + empresas.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + empresas.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(empresas.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(empresas.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + empresas.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + empresas.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + empresas.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    public static void ejecutar_test_usuarios_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(usuarios.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + usuarios.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Usuarios.create(1986,"api_k", "4", "1", "correflash2017@gmail.com", "Cartero", "Farias Ruben Gonzalo", 1);
            JSONObject id_row = querys.InsertJson(usuarios.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(usuarios.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + usuarios.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + usuarios.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(usuarios.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(usuarios.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + usuarios.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + usuarios.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + usuarios.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static void ejecutar_test_recorridos_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(recorridos.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + recorridos.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Recorridos.create(1,1, 1, 1, 1, 1, "2025-10-24");
            JSONObject id_row = querys.InsertJson(recorridos.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(recorridos.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + recorridos.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + recorridos.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(recorridos.TABLE_NAME,json_rows);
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
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + recorridos.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static void ejecutar_test_estados_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(estados.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + estados.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Estados.create(1,"distribucion", 0,1, 1);
            JSONObject id_row = querys.InsertJson(estados.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + estados.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(estados.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + estados.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + estados.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public static void ejecutar_test_destinatarios_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(destinatarios.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + destinatarios.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Destinatarios.create(1,"titular", 1);
            JSONObject id_row = querys.InsertJson(destinatarios.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(destinatarios.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + destinatarios.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + destinatarios.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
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
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + destinatarios.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }







/*
    public static void ejecutar_test_gpss_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(gps.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + gps.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = GPSs.create(-25.123456789,-65.123456789, 100, 100, 1, 1, "test", 100, 1, 0, 0, 1);
            JSONObject id_row = querys.InsertJson(gps.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(gps.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + gps.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + "latitude" + json_respuesta.getJSONObject(0).getDouble("latitude"));
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + gps.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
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
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + gps.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
*/

    public static void ejecutar_test_imagenes_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(imagenes.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + imagenes.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Imagenes.create("asd.jpeg",1);
            JSONObject id_row = querys.InsertJson(imagenes.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(imagenes.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + imagenes.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + imagenes.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(imagenes.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(imagenes.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + imagenes.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + imagenes.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + imagenes.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static void ejecutar_test_mensajes_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(mensajes.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + mensajes.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Mensajes.create(65,1, 1, "mensaje text", "FFFFFF", 1, "volver", 1);
            JSONObject id_row = querys.InsertJson(mensajes.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(mensajes.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + mensajes.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + mensajes.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids = querys.InsertJsonArray(mensajes.TABLE_NAME,json_rows);
            if(ids.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(mensajes.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + mensajes.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids.length() + " " + ids.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + mensajes.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + mensajes.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public static void ejecutar_test_piezas_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(piezas.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + piezas.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Piezas.create(1,1,1,1,1, "estado",1,1,"1","1","1","1","1","1",1,1,1,1);
            JSONObject id_row = querys.InsertJson(piezas.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids_row = querys.InsertJsonArray(piezas.TABLE_NAME,json_rows);
            if(ids_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids_row.length() + " " + ids_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + piezas.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
/*
    public static void ejecutar_test_piezas_estados_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(piezas_estados.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + piezas_estados.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Piezas_estados.create(1,"CF0000001", "Esposo", "Juan", "32601828", "Entregado", "imagen.jpeg", 1, -25.123456789, -65.123456789, 100, 1, 1, 1234567890, "test provider", 1);
            JSONObject id_row = querys.InsertJson(piezas_estados.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids_row = querys.InsertJsonArray(piezas_estados.TABLE_NAME,json_rows);
            if(ids_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids_row.length() + " " + ids_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + piezas_estados.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
*/

    public static void ejecutar_test_piezas_estados_negados_delete_insert_select(Context context) throws JSONException{
        querys = new Querys(context);
        try {
            if(querys.clear(piezas_estados_negados.TABLE_NAME)) {
                Log.i(TAG, TAG + " tabla " + piezas_estados_negados.TABLE_NAME + " Limpiada");
            }
            JSONObject json_row = new JSONObject();
            json_row = Piezas_estados_negados.create(1,1234, 1, 12, "fallo", 1);
            JSONObject id_row = querys.InsertJson(piezas_estados_negados.TABLE_NAME, json_row);
            if(id_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados_negados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + id_row.length() + " " + id_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no insertado normal.");
            }
            JSONArray json_rows = new JSONArray();
            json_rows.put(json_row);
            json_rows.put(json_row);
            json_rows.put(json_row);
            JSONArray ids_row = querys.InsertJsonArray(piezas_estados_negados.TABLE_NAME,json_rows);
            if(ids_row.length()>0){
                try {
                    JSONArray json_respuesta = querys.get_data(piezas_estados_negados.TABLE_NAME," " + "1");
                    if(json_respuesta.length()==0){
                        Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no encontrada.");
                    }else{
                        Log.i(TAG, TAG + " " + json_respuesta.length() + " " + json_respuesta.toString());
                        Log.i(TAG, TAG + " " + ids_row.length() + " " + ids_row.toString());
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }else{
                Log.i(TAG, TAG + piezas_estados_negados.TABLE_NAME + " no insertado masiva.");
            }
        } catch (JSONException e) {
            System.err.println("Error al crear el JSONObject para " + piezas_estados_negados.TABLE_NAME + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }


}
