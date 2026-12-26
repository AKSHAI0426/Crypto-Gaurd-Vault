package com.cryptguard.vault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CryptGuardVaultApplication {

    public static void main(String[] args) {
        SpringApplication.run(CryptGuardVaultApplication.class, args);
    }
}
