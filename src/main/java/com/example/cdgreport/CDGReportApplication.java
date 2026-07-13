package com.example.cdgreport;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//config,auto config,component scanning
public class CDGReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(CDGReportApplication.class, args);//starts spring and context, discovers components, starts web server, configs dependencies

    }
}
