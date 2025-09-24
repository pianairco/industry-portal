package ir.piana.business.portal.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name="oauth_authorization_code")
@Data
public class AuthorizationCode {
    @Id
    private String code; // random secure string

    @Column(name="client_id", nullable=false)
    private String clientId;

    private String username;
    private String redirectUri;
    private String scope;

    @Column(name="code_challenge")
    private String codeChallenge;

    @Column(name="code_challenge_method")
    private String codeChallengeMethod;

    @Column(name="expires_at")
    private Instant expiresAt;
}