package ch.zhaw.cylo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling

public class CyloApplication {

	public static void main(String[] args) {
		SpringApplication.run(CyloApplication.class, args);
	}

}
