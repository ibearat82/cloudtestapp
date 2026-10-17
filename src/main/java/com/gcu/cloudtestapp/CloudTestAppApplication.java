package com.gcu.cloudtestapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the CST-323 Cloud Test Application.
 * A small Vendor and Purchase Order tracker used to test deployments
 * on Azure, Heroku, AWS and Google Cloud.
 */
@SpringBootApplication
public class CloudTestAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudTestAppApplication.class, args);
    }
}
