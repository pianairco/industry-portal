-- users, roles, permissions
CREATE TABLE app_user
(
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(512)        NOT NULL,
    enabled       BOOLEAN DEFAULT true,
    phone         CHAR(11)
);

CREATE TABLE role
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE permission
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE user_role
(
    user_id bigint REFERENCES app_user (id) ON DELETE CASCADE,
    role_id bigint REFERENCES role (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permission
(
    role_id       bigint REFERENCES role (id) ON DELETE CASCADE,
    permission_id bigint REFERENCES permission (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- OAuth2 entities
CREATE TABLE oauth_client
(
    id                 BIGSERIAL PRIMARY KEY,
    client_id          VARCHAR(200) UNIQUE NOT NULL,
    client_secret_hash VARCHAR(512),
    redirect_uris      TEXT, -- JSON array or newline separated
    grant_types        TEXT,
    scopes             TEXT,
    public_client      boolean default false,
    client_metadata    jsonb
);

CREATE TABLE oauth_authorization_code
(
    code                  varchar(200) PRIMARY KEY,
    client_id             varchar(200) NOT NULL REFERENCES oauth_client (client_id) ON DELETE CASCADE,
    username              varchar(150),
    redirect_uri          varchar(1000),
    scope                 text,
    code_challenge        varchar(512),
    code_challenge_method varchar(10),
    expires_at            timestamptz  NOT NULL
);

CREATE TABLE oauth_access_token
(
    jti        varchar(200) PRIMARY KEY,
    token      varchar(4000) NOT NULL, -- optional: store JWT or not
    client_id  varchar(200)  NOT NULL REFERENCES oauth_client (client_id),
    username   varchar(150),
    scope      text,
    issued_at  timestamptz   NOT NULL,
    expires_at timestamptz   NOT NULL,
    revoked    boolean default false
);

CREATE TABLE oauth_refresh_token
(
    token_id    varchar(200) PRIMARY KEY,
    token_value varchar(2000) NOT NULL,
    client_id   varchar(200)  NOT NULL REFERENCES oauth_client (client_id),
    username    varchar(150),
    issued_at   timestamptz   NOT NULL,
    expires_at  timestamptz   NOT NULL,
    revoked     boolean default false
);
