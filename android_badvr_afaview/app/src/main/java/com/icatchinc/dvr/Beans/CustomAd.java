package com.icatchinc.dvr.Beans;

public class CustomAd {
    public String id;
    public String image_url;
    public String click_url;
    public String upload_date;

    public CustomAd(String id, String image_url, String click_url, String upload_date) {
        this.id = id;
        this.image_url = image_url;
        this.click_url = click_url;
        this.upload_date = upload_date;
    }
}
