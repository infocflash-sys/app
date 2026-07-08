package com.rugedit.misenvios.webs;

import com.rugedit.misenvios.webs.servicios.me.AceptarRutasServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.EstadosServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.GPSGenericoServicemisenvios;
import com.rugedit.misenvios.webs.servicios.me.GPSServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.MisenviosMultyImageService;
import com.rugedit.misenvios.webs.servicios.me.PiezasServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.PiezasactivasServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.PiezasactivasderutaServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.me.RutasServiceMisEnvios;
import com.rugedit.misenvios.webs.servicios.open.BaseDestinatariosService;
import com.rugedit.misenvios.webs.servicios.open.BaseEstadosService;
import com.rugedit.misenvios.webs.servicios.open.ErrorService;
import com.rugedit.misenvios.webs.servicios.open.GestionesService;
import com.rugedit.misenvios.webs.servicios.open.UserGenericoService;
import com.rugedit.misenvios.webs.servicios.open.VersionesService;
import com.rugedit.misenvios.webs.servicios.spp.AceptarRutasService;
import com.rugedit.misenvios.webs.servicios.spp.EstadosDePiezasService;
import com.rugedit.misenvios.webs.servicios.spp.EstadosService;
import com.rugedit.misenvios.webs.servicios.spp.FullService;
import com.rugedit.misenvios.webs.servicios.spp.GPSGenericoService;
import com.rugedit.misenvios.webs.servicios.spp.GPSService;
import com.rugedit.misenvios.webs.servicios.spp.ImageService;
import com.rugedit.misenvios.webs.servicios.spp.MultyImageService;
import com.rugedit.misenvios.webs.servicios.spp.PiezasService;
import com.rugedit.misenvios.webs.servicios.spp.PiezasactivasService;
import com.rugedit.misenvios.webs.servicios.spp.PiezasactivasderutaService;
import com.rugedit.misenvios.webs.servicios.spp.RutaService;
import com.rugedit.misenvios.webs.servicios.spp.CheckFirmaService;
import com.rugedit.misenvios.webs.servicios.spp.FirmaImageService;
import com.rugedit.misenvios.webs.servicios.spp.UserService;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Apiclient {
    private static Retrofit getRetrofit (){
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        CustomHttpLoggingInterceptor customInterceptor = new CustomHttpLoggingInterceptor(loggingInterceptor);


        HttpLoggingInterceptor httplogginginterceptor = new HttpLoggingInterceptor();
        httplogginginterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        long fulltime = 60*60;
        OkHttpClient okhttpClient = new OkHttpClient.Builder().addInterceptor(customInterceptor)//httplogginginterceptor
        .connectTimeout(fulltime, TimeUnit.SECONDS)
        .readTimeout(fulltime,TimeUnit.SECONDS).build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://sispo.intranetflash.com/api/")//https://sispo.sppflash.com.ar/api/
                .addConverterFactory(GsonConverterFactory.create())
                .client(okhttpClient)
                .build();

        return retrofit;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Version
    public static VersionesService getVersionService(){
        VersionesService VersionService = getRetrofit().create(VersionesService.class);
        return VersionService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////// Version
    // Version BaseEstados
    public static BaseEstadosService getBaseEstadosService(){
        BaseEstadosService BaseEstadosService = getRetrofit().create(BaseEstadosService.class);
        return BaseEstadosService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Version BaseEstados
    public static BaseDestinatariosService getBaseDestinatariosService(){
        BaseDestinatariosService BaseDestinatariosService = getRetrofit().create(BaseDestinatariosService.class);
        return BaseDestinatariosService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////
    //Error
    public static ErrorService getErrorService(){
        ErrorService ErrorService = getRetrofit().create(ErrorService.class);
        return ErrorService;
    }
    //

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // User
    public static UserService getUserService(){
        UserService userService = getRetrofit().create(UserService.class);
        return userService;
    }
    /*
    public static UserServiceMisEnvios getUserServiceMisEnvios(){
        UserServiceMisEnvios userServiceMisEnvios = getRetrofit().create(UserServiceMisEnvios.class);
        return userServiceMisEnvios;
    }*/
    public static UserGenericoService getUserGenericoService(){
        UserGenericoService userGenericoService = getRetrofit().create(UserGenericoService.class);
        return userGenericoService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // GPS
    public static GPSService getGPSService(){
        GPSService gpsService = getRetrofit().create(GPSService.class);
        return gpsService;
    }
    public static GPSServiceMisEnvios getGPSServiceMisEnvios(){
        GPSServiceMisEnvios gpsServiceMisEnvios = getRetrofit().create(GPSServiceMisEnvios.class);
        return gpsServiceMisEnvios;
    }
    public static GPSGenericoService getGPSGenericoService(){
        GPSGenericoService gpsGenericoService = getRetrofit().create(GPSGenericoService.class);
        return gpsGenericoService;
    }
    public static GPSGenericoServicemisenvios getGPSGenericoServicemisenvios(){
        GPSGenericoServicemisenvios gpsGenericoServicemisenvios = getRetrofit().create(GPSGenericoServicemisenvios.class);
        return gpsGenericoServicemisenvios;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Rutas
    public static RutaService getRutasService(){
        RutaService rutaService = getRetrofit().create(RutaService.class);
        return rutaService;
    }
    public static RutasServiceMisEnvios getRutasServiceMisEnvios(){
        RutasServiceMisEnvios rutasServiceMisEnvios = getRetrofit().create(RutasServiceMisEnvios.class);
        return rutasServiceMisEnvios;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    public static FullService getFullService(){
        FullService fullService = getRetrofit().create(FullService.class);
        return fullService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Firma Image
    public static FirmaImageService getFirmaImageService(){
        FirmaImageService firmaImageService = getRetrofit().create(FirmaImageService.class);
        return firmaImageService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Image
    public static ImageService getImageService(){
        ImageService imageService = getRetrofit().create(ImageService.class);
        return imageService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // MultyImage
    public static MultyImageService getMultyImageService(){
        MultyImageService multyImageService = getRetrofit().create(MultyImageService.class);
        return multyImageService;
    }
    public static MisenviosMultyImageService getMisenviosMultyImageService(){
        MisenviosMultyImageService MisenviosmultyImageService = getRetrofit().create(MisenviosMultyImageService.class);
        return MisenviosmultyImageService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Estados
    public static EstadosService getEstadosService(){
        EstadosService estadosService = getRetrofit().create(EstadosService.class);
        return estadosService;
    }
    public static EstadosServiceMisEnvios getEstadosServiceMisEnvios(){
        EstadosServiceMisEnvios estadosServiceMisEnvios = getRetrofit().create(EstadosServiceMisEnvios.class);
        return estadosServiceMisEnvios;
    }

    public static EstadosDePiezasService getEstadosDePiezasService(){
        EstadosDePiezasService estadosDePiezasService = getRetrofit().create(EstadosDePiezasService.class);
        return estadosDePiezasService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    //gestiones

    public static GestionesService getGestionesService(){
        GestionesService gestionesService = getRetrofit().create(GestionesService.class);
        return gestionesService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Piezas
    public static PiezasServiceMisEnvios getPiezasServiceMisEnvios(){
        PiezasServiceMisEnvios piezasServiceMisEnvios = getRetrofit().create(PiezasServiceMisEnvios.class);
        return piezasServiceMisEnvios;
    }
    public static PiezasService getPiezasService(){
        PiezasService piezasService = getRetrofit().create(PiezasService.class);
        return piezasService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////


    ////////////////////////////////////////////////////////////////////////////////////////////////
    // AceptarRutas
    public static AceptarRutasServiceMisEnvios setAceptarRutasMisEnvios(){
        AceptarRutasServiceMisEnvios aceptarRutasServiceMisEnvios = getRetrofit().create(AceptarRutasServiceMisEnvios.class);
        return aceptarRutasServiceMisEnvios;
    }
    public static AceptarRutasService setAceptarRutas(){
        AceptarRutasService aceptarRutasService = getRetrofit().create(AceptarRutasService.class);
        return aceptarRutasService;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////


    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Piezasactivas
    public static PiezasactivasService getPiezasactivasService(){
        PiezasactivasService piezasactivasService = getRetrofit().create(PiezasactivasService.class);
        return piezasactivasService;
    }

    public static PiezasactivasServiceMisEnvios getPiezasactivasServiceMisEnvios(){
        PiezasactivasServiceMisEnvios PiezasactivasServiceMisEnvios = getRetrofit().create(PiezasactivasServiceMisEnvios.class);
        return PiezasactivasServiceMisEnvios;
    }

    public static PiezasactivasderutaService getPiezasactivasderutaService(){
        PiezasactivasderutaService piezasactivasderutaService = getRetrofit().create(PiezasactivasderutaService.class);
        return piezasactivasderutaService;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // CheckFirma
    // --- Retrofit para archivoscompartidos (no pasa por Laravel) ---
    private static Retrofit getArchivosRetrofit() {
        HttpLoggingInterceptor httplogginginterceptor = new HttpLoggingInterceptor();
        httplogginginterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        long fulltime = 60 * 60;
        OkHttpClient okhttpClient = new OkHttpClient.Builder()
                .connectTimeout(fulltime, TimeUnit.SECONDS)
                .readTimeout(fulltime, TimeUnit.SECONDS).build();
        return new Retrofit.Builder()
                .baseUrl("https://archivoscompartidos.intranetflash.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(okhttpClient)
                .build();
    }

    public static CheckFirmaService getCheckFirmaService(){
        CheckFirmaService checkFirmaService = getArchivosRetrofit().create(CheckFirmaService.class);
        return checkFirmaService;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

    public static PiezasactivasderutaServiceMisEnvios getPiezasactivasderutaServiceMisEnvios(){
        PiezasactivasderutaServiceMisEnvios piezasactivasderutaServiceMisEnvios = getRetrofit().create(PiezasactivasderutaServiceMisEnvios.class);
        return piezasactivasderutaServiceMisEnvios;
    }

    public static VersionesService VersionesService() {
        VersionesService VersionesService = getRetrofit().create(VersionesService.class);
        return VersionesService;
    }

    /*



    */
}
