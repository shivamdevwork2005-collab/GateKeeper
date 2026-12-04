package in.coderarmy.gatekeeper.anlytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;

@SpringBootApplication(exclude = MongoAutoConfiguration.class)
public class AnlyticServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AnlyticServiceApplication.class, args);
	}

}
