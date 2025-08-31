package weather.models;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenMeteo{

    private Hourly hourly;

    public Hourly getHourly() { return hourly; }
    public void setHourly(Hourly hourly) { this.hourly = hourly; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Hourly {
        private double[] temperature_2m;
        private String[] time;
        private double[] rain;
        private double[] snowfall;

        public double[] getTemperature_2m() { return temperature_2m; }
        public void setTemperature_2m(double[] temperature_2m) { this.temperature_2m = temperature_2m; }

        public String[] getTime() { return time; }
        public void setTime(String[] time) { this.time = time; }

        public double[] getRain() { return rain; }
        public void setRain(double[] rain) { this.rain = rain; }

        public double[] getSnowfall() { return snowfall; }
        public void setSnowfall(double[] snowfall) { this.snowfall = snowfall; }
    }
}
