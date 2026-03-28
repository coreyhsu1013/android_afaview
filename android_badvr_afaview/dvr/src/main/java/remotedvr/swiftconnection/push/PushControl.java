package remotedvr.swiftconnection.push;

import android.util.Base64;

import androidx.annotation.NonNull;
import androidx.multidex.BuildConfig;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public class PushControl {
    private static final int TIME_OUT = 15;

    private String m_baseUrl;

    private OkHttpClient.Builder m_httpClient = new OkHttpClient.Builder();

    protected PushControlService m_service;


    protected PushControl(@NonNull String url,
                          @NonNull String username,
                          @NonNull String password) {
        createService(url, username, password);
    }

    private PushControlService createService(String url,
                                             String username,
                                             String password) {
        m_baseUrl = url;
        Retrofit.Builder builder = new Retrofit.Builder().baseUrl(m_baseUrl);

        String credentials = username + ":" + password;
        final String basic =
                "Basic " + Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
        m_httpClient.addInterceptor(new Interceptor() {
            @Override
            public Response intercept(Interceptor.Chain chain) throws IOException {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder()
                        .header("Authorization", basic)
                        .method(original.method(), original.body());
                Request request = requestBuilder.build();
                return chain.proceed(request);
            }
        });

        if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor
                    httpLoggingInterceptor = new HttpLoggingInterceptor();
            httpLoggingInterceptor.setLevel(HttpLoggingInterceptor.Level.HEADERS);
            httpLoggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            m_httpClient.addInterceptor(httpLoggingInterceptor);
        }

        m_httpClient.connectTimeout(TIME_OUT, TimeUnit.SECONDS);
        m_httpClient.writeTimeout(TIME_OUT, TimeUnit.SECONDS);
        m_httpClient.readTimeout(TIME_OUT, TimeUnit.SECONDS);


        XmlMapper objectMapper = new XmlMapper();
        objectMapper.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        objectMapper.configure(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES, false);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        OkHttpClient client = m_httpClient.build();
        Retrofit retrofit = builder.client(client)
                .baseUrl(m_baseUrl)
                .addConverterFactory(JacksonConverterFactory.create(objectMapper))
                .build();
        m_service = retrofit.create(PushControlService.class);
        return m_service;
    }

    public PushControlService getService() {
        return m_service;
    }
}
