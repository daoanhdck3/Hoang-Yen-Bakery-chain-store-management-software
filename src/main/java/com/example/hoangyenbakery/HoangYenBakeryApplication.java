package com.example.hoangyenbakery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class HoangYenBakeryApplication {


    public static void main(String[] args) {
        SpringApplication.run(HoangYenBakeryApplication.class, args);
    }

}
