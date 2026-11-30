package com.cocina_capital.ms_promocion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.cloud.openfeign.EnableFeignClients
@SpringBootApplication
public class MsPromocionApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsPromocionApplication.class, args);
	}

}
