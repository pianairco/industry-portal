package ir.piana.business.portal.data.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "oauth_client")
@Data
public class OauthClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", length = 200, nullable = false, unique = true)
    private String clientId;

    @Column(name = "client_secret_hash", length = 512)
    private String clientSecretHash;

    // You can map redirect_uris / grant_types / scopes as String
    // and later parse them as JSON or split by delimiter.
    @Column(name = "redirect_uris", columnDefinition = "TEXT")
    private String redirectUris;

    @Column(name = "grant_types", columnDefinition = "TEXT")
    private String grantTypes;

    @Column(name = "scopes", columnDefinition = "TEXT")
    private String scopes;

    @Column(name = "public_client", nullable = false)
    private boolean publicClient = false;

    // For JSONB, Hibernate supports @JdbcType or you can keep it as String and parse with Jackson
    @Column(name = "client_metadata", columnDefinition = "jsonb")
    private String clientMetadata;
}