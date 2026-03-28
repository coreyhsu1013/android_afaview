package remotedvr.swiftconnection.remote;



import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RemoteControlService {

    @GET("/")
    Call<Void> request(@Query(value = "f", encoded = true) String code);

    @GET("/")
    Call<Void> mouse(@Query(value = "f", encoded = true) String code);

}
