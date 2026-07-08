package com.rugedit.misenvios.webs;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

public class CustomHttpLoggingInterceptor implements Interceptor {
    private final HttpLoggingInterceptor loggingInterceptor;

    public CustomHttpLoggingInterceptor(HttpLoggingInterceptor loggingInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        if (request.url().encodedPath().contains("/imagens") || request.url().encodedPath().contains("/full")) {
            return chain.proceed(request);
        } else {
            return loggingInterceptor.intercept(chain);
        }
    }
}
