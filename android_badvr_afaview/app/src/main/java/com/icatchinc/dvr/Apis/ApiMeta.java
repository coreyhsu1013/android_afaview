package com.icatchinc.dvr.Apis;

public class ApiMeta {
    public static String SERVER_IP = "http://13.67.105.74";
    public static String GET_LAST_IMAGE_DATE = "/AD/GetLastImageDate.asp";
    public static String GET_ADS = "/AD/GetAds.asp";
    public static String PUT_CLICKED_COUNT = "/AD/PutClickedCount.asp";

    public enum Parameter {
        Id("id");

        public String name;

        Parameter(String name) {
            this.name = name;
        }
    }
}
