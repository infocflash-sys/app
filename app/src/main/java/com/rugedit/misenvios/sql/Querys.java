package com.rugedit.misenvios.sql;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


import java.util.Iterator;

public class Querys {
    Context context;
    SQLAdaptador sqlAdaptador;

    public Querys(Context contexto) {
        context = contexto;
    }
    public int delete(String tabla, String whereClause) {
        SQLiteDatabase db = null;
        boolean respuesta = false;
        sqlAdaptador = new SQLAdaptador(context);
        db = sqlAdaptador.Iniciador.getWritableDatabase();
        int rowsAffected = 0;
        try {
            rowsAffected = db.delete(tabla, whereClause, null);
        } catch (Exception e) {
            Log.e("delete", "Error al limpiar tabla: " + tabla, e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return rowsAffected;
    }

    public boolean clear(String tabla) {
        SQLiteDatabase db = null;
        boolean respuesta = false;
        try {
            sqlAdaptador = new SQLAdaptador(context);
            db = sqlAdaptador.Iniciador.getWritableDatabase();
            respuesta = db.delete(tabla,  " 1 " + "", null) > 0;
            if(respuesta){
                db.execSQL("DELETE FROM SQLITE_SEQUENCE WHERE NAME = '" + tabla + "'");
            }
        } catch (Exception e) {
            Log.e("clear", "Error al limpiar tabla: " + tabla, e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return respuesta;
    }
    public JSONObject InsertJson(String tabla, JSONObject row) {
        JSONObject resultado = new JSONObject();
        SQLiteDatabase db = null;

        if (row == null || row.length() == 0) {
            return resultado;
        }
        try {
            sqlAdaptador = new SQLAdaptador(context);
            db = sqlAdaptador.Iniciador.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            Iterator<String> keysIterator = row.keys();
            while (keysIterator.hasNext()) {
                String key = keysIterator.next();
                Object value = row.get(key);
                contentValues.put(key, value.toString());
            }
            long idInsert = db.insert(tabla, null, contentValues);
            resultado.put("id", idInsert);
        } catch (Exception e) {
            Log.e("insertJson", "Error al insertar en tabla: " + tabla, e);
            try {
                resultado.put("error", e.getMessage());
            } catch (JSONException jsonException) {
                Log.e("insertJson", "Error al registrar excepción", jsonException);
            }
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return resultado;
    }

    public JSONArray InsertJsonArray(String tabla, JSONArray array_insert) throws JSONException {
        JSONArray ids = new JSONArray();
        if(array_insert == null || array_insert.length()==0){return ids;}
        for(int i=0; i<array_insert.length() ; i++){
            JSONObject object_insert = array_insert.getJSONObject(i);
            JSONObject id = InsertJson(tabla,object_insert);
            ids.put(id);
        }
        return ids;

    }
    // Reemplaza tu método actual con esta versión optimizada
    public JSONArray InsertJsonArraySuper(String tabla, JSONArray array_insert) throws JSONException {
        JSONArray ids = new JSONArray();
        if (array_insert == null || array_insert.length() == 0) {
            return ids;
        }

        SQLiteDatabase db = null;
        sqlAdaptador = new SQLAdaptador(context);
        db = sqlAdaptador.Iniciador.getWritableDatabase();

        // 1. Iniciar la transacción
        db.beginTransaction();

        try {
            for (int i = 0; i < array_insert.length(); i++) {
                JSONObject object_insert = array_insert.getJSONObject(i);

                // Reutilizamos la lógica de InsertJson pero sin abrir/cerrar la BD
                ContentValues contentValues = new ContentValues();
                Iterator<String> keysIterator = object_insert.keys();
                while (keysIterator.hasNext()) {
                    String key = keysIterator.next();
                    Object value = object_insert.get(key);

                    // IMPORTANTE: Convertir el valor a String para evitar errores de tipo.
                    // Tu método InsertJson ya hace esto, así que mantenemos la consistencia.
                    contentValues.put(key, value.toString());
                }

                // 2. Insertar los valores
                long idInsert = db.insert(tabla, null, contentValues);

                // Creamos un objeto para registrar el ID de la fila insertada
                JSONObject idResult = new JSONObject();
                if (idInsert != -1) {
                    idResult.put("id", idInsert);
                } else {
                    // Si hubo un error en la inserción, lo registramos
                    idResult.put("error", "Fallo al insertar la fila " + i);
                }
                ids.put(idResult);
            }

            // 3. Marcar la transacción como exitosa
            db.setTransactionSuccessful();

        } catch (Exception e) {
            // Si algo sale mal (ej. una JSONException), el log lo registrará.
            // La transacción no se marcará como exitosa y se revertirá automáticamente.
            Log.e("InsertJsonArray", "Error durante la inserción masiva en tabla: " + tabla, e);

            // Opcional: puedes lanzar la excepción si prefieres que el error detenga el flujo
            // throw new JSONException("Error en la transacción: " + e.getMessage());

        } finally {
            // 4. Finalizar la transacción.
            // Si setTransactionSuccessful() fue llamado, se confirman los cambios (commit).
            // Si no, se revierten todos los cambios (rollback).
            if (db != null) {
                db.endTransaction();
                // Cerramos la base de datos una sola vez, al final de todo.
                if (db.isOpen()) {
                    db.close();
                }
            }
        }
        return ids;
    }


    public JSONArray get_data(String DataBase, String WHERE) throws JSONException {
        sqlAdaptador = new SQLAdaptador(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        JSONArray jsonArray = new JSONArray();
        try {
            db = sqlAdaptador.Iniciador.getWritableDatabase();
            String countQuery = "SELECT * FROM "+ DataBase + " WHERE " + WHERE;
            cursor = db.rawQuery(countQuery, null);
            int count = cursor.getCount();
            cursor.moveToFirst();
            String[] columnas = cursor.getColumnNames();
            jsonArray = new JSONArray();
            for (int i = 0; i < count; i++) {
                cursor.moveToPosition(i);
                JSONObject json = new JSONObject();
                for (String columna : columnas) {
                    int index = cursor.getColumnIndex(columna);
                    if(cursor.getType(index) == Cursor.FIELD_TYPE_STRING ){json.put(columna, cursor.getString(index));}
                    if(cursor.getType(index) == Cursor.FIELD_TYPE_INTEGER ){json.put(columna, cursor.getInt(index));}
                    if(cursor.getType(index) == Cursor.FIELD_TYPE_FLOAT ){json.put(columna, cursor.getDouble(index));}
                    if(cursor.getType(index) == Cursor.FIELD_TYPE_BLOB ){json.put(columna, cursor.getBlob(index));}
                    if(cursor.getType(index) == Cursor.FIELD_TYPE_NULL ){json.put(columna, cursor.getBlob(index));}
                }
                jsonArray.put(json);
            }
        } catch (Exception e) {
            Log.e("get_data", "Error: " + e.getMessage(), e);
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return (jsonArray);
    }

    public int update_data(String tabla, ContentValues values, String whereClause, String[] whereArgs) {
        sqlAdaptador = new SQLAdaptador(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int rowsAffected = 0;
        try {
            db = sqlAdaptador.Iniciador.getWritableDatabase();
            rowsAffected = db.update(tabla, values, whereClause, whereArgs);
        } catch (Exception e) {
            Log.e("Querys", "Error al ejecutar update en la tabla " + tabla, e);
        } finally {
            // Es una buena práctica cerrar la base de datos si no la vas a usar más.
            // Aunque si usas un Singleton para el helper, esto podría no ser necesario.
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return rowsAffected;
    }
    // Dentro de tu clase Querys.java


    /*
    public long InsertEmpresa(int Eid, String Empresa, String UFecha) {
        sqlAdaptador = new SQLAdaptador(context);
        SQLiteDatabase db = sqlAdaptador.Iniciador.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(empresas.empresa_id, Eid);
        contentValues.put(empresas.nombre, Empresa);
        contentValues.put(empresas.fecha_local, UFecha);
        return db.insert(empresas.TABLE_NAME, null, contentValues);
    }
    */
}
