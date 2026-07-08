package com.rugedit.misenvios.funciones;

public final class Log {

    private static final String NO_MESSAGE = "Exception, message not defined.";

    private static final boolean enableLog = true;

    public static void i(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.i(tag, NO_MESSAGE);
            }else{
                android.util.Log.i(tag, string);
            }
        }
    }
    public static void d(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.d(tag, NO_MESSAGE);
            }else{
                android.util.Log.d(tag, string);
            }
        }
    }
    public static void v(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.v(tag, NO_MESSAGE);
            }else{
                android.util.Log.v(tag, string);
            }
        }
    }
    public static void w(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.w(tag, NO_MESSAGE);
            }else{
                android.util.Log.w(tag, string);
            }
        }
    }
    public static void e(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.e(tag, NO_MESSAGE);
            }else{
                android.util.Log.e(tag, string);
            }
        }
    }
    public static void super_message(String tag, String string) {
        if (enableLog) {
            if(string == null){
                android.util.Log.e(tag, NO_MESSAGE);
            }else{
                android.util.Log.e(tag, string);
            }
        }
    }
}
