package com.magicinventory.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MagicInventoryApplication {

  public static void main(String[] args) {
    SpringApplication.run(MagicInventoryApplication.class, args);
  }

}
