package spring.diarioProfessionale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DiarioProfessionaleApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiarioProfessionaleApplication.class, args);
		System.out.println("App in ascolto sulla porta 8092");
	}

}
