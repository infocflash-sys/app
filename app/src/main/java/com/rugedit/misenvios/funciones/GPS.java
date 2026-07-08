package com.rugedit.misenvios.funciones;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

import androidx.annotation.Nullable;

public class GPS {
    private static final String TAG = "GPS: ";
    private final Context context;
    @Nullable
    private final Activity activity;
    public AlertDialog MyDialog=null;
    public GPS(Context context, @Nullable Activity activity) {
        this.context = context;
        this.activity = activity;
    }




}
