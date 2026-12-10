package com.discograph;

import org.springframework.boot.SpringApplication;

public class TestDiscographApplication {

	public static void main(String[] args) {
		SpringApplication.from(DiscographApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
