package weather.services;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import weather.models.OpenMeteo;

import java.time.LocalDate;

@Service
public class OpenMeteoService {
    private final ObjectMapper mapper = new ObjectMapper();
    private RestTemplate template = new RestTemplate();
    public OpenMeteo getWeather(String lat, String lon, int days)throws Exception
    {
        LocalDate today = LocalDate.now();
        LocalDate end = today.plusDays(days);
        String weatherResponse = template.getForObject(
                "https://api.open-meteo.com/v1/forecast?latitude=" + lat +
                        "&longitude=" + lon +
                        "&hourly=temperature_2m,rain,snowfall" +
                     "&start_date=" + today +
                        "&end_date=" + end +
                        "&timezone=auto",
                String.class
        );
        return mapper.readValue(weatherResponse, OpenMeteo.class);
    }
}
