package tn.ms.candidats;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MsCandidatsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsCandidatsApplication.class, args);
    }

    // Données de démo
    @Bean
    CommandLineRunner seed(CandidatRepository repo) {
        return args -> {
            repo.save(new Candidat("Ben Salah", "Ahmed", "ahmed@mail.com"));
            repo.save(new Candidat("Trabelsi", "Sarra", "sarra@mail.com"));
            repo.save(new Candidat("Gharbi", "Yassine", "yassine@mail.com"));
        };
    }
}
