package com.taskscheduler.taskservice.service;
import com.taskscheduler.taskservice.config.JwtConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
public class JwtServiceTest {
    private JwtService jwtService;
    private JwtConfig jwtConfig;
    @BeforeEach
    void setUp() throws Exception {
        jwtConfig = Mockito.mock(JwtConfig.class);
        when(jwtConfig.getSecret()).thenReturn("test-secret-0123456789");
        jwtService = new JwtService(jwtConfig);
        // set ttlSeconds (private field) via reflection for deterministic tests
        Field ttlField = JwtService.class.getDeclaredField("ttlSeconds");
        ttlField.setAccessible(true);
        ttlField.setLong(jwtService, 3600L);
    }
    @AfterEach
    void tearDown() {
        // nothing to cleanup
    }

    @Test
    void extractUsernameIfTokenIsValid_malformedToken_returnsNull() {
        String result = jwtService.extractUsernameIfTokenIsValid("not-a-valid-token");
        assertNull(result);
    }

    @Test
    void constantTimeEquals_reflection_checksBothBranches() throws Exception {
        // equal strings
        String a = "abcdef";
        String b = "abcdef";
        java.lang.reflect.Method m = JwtService.class.getDeclaredMethod("constantTimeEquals", String.class, String.class);
        m.setAccessible(true);
        boolean eq = (boolean) m.invoke(null, a, b);
        assertTrue(eq);
        // different lengths -> false
        String c = "short";
        String d = "longer";
        boolean neq = (boolean) m.invoke(null, c, d);
        assertFalse(neq);
    }
}
