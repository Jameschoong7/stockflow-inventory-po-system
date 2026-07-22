package com.stockflow.purchase_order_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:purchase-order-test;DB_CLOSE_DELAY=-1",
		"spring.kafka.admin.auto-create=false",
		"spring.kafka.listener.auto-startup=false"
})
class PurchaseOrderServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
