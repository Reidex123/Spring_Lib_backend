package com.university.library.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.university.library.config.JwtProperties;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import io.jsonwebtoken.Claims;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private JwtProperties createProps(String secret, long expMs) {
        JwtProperties props = new JwtProperties();
        props.setSecret(secret);
        props.setExpirationMs(expMs);
        props.setIssuer("library-test");
        return props;
    }

    private User sampleUser() {
        User u = new User("Maya Patel", "maya.patel@university.edu", "hashed", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(u, "id", 42L);
        return u;
    }

    @Test
    void generateAndParseValidToken() {
        JwtService service = new JwtService(createProps("a-very-strong-secret-key-exceeding-32-bytes!", 60_000L));
        User user = sampleUser();

        String token = service.generateToken(user);
        assertThat(service.isValidToken(token)).isTrue();
        assertThat(service.extractSubject(token)).isEqualTo("maya.patel@university.edu");

        Claims claims = service.parseClaims(token);
        assertThat(claims.get("role", String.class)).isEqualTo("STUDENT");
        assertThat(claims.get("uid", Number.class).longValue()).isEqualTo(42L);
        assertThat(claims.getIssuer()).isEqualTo("library-test");
    }

    @Test
    void supportsBase64PrefixedSecret() {
        String b64 = "base64:" + Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());
        JwtService service = new JwtService(createProps(b64, 60_000L));

        String token = service.generateToken(sampleUser());
        assertThat(service.isValidToken(token)).isTrue();
    }

    @Test
    void rejectsShortSecretKey() {
        assertThatThrownBy(() -> new JwtService(createProps("too-short", 60_000L)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    void rejectsExpiredTokenAndTamperedSignature() {
        JwtService shortLived = new JwtService(createProps("a-very-strong-secret-key-exceeding-32-bytes!", -1_000L));
        String expired = shortLived.generateToken(sampleUser());
        assertThat(shortLived.isValidToken(expired)).isFalse();

        JwtService valid = new JwtService(createProps("a-very-strong-secret-key-exceeding-32-bytes!", 60_000L));
        String token = valid.generateToken(sampleUser());
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");
        assertThat(valid.isValidToken(tampered)).isFalse();
    }

    @Test
    void rejectsTokenWithWrongIssuer() {
        JwtProperties otherProps = createProps("a-very-strong-secret-key-exceeding-32-bytes!", 60_000L);
        otherProps.setIssuer("different-issuer");
        JwtService issuerA = new JwtService(otherProps);
        JwtService issuerB = new JwtService(createProps("a-very-strong-secret-key-exceeding-32-bytes!", 60_000L));

        String token = issuerA.generateToken(sampleUser());
        assertThat(issuerB.isValidToken(token)).isFalse();
    }
}
