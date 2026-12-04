package com.portfolio.BudgetControl;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:budget_control_test")
@ActiveProfiles("dev")
class BudgetControlApplicationTests {

	@Test
	void contextLoads() {
	}

}
