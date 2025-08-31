package weather.services;

import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.markers.SeriesMarkers;
import org.springframework.stereotype.Service;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.BitmapEncoder;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import weather.bot.Bot;
import weather.models.Data;
import weather.models.GeoLocation;
import weather.models.OpenMeteo;
import weather.models.Time;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.logging.Logger;

@Service
public class MessageService {
    private Logger logger = Logger.getLogger("MessageService");
    private void sendImageFromBytes(Bot bot, Update update, byte[] imageBytes) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(update.getMessage().getChatId().toString());
        sendPhoto.setPhoto(new InputFile(new ByteArrayInputStream(imageBytes), "chart.png"));
        try {
            bot.execute(sendPhoto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void sendMessage(Bot bot, Update update, String message)
    {
        SendMessage sendMessage = new SendMessage(update.getMessage().getChatId().toString(), message);
        try {
            bot.execute(sendMessage);
        }
        catch (TelegramApiException e){
            logger.info(e.getMessage());
        }
    }
    private XYChart graph(ArrayList<Integer> xData, ArrayList<Double> yData)
    {
        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title("Temperature")
                .xAxisTitle("Hours")
                .yAxisTitle("°C")
                .build();

        chart.getStyler().setPlotGridLinesVisible(true);
        chart.getStyler().setPlotBackgroundColor(java.awt.Color.DARK_GRAY);
        chart.getStyler().setChartBackgroundColor(java.awt.Color.BLACK);
        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setAxisTickLabelsColor(java.awt.Color.WHITE);
        chart.getStyler().setChartFontColor(java.awt.Color.WHITE);
        chart.getStyler().setXAxisTitleVisible(true);
        chart.getStyler().setYAxisTitleVisible(true);
        chart.getStyler().setPlotBorderVisible(false);


        XYSeries series = chart.addSeries("Temperature", xData, yData);
        series.setLineColor(java.awt.Color.ORANGE);
        series.setMarker(SeriesMarkers.CIRCLE);

        return chart;
    }
    public String markHottestAndColdest(ArrayList<Data.TempRecord> dayRecords, String message) {
        if(dayRecords.isEmpty()) return message;

        int idxMax = 0;
        int idxMin = 0;
        double max = dayRecords.get(0).getTemperature();
        double min = dayRecords.get(0).getTemperature();

        //looking for min and max temperature of the day
        for (int i = 1; i < dayRecords.size(); i++) {
            double temp = dayRecords.get(i).getTemperature();
            if (temp > max) {
                max = temp;
                idxMax = i;
            }
            if (temp < min) {
                min = temp;
                idxMin = i;
            }
        }
        //splitting line into array
        String[] lines = message.split("\n");
        //adding emojis
        lines[idxMax + 2] += "☀️"; // + 2 because of header (date)
        lines[idxMin + 2] += "🥶";

        return String.join("\n", lines);
    }


    public void message(Bot bot, Update update, OpenMeteo weather, GeoLocation location)throws Exception
    {
        //getting data
        Data data = new Data(weather, location);
        Time time = data.getWeather().get(0).getTime();
        String hour = Integer.toString(time.getHour());
        if(hour.length() == 1)hour = "0" + hour;
        hour += ":00";
        String temp = Double.toString(data.getWeather().get(0).getTemperature());
        if(temp.length() == 3)temp = " " + temp;
        //making header
        sendMessage(bot, update, "Weather at:\n" + location.getName());
        ArrayList<Double> yData = new ArrayList<>();
        ArrayList<Integer> xData = new ArrayList<>();
        ArrayList<Data.TempRecord> dayRecords = new ArrayList<>();
        //processing first iteration
        String message = time.getDay() + "." + time.getMonth() + "." + time.getYear() + "\n\n" +
                hour + "- " + temp + "°C";
        xData.add(0);
        yData.add(data.getWeather().get(0).getTemperature());
        dayRecords.add(new Data.TempRecord(data.getWeather().get(0).getTime(),
                data.getWeather().get(0).getTemperature()));
        double[] rain = weather.getHourly().getRain();
        double[] snow = weather.getHourly().getSnowfall();
        if(rain != null && rain[0] > 0)message += "\uD83C\uDF27";
        if(snow != null && snow[0] > 0)message += "❄\uFE0F";
        message+="\n";
        //processing other data
        for(int i = 1; i < data.getWeather().size(); ++i)
        {
            time = data.getWeather().get(i).getTime();
            if(time.getDay() != data.getWeather().get(i - 1).getTime().getDay()) { //if new day
            //marking the hottest and the coldest hour of the day
            message = markHottestAndColdest(dayRecords, message);
            //making graph
            XYChart chart = graph(xData, yData);
            byte[] imageBytes = BitmapEncoder.getBitmapBytes(chart, BitmapEncoder.BitmapFormat.PNG);
            //sending data
            sendMessage(bot, update, message);
            sendImageFromBytes(bot, update, imageBytes);
            //clearing data
            xData.clear();
            yData.clear();
            message = time.getDay() + "." + time.getMonth() + "." + time.getYear() + "\n\n";
            dayRecords.clear();
            }
            //adding new hour
            dayRecords.add(new Data.TempRecord(data.getWeather().get(i).getTime(),
                    data.getWeather().get(i).getTemperature()));
            //adding data to the graph
            xData.add(time.getHour());
            yData.add(data.getWeather().get(i).getTemperature());
            //adding new hour
            hour = Integer.toString(time.getHour());
            if(hour.length() == 1)hour = "0" + hour;
            hour += ":00";
            temp = Double.toString(data.getWeather().get(i).getTemperature());
            if(temp.length() == 3)temp = " " + temp;
            message += hour + "- " + temp + "°C";
            if(rain != null && rain[i] > 0)message += "\uD83C\uDF27";
            if(snow != null && snow[i] > 0)message += "❄\uFE0F";
            message+="\n";
        }
    }
    public void message(Bot bot, Update update, String message)
    {
        sendMessage(bot, update, message);
    }
}
