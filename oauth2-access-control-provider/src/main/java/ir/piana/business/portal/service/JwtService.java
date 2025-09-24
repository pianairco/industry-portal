package ir.piana.business.portal.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.BadJWTException;
import com.nimbusds.jwt.proc.JWTProcessor;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JwtService {
    private final RSAKey rsaJwk; // use persistent key or keystore
    private final JWSHeader jwsHeader;
    private final JWSSigner signer;
    private final JWTProcessor<SecurityContext> jwtProcessor;

    public JwtService(RSAKey rsaJwk) throws JOSEException {
        this.rsaJwk = rsaJwk;
        this.signer = new RSASSASigner(rsaJwk.toPrivateKey());
        this.jwsHeader = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(rsaJwk.getKeyID()).build();
        // For verification, build a JwtProcessor that fetches public JWK set...
        // For library, you can expose a verify(token) method using rsaJwk.toPublicKey()
    }

    public String createAccessToken(String username, String clientId,
                                    List<String> scopes, Map<String,Object> extraClaims,
                                    Duration ttl) throws JOSEException {
        Instant now = Instant.now();
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .issuer("https://auth.piana.ir")
                .subject(username)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(ttl)))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", String.join(" ", scopes))
                .claim("client_id", clientId);

        if (extraClaims != null) extraClaims.forEach(claims::claim);

        SignedJWT signedJWT = new SignedJWT(jwsHeader, claims.build());
        signedJWT.sign(signer);
        return signedJWT.serialize();
    }

    public JWTClaimsSet verify(String token) throws ParseException, JOSEException, BadJWTException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        RSASSAVerifier verifier = new RSASSAVerifier(rsaJwk.toRSAPublicKey());
        if (!signedJWT.verify(verifier)) throw new BadJWTException("invalid signature");
        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
        // check expiry, issuer etc
        Date exp = claims.getExpirationTime();
        if (exp == null || exp.before(new Date())) throw new BadJWTException("expired");
        return claims;
    }

    // Expose JWKS JSON for resource servers
    public String jwksJson() {
        JWKSet set = new JWKSet(rsaJwk.toPublicJWK());
        return set.toJSONObject().toString();
    }
}
