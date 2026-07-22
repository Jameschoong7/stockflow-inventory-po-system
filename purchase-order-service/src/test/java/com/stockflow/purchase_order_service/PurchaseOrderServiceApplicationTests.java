package com.stockflow.purchase_order_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.kafka.admin.auto-create=false",
		"spring.kafka.listener.auto-startup=false"
})
class PurchaseOrderServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
