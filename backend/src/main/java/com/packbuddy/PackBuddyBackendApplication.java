package com.packbuddy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PackBuddyBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(PackBuddyBackendApplication.class, args);
		System.out.println("Started Packbuddy Application!");
	}

}
