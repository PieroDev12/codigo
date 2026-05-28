package com.codigo.cowork;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CoworkApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(CoworkApiApplication.class, args);
		System.out.println("La aplicación arranco correctamente en el puerto 9090");
	}

}
