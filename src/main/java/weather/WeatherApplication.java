package weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import weather.bot.Bot;

@SpringBootApplication
public class WeatherApplication {

	public static void main(String[] args)throws Exception {
		ConfigurableApplicationContext context = SpringApplication.run(WeatherApplication.class, args);
		TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
		Bot bot = context.getBean(Bot.class);

		botsApi.registerBot(bot);
	}

}
