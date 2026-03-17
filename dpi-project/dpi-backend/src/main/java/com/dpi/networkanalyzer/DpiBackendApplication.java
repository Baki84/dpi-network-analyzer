package com.dpi.networkanalyzer;

import com.dpi.networkanalyzer.capture.PacketSnifferService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DpiBackendApplication {


    public static void main(String[] args) {
        SpringApplication.run(DpiBackendApplication.class, args);
    }
    @Bean
    CommandLineRunner startSniffer(PacketSnifferService sniffer) {
        return args -> {
            sniffer.startSniffer();
        };
    }
}
