package com.example.ap_conexionconapi.api;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static RetrofitClient instance;
    private ApiService apiService;
    // URL base para dispositivo físico - Cambia esta IP por la IP de tu PC en la red local
    // Para encontrar tu IP: En Windows ejecuta "ipconfig" y busca "IPv4 Address"
    // Ejemplo: "http://192.168.1.100:5165"
    private static final String BASE_URL = "http://192.168.0.5";
    // Para emulador Android usar: "http://10.0.2.2:5165"

    private RetrofitClient(Context context) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // Configurar Gson con deserializador de fecha personalizado
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Date.class, new DateDeserializer())
                .create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    // Deserializador de fecha para manejar formatos ISO 8601 de .NET
    private static class DateDeserializer implements JsonDeserializer<Date> {
        private final SimpleDateFormat[] formats = {
                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US),
                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US),
                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US),
                new SimpleDateFormat("yyyy-MM-dd", Locale.US)
        };

        @Override
        public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            String dateStr = json.getAsString();
            if (dateStr == null || dateStr.isEmpty()) {
                return null;
            }

            for (SimpleDateFormat format : formats) {
                format.setTimeZone(TimeZone.getTimeZone("UTC"));
                try {
                    return format.parse(dateStr);
                } catch (ParseException e) {
                    // Intentar siguiente formato
                }
            }

            // Si ningún formato funciona, lanzar excepción
            throw new JsonParseException("No se pudo parsear la fecha: " + dateStr);
        }
    }

    public static synchronized RetrofitClient getInstance(Context context) {
        if (instance == null) {
            instance = new RetrofitClient(context);
        }
        return instance;
    }

    public ApiService getApiService() {
        return apiService;
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }
}

