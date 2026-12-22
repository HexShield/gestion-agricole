package com.agri.recolte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class RecolteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecolteServiceApplication.class, args);
    }
}
