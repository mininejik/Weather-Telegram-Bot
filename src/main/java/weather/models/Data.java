package weather.models;

import java.util.ArrayList;

public class Data {
    private GeoLocation location;
    private ArrayList<TempRecord> weather = new ArrayList<>();
    public Data(OpenMeteo weather, GeoLocation location)
    {
        this.location = location;
        String[] time = weather.getHourly().getTime();
        double[] temperature = weather.getHourly().getTemperature_2m();
        for(int i = 0; i < time.length; ++i)
        {
            String year, month, day, hour;

            year = "" + time[i].charAt(0) + time[i].charAt(1) + time[i].charAt(2) + time[i].charAt(3);
            month = "" + time[i].charAt(5) + time[i].charAt(6);
            day = "" + time[i].charAt(8) + time[i].charAt(9);
            hour = "" + time[i].charAt(11) + time[i].charAt(12);
            this.weather.add(new TempRecord(new Time(Integer.parseInt(year), Integer.parseInt(month),
                    Integer.parseInt(day), Integer.parseInt(hour)), temperature[i]));
        }

    }
    public ArrayList<TempRecord> getWeather(){return weather;}
    public static class TempRecord{
        private final Time time;
        private final double temperature;
        public TempRecord(Time time, double temperature)
        {
            this.time = time;
            this.temperature = temperature;
        }
        public Time getTime(){return time;}
        public double getTemperature(){return temperature;}
    }
}
