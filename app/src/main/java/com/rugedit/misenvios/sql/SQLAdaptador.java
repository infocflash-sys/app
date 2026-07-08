package com.rugedit.misenvios.sql;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.rugedit.misenvios.sql.tablas.empresas;
import com.rugedit.misenvios.sql.tablas.gestiones;
import com.rugedit.misenvios.sql.tablas.gps;
import com.rugedit.misenvios.sql.tablas.mensajes;
import com.rugedit.misenvios.sql.tablas.ultima_coneccion_gps;
import com.rugedit.misenvios.sql.tablas.ultima_coneccion_novedad;
import com.rugedit.misenvios.sql.tablas.usuarios;
import com.rugedit.misenvios.sql.tablas.recorridos;
import com.rugedit.misenvios.sql.tablas.imagenes;
import com.rugedit.misenvios.sql.tablas.piezas_estados;
import com.rugedit.misenvios.sql.tablas.piezas;
import com.rugedit.misenvios.sql.tablas.estados;
import com.rugedit.misenvios.sql.tablas.destinatarios;
import com.rugedit.misenvios.sql.tablas.piezas_estados_negados;
import com.rugedit.misenvios.sql.tablas.versiones;
import com.rugedit.misenvios.sql.tablas.firmas_pendientes;

public class SQLAdaptador {
    IniciadorClass Iniciador;
    public SQLAdaptador(Context context)
    {
        Iniciador = new IniciadorClass(context);
    }

    static class IniciadorClass extends SQLiteOpenHelper
    {
        private static final int DATABASE_Version = 112;
        //private static final String Usuario_create = "Usuario_create";
        //private Context context;
        public IniciadorClass(Context context) {
            super(context, usuarios.TABLE_NAME, null, DATABASE_Version);
            //this.context=context;
        }
        @Override
        public void onCreate(SQLiteDatabase db) {
            try {
                db.execSQL(ultima_coneccion_gps.CREATE_TABLE);
                db.execSQL(ultima_coneccion_novedad.CREATE_TABLE);
                db.execSQL(mensajes.CREATE_TABLE);
                db.execSQL(empresas.CREATE_TABLE);
                db.execSQL(usuarios.CREATE_TABLE);
                db.execSQL(gps.CREATE_TABLE);
                db.execSQL(imagenes.CREATE_TABLE);
                db.execSQL(piezas_estados.CREATE_TABLE);
                db.execSQL(piezas.CREATE_TABLE);
                db.execSQL(recorridos.CREATE_TABLE);
                db.execSQL(estados.CREATE_TABLE);
                db.execSQL(destinatarios.CREATE_TABLE);
                db.execSQL(piezas_estados_negados.CREATE_TABLE);
                db.execSQL(versiones.CREATE_TABLE);
                db.execSQL(gestiones.CREATE_TABLE);
                db.execSQL(firmas_pendientes.CREATE_TABLE);
                Log.e("SQLMSJ: ", "Database Creada");
            } catch (Exception e) {
                Log.e("SQLMSJ: ", "Database No Creada"+e);
            }
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            try {
                //Log.e("SQLMSJ:", "Database Actualizada");
                db.execSQL(ultima_coneccion_gps.DROP_TABLE);
                db.execSQL(ultima_coneccion_novedad.DROP_TABLE);
                db.execSQL(mensajes.DROP_TABLE);
                db.execSQL(empresas.DROP_TABLE);
                db.execSQL(usuarios.DROP_TABLE);
                db.execSQL(gps.DROP_TABLE);
                db.execSQL(imagenes.DROP_TABLE);
                db.execSQL(piezas_estados.DROP_TABLE);
                db.execSQL(piezas.DROP_TABLE);
                db.execSQL(recorridos.DROP_TABLE);
                db.execSQL(estados.DROP_TABLE);
                db.execSQL(destinatarios.DROP_TABLE);
                db.execSQL(piezas_estados_negados.DROP_TABLE);
                db.execSQL(versiones.DROP_TABLE);
                db.execSQL(gestiones.DROP_TABLE);
                db.execSQL(firmas_pendientes.DROP_TABLE);

                onCreate(db);
            }catch (Exception e) {
                Log.e("SQLMSJ:", "Database No Actualizada"+e);
            }
        }
        @Override
        public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            try {
                //Log.e("SQLMSJ:", "Database Actualizada");
                db.execSQL(ultima_coneccion_gps.DROP_TABLE);
                db.execSQL(ultima_coneccion_novedad.DROP_TABLE);
                db.execSQL(mensajes.DROP_TABLE);
                db.execSQL(empresas.DROP_TABLE);
                db.execSQL(usuarios.DROP_TABLE);
                db.execSQL(gps.DROP_TABLE);
                db.execSQL(imagenes.DROP_TABLE);
                db.execSQL(piezas_estados.DROP_TABLE);
                db.execSQL(piezas.DROP_TABLE);
                db.execSQL(recorridos.DROP_TABLE);
                db.execSQL(estados.DROP_TABLE);
                db.execSQL(destinatarios.DROP_TABLE);
                db.execSQL(piezas_estados_negados.DROP_TABLE);
                db.execSQL(versiones.DROP_TABLE);
                db.execSQL(gestiones.DROP_TABLE);
                db.execSQL(firmas_pendientes.DROP_TABLE);

                onCreate(db);
            }catch (Exception e) {
                Log.e("SQLMSJ:", "Database No Actualizada"+e);
            }
        }
    }
}
