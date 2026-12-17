package de.ravencrest.game;

import java.time.Duration;
import java.util.function.IntSupplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    RestClient bankClient(@Value("${bank.api-url}") String url) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(6));

        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    @Bean
    IntSupplier stops() {
        var random = new java.security.SecureRandom();
        return () -> random.nextInt(8);
    }
}