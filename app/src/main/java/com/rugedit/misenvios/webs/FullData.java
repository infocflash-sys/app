package com.rugedit.misenvios.webs;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.webs.Responses.FullResponse.R_;
import com.rugedit.misenvios.webs.callbacks.FullCallback;
import com.rugedit.misenvios.webs.requests.FullRequest;
import com.rugedit.misenvios.webs.run.run_full;

import java.util.List;

public class FullData {
    public static final String TAG = "FullData";

    protected void find(String TAG, Context context,int user,int empresa, String api_token) {
        FullRequest full_request = new FullRequest();
        full_request.setCarteroId(user);
        run_full.getfull(context, full_request, "Bearer " + api_token, new FullCallback() {
                @Override
                public void onSuccess(R_ Response) {
                    Log.e(TAG, String.valueOf(Response));
                }
                @Override
                public void onError(Throwable t) {
                    Log.e(TAG, "Falló la busqueda de full data", t);
                }
            }
        );


        /*
        showLoading(R.string.cargando_recorridos);
        actualizarButton.setEnabled(false);
        actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa, context), TAG);
        String api_token = "";
        int user_id = 0;
        if(user.length()>0){
            Log.e(TAG, String.valueOf(user));
            try {
                api_token = user.getString("api_token");
                user_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                throw new RuntimeException(e);
            }
        }else{
            Log.e(TAG, "Usuario no encontrado ir a login.");
        }
        RutaRequest ruta_request = new RutaRequest();
        ruta_request.setCarteroid(user_id);//"correflash2017@gmail.com"
        //run_usuarios.getApkUsuarios(context, user_request, null);
        run_rutas.getApkRutas(context, ruta_request, "Bearer " + api_token, new RutasCallback() {
            @Override
            public void onSuccess(List<RutaResponse> rutas) {
                Log.e(TAG, String.valueOf(rutas));
                //[{"id":159494,"Recomendado":"1","Aceptada":1},{"id":159493,"Recomendado":"1","Aceptada":1},{"id":159492,"Recomendado":"1","Aceptada":1},{"id":159486,"Recomendado":"1","Aceptada":1},{"id":159485,"Recomendado":"1","Aceptada":1},{"id":159479,"Recomendado":"1","Aceptada":1},{"id":159477,"Recomendado":"1","Aceptada":1},{"id":159476,"Recomendado":"1","Aceptada":1},{"id":159474,"Recomendado":"1","Aceptada":1},{"id":159473,"Recomendado":"1","Aceptada":1},{"id":159471,"Recomendado":"1","Aceptada":1},{"id":159470,"Recomendado":"1","Aceptada":1},{"id":159469,"Recomendado":"1","Aceptada":1},{"id":159467,"Recomendado":"1","Aceptada":1},{"id":159466,"Recomendado":"1","Aceptada":1},{"id":159458,"Recomendado":null,"Aceptada":1},{"id":159456,"Recomendado":null,"Aceptada":1},{"id":159454,"Recomendado":null,"Aceptada":1},{"id":159450,"Recomendado":"1","Aceptada":1},{"id":159449,"Recomendado":"1","Aceptada":1},{"id":159444,"Recomendado":null,"Aceptada":1},{"id":159442,"Recomendado":null,"Aceptada":1},{"id":159441,"Recomendado":null,"Aceptada":1},{"id":159440,"Recomendado":null,"Aceptada":1},{"id":159439,"Recomendado":null,"Aceptada":1},{"id":159437,"Recomendado":null,"Aceptada":1},{"id":159435,"Recomendado":null,"Aceptada":1},{"id":159433,"Recomendado":null,"Aceptada":1},{"id":159432,"Recomendado":null,"Aceptada":1},{"id":159431,"Recomendado":null,"Aceptada":1},{"id":159430,"Recomendado":null,"Aceptada":1},{"id":159429,"Recomendado":null,"Aceptada":1},{"id":159428,"Recomendado":null,"Aceptada":1},{"id":159427,"Recomendado":null,"Aceptada":1},{"id":159426,"Recomendado":"1","Aceptada":1},{"id":159425,"Recomendado":null,"Aceptada":1},{"id":159424,"Recomendado":null,"Aceptada":1},{"id":159421,"Recomendado":null,"Aceptada":1},{"id":159418,"Recomendado":null,"Aceptada":1},{"id":159414,"Recomendado":null,"Aceptada":1},{"id":159409,"Recomendado":null,"Aceptada":1},{"id":159407,"Recomendado":null,"Aceptada":1},{"id":159406,"Recomendado":null,"Aceptada":1},{"id":159405,"Recomendado":null,"Aceptada":1},{"id":159403,"Recomendado":null,"Aceptada":1},{"id":159402,"Recomendado":null,"Aceptada":1},{"id":159398,"Recomendado":null,"Aceptada":1},{"id":159397,"Recomendado":null,"Aceptada":1},{"id":159395,"Recomendado":null,"Aceptada":1},{"id":159394,"Recomendado":null,"Aceptada":1}]

                recorridosContainer.removeAllViews();
                for (RutaResponse ruta : rutas) {
                    String Aceptada = MenuData.ESTADO_PENDIENTE;
                    if(ruta.getAceptada()==1){
                        Aceptada = MenuData.ESTADO_ACEPTADO;
                    }
                    MenuData.RecorridoItem recorrido = new MenuData.RecorridoItem(String.valueOf(ruta.getId()), ruta.getPendientes(), ruta.getVencimiento(), Aceptada);
                    View rowView = createRowView(recorrido);
                    recorridosContainer.addView(rowView);
                }
                // Ocultar indicador de carga
                hideLoading();
                actualizarButton.setEnabled(true);
                actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.login_button_orange));
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló la busqueda de rutas", t);
                hideLoading();
                actualizarButton.setEnabled(true);
                actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.login_button_orange));
            }
        });
        */
    }
}
