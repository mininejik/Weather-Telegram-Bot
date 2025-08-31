package weather.models;

public class Time{
    private final int year, month, day, hour;
    public Time(int year, int month, int day, int hour) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
    }
    public int getYear() {return year;}
    public int getMonth() {return month;}
    public int getDay() {return day;}
    public int getHour() {return hour;}
}