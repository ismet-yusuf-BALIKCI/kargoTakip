package com.kargotakip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Uygulamanın başlangıç sınıfı: Spring Boot yapılandırmasını etkinleştirir. */
@SpringBootApplication
public class KargoTakipApplication {

    /** Spring ortamını ve gömülü web sunucusunu başlatır. */
    public static void main(String[] args) {
        SpringApplication.run(KargoTakipApplication.class, args);
    }
}
