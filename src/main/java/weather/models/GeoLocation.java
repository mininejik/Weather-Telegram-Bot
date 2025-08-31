package weather.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoLocation {
    private String lat;
    private String lon;
    private String name;
    public GeoLocation(String lat, String lon, String name)
    {
        this.lat = lat;
        this.lon = lon;
        this.name = name;
    }
    public GeoLocation(){}
    public String getName(){return name;}
    public String getLat() { return lat; }
    public void setLat(String lat) { this.lat = lat; }
    public String getLon() { return lon; }
    public void setLon(String lon) { this.lon = lon; }
}