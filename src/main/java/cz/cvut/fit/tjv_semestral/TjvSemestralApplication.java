package cz.cvut.fit.tjv_semestral;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
		(exclude = { SecurityAutoConfiguration.class })
public class TjvSemestralApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(TjvSemestralApplication.class, args);
	}


}
