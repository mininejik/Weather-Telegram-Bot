package weather.bot;

import com.fasterxml.jackson.core.JacksonException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import weather.models.UserPreference;
import weather.services.GetLocationService;
import weather.services.MessageService;
import weather.services.OpenMeteoService;
import weather.models.GeoLocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import weather.models.OpenMeteo;
import weather.services.UserPreferenceService;

import java.io.File;
import java.util.Scanner;
import java.util.logging.Logger;

@Component
public class Bot extends TelegramLongPollingBot {
    private static final Log log = LogFactory.getLog(Bot.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final Logger logger =  Logger.getLogger(Bot.class.getName());
    @Autowired
    private UserPreferenceService repositoryService;
    @Autowired
    private OpenMeteoService weatherService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private GetLocationService locationService;

    @Override
    public String getBotToken() {
        String token = "";
        try {
            Scanner scanner = new Scanner(getClass().getClassLoader().getResourceAsStream("token.txt"));
            token = scanner.nextLine();
            scanner.close();
        }
        catch (Exception e)
        {
            logger.info(e.toString());
        }

        return token;
    }

    @Override
    public String getBotUsername() {
        return "CheckWeatherInYourTownbot";
    }

    @Override
    public void onUpdateReceived(Update update){
        if(!update.hasMessage() || !update.getMessage().hasText()) return;
        if(update.getMessage().getText().charAt(0) == '/'){//check if command
            if(update.getMessage().getText().equals("/start")) {
            messageService.message(this, update, "[City Name] – Enter the name of a city or settlement to " +
                    "receive the weather forecast for that location. The forecast includes hourly temperatures, " +
                    "rainfall, and snowfall. For example, \"Paris\" will give you weather forecast for Paris.\n" +
                    "\n" +
                    "[/1-/7] – Enter a number from 1 to 7 to set how many days of forecast you want to receive. " +
                    "For example, /3 will give a 3-day forecast.");
            }
            else
            if(update.getMessage().getText().length() == 5 && Character.isDigit(update.getMessage().getText().charAt(4))
            && update.getMessage().getText().charAt(1) == 'd' && update.getMessage().getText().charAt(2) == 'a' &&
                    update.getMessage().getText().charAt(3) == 'y')
            {
                int days = update.getMessage().getText().charAt(4) - '0'; //getting days in integer
                if(days > 7 || days < 1) {
                    messageService.message(this, update, "Write digit from 1 to 7");
                    return;
                }
                repositoryService.updatePreference(update.getMessage().getFrom().getId(), days);
            }
            else {
                messageService.message(this, update, "Unknown command");
            }
            return;
        }
        if(!update.getMessage().hasText()){
            messageService.message(this, update,"Only text allowed!");
            return;
        }
        logger.info("user " +  update.getMessage().getFrom().getUserName() + " (" +
                update.getMessage().getFrom().getFirstName() + " " +  update.getMessage().getFrom().getLastName() +
                "): " + update.getMessage().getText());

        try{
            GeoLocation location  = locationService.getCity(update.getMessage().getText());
            int days = repositoryService.getPreference(update.getMessage().getFrom().getId()).getDays();
            OpenMeteo weather = weatherService.getWeather(location.getLat(), location.getLon(), days);
            messageService.message(this, update, weather, location);
        }
        catch (JacksonException e)
        {
            logger.info(e.getMessage());
        }
        catch (Exception e)
        {
            if(e.getMessage().equals("Wrong name"))messageService.message(this, update, "Wrong name :(");
            logger.info(e.toString());
        }
    }
}