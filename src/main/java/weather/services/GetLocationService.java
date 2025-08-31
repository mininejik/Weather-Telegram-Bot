package weather.services;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import weather.models.GeoLocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.logging.Logger;

@Service
public class GetLocationService {
    private final Logger logger =  Logger.getLogger(GetLocationService.class.getName());
    private final ObjectMapper mapper = new ObjectMapper();
    private RestTemplate template = new RestTemplate();
    public GeoLocation getCity(String city) throws Exception
    {
        String geo = template.getForObject("https://nominatim.openstreetmap.org/search?city=" + city +
                "&format=json", String.class);
        if(geo == null || geo.isEmpty()){
            logger.info("Wrong name");
            throw new Exception("Wrong name");
        }
        GeoLocation[] locations = mapper.readValue(geo, GeoLocation[].class);
        logger.info("location: " + locations[0].getLat() + " " +
                locations[0].getLon() + " " + locations[0].getName());
        return new GeoLocation(locations[0].getLat(), locations[0].getLon(), locations[0].getName());
    }
}
