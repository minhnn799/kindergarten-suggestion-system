package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@RequiredArgsConstructor
public class KindergartenSuggestionSystemApplication implements CommandLineRunner {

    static void main(String[] args) {
        SpringApplication.run(KindergartenSuggestionSystemApplication.class, args);
    }

    @Override
    public void run(String... args) {
    }
}
