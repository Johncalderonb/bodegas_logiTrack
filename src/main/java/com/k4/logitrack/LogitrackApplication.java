package com.k4.logitrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal: arranca la aplicación Spring Boot y el servidor embebido en el puerto 8080.
 */
@SpringBootApplication
public class LogitrackApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogitrackApplication.class, args);
		System.out.println("LogiTrack iniciado!");
	}
}
