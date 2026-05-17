package com.betatrem.auth_infrastructure_security.config.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

/**
 * RSA JWT configuration contract for auth-service.
 *
 * <p>Key material can be supplied in two mutually exclusive ways:</p>
 * <ul>
 *   <li><b>Inline PEM</b> – {@code public-key-pem}
 *       (multiline YAML block). Suitable for env-var injection via Kubernetes Secrets.</li>
 *   <li><b>File location</b> – {@code public-key-location}
 *       (Spring {@link Resource} path). Preferred for local development using
 *       {@code classpath:keys/local/public.pem} or {@code file:/path/to/key.pem}.</li>
 * </ul>
 *
 * <p>Resolution order: {@code *-location} takes priority over {@code *-pem} when both are set.</p>
 */
@ConfigurationProperties(prefix = "platform.security.jwt.rsa")
public class RsaJwtProperties {

    private String issuer = "identity-service";

    // ── Inline PEM (env-var / Kubernetes Secret injection) ────────────────────
    private String publicKeyPem;

    // ── File location (local dev / classpath or file:// mount) ────────────────
    private Resource publicKeyLocation;

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getPublicKeyPem() {
        return publicKeyPem;
    }

    public void setPublicKeyPem(String publicKeyPem) {
        this.publicKeyPem = publicKeyPem;
    }

    public Resource getPublicKeyLocation() {
        return publicKeyLocation;
    }

    public void setPublicKeyLocation(Resource publicKeyLocation) {
        this.publicKeyLocation = publicKeyLocation;
    }
}
