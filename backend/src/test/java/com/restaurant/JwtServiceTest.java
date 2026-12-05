package com.restaurant;

import com.restaurant.security.JwtService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for signed access-token creation and validation. */
class JwtServiceTest {
    /** Verifies that a token preserves identity, branch and role claims. */
    @Test
    void issuesAndParsesAccessToken() {
        JwtService service = new JwtService("01234567890123456789012345678901", 30);
        String token = service.issue(7L, "test-user", 3L, List.of("ROLE_WAITER"));
        var claims = service.parse(token);
        assertEquals("7", claims.getSubject());
        assertEquals("test-user", claims.get("username"));
        assertEquals(3, ((Number) claims.get("branchId")).intValue());
        assertTrue(((List<?>) claims.get("roles")).contains("ROLE_WAITER"));
    }

    /** Rejects signing secrets shorter than the configured minimum. */
    @Test
    void rejectsShortSigningSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("short", 30));
    }
}
