package com.betatrem.auth_infrastructure_security.config.jwt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * RSA JWT bean wiring for auth-service.
 *
 * <p>Key resolution order (first non-null/non-blank wins):</p>
 * <ol>
 *   <li>{@code public-key-location} — Spring Resource (classpath: or file:)</li>
 *   <li>{@code public-key-pem} — inline PEM string (env-var injection)</li>
 * </ol>
 *
 * @see RsaJwtProperties for full configuration contract and examples.
 */
@Configuration
@EnableConfigurationProperties(RsaJwtProperties.class)
public class RsaJwtConfig {

    @Bean
    public RSAPublicKey authJwtPublicKey(RsaJwtProperties props) {
        return parsePublicKey(resolveKeyMaterial(
                props.getPublicKeyLocation(),
                props.getPublicKeyPem(),
                "platform.security.jwt.rsa.public-key-location / public-key-pem"));
    }

    @Bean
    public JwtDecoder jwtDecoder(RSAPublicKey publicKey) {
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    // ── Key resolution ────────────────────────────────────────────────────────

    /**
     * Resolves key PEM content from a Resource location or an inline PEM string.
     * Location takes priority when both are provided.
     */
    private String resolveKeyMaterial(Resource location, String inlinePem, String propertyHint) {
        if (location != null && location.exists()) {
            try {
                return location.getContentAsString(StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Failed to read key from location: " + location.getDescription(), e);
            }
        }
        if (inlinePem != null && !inlinePem.isBlank()) {
            return inlinePem;
        }
        throw new IllegalStateException(
                "No RSA key material configured. Set " + propertyHint);
    }

    // ── PEM parsing ───────────────────────────────────────────────────────────
    private RSAPublicKey parsePublicKey(String pem) {
        try {
            byte[] der = decodePem(pem);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse RSA public key PEM", e);
        }
    }

    private byte[] decodePem(String pem) {
        String normalized = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(normalized);
    }
}
