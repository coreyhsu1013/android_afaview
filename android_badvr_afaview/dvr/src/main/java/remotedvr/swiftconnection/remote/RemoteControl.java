package remotedvr.swiftconnection.remote;

import android.util.Base64;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;

public class RemoteControl {
    private static final int TIME_OUT = 15;

    private String m_baseUrl;
    private OkHttpClient.Builder m_httpClient = new OkHttpClient.Builder();
    protected RemoteControlService m_service;


    public RemoteControl(String url, String username, String password) {
        createService(url, username, password);
    }

    private RemoteControlService createService(String url, String username, String password) {
        if (url != null && username != null && password != null) {
            m_baseUrl = url;

            String credentials = username + ":" + password;
            final String basic =
                    "Basic " + Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
            m_httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Interceptor.Chain chain) throws IOException {
                    Request original = chain.request();
                    Request.Builder requestBuilder = original.newBuilder()
                            .header("Authorization", basic)
                            .header("Connection", "close")
                            .method(original.method(), original.body());
                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            m_httpClient.addInterceptor(loggingInterceptor);
            m_httpClient.connectTimeout(TIME_OUT, TimeUnit.SECONDS);
            m_httpClient.writeTimeout(TIME_OUT, TimeUnit.SECONDS);
            m_httpClient.readTimeout(TIME_OUT, TimeUnit.SECONDS);
        }


        //http://ip:port/cgi-bin/ir.cgi?cmd=irValue
//            http://GUCXU8GB21MP71EH111A:80
        OkHttpClient client = m_httpClient.build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(m_baseUrl)
                .client(client).build();
        m_service = retrofit.create(RemoteControlService.class);
        return m_service;
    }

    public RemoteControlService getService() {
        return m_service;
    }
}
