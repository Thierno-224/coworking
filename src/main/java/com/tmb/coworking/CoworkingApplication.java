package com.tmb.coworking;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class CoworkingApplication {

	@Bean
	Clock bookingClock() {
		return Clock.system(ZoneId.of("Europe/Paris"));
	}

	public static void main(String[] args) {
		SpringApplication.run(CoworkingApplication.class, args);
	}

}
