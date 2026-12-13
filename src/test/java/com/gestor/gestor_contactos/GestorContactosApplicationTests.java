package com.gestor.gestor_contactos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"ADMIN_USER=usuario_test_falso",
		"ADMIN_PASSWORD=contrasena_test_falsa",
		"REMEMBER_ME_KEY=clave_remember_me_test_falsa"
})
class GestorContactosApplicationTests {

	@Test
	void contextLoads() {
	}

}
