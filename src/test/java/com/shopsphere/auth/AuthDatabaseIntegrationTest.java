
package com.shopsphere.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class AuthDatabaseIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldConnectToShopSphereTestDatabase() throws Exception {

        try (Connection connection = dataSource.getConnection()) {

            assertEquals(
                    "shopsphere_auth_test_db",
                    connection.getCatalog()
            );
        }
    }
}
