package usco.edu.co.SGML;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SistemaDeGestionMantenimientoLocativoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SistemaDeGestionMantenimientoLocativoApplication.class, args);
	}

}
