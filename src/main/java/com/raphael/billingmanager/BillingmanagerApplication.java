package com.raphael.billingmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BillingmanagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BillingmanagerApplication.class, args);
	}

}
