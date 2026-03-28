package remotedvr.swiftconnection.push;


import remotedvr.swiftconnection.push.model.GetPushSchedulingDVRRequest;
import remotedvr.swiftconnection.push.model.GetPushSchedulingDVRResponse;
import remotedvr.swiftconnection.push.model.SetPushSchedulingDVRRequest;
import remotedvr.swiftconnection.push.model.SetPushSchedulingDVRResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface PushControlService {
    @POST("/dvr/cmd")
    @Headers({
            "Content-Disposition:form-data;name=\"datafile\";filename=command.xml",
            "Content-Type:text/xml"
    })
    Call<SetPushSchedulingDVRResponse> setPushScheduling(@Body SetPushSchedulingDVRRequest value);

    @POST("/dvr/cmd")
    @Headers({
            "Content-Disposition:form-data;name=\"datafile\";filename=command.xml",
            "Content-Type:text/xml"
    })
    Call<GetPushSchedulingDVRResponse> getPushScheduling(@Body GetPushSchedulingDVRRequest value);

}
