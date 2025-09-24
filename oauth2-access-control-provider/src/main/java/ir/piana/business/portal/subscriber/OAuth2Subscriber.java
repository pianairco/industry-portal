package ir.piana.business.portal.subscriber;

import ir.piana.business.portal.data.entity.OauthClient;
import ir.piana.business.portal.data.repository.OauthClientRepository;
import ir.piana.business.portal.utils.ClientSecretUtil;
import ir.piana.business.portal.utils.SecureRandomUtil;
import ir.piana.cloud.solution.httpproxy.subscriber.HttpSubscriber;
import ir.piana.cloud.solution.httpproxy.subscriber.NatsStream;
import ir.piana.cloud.solution.httpproxy.utils.dto.HttpRequestData;
import ir.piana.cloud.solution.httpproxy.utils.dto.HttpResponseData;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@NatsStream(name = "HTTP_PROXY", durablePrefix = "apitest")
public class OAuth2Subscriber {
    private final OauthClientRepository oauthClientRepository;

    public OAuth2Subscriber(OauthClientRepository oauthClientRepository) {
        this.oauthClientRepository = oauthClientRepository;
    }

    @HttpSubscriber(method = "GET", pathPattern = "/oauth2/authorize")
    public HttpResponseData authorize(HttpRequestData request) {
        Map<String, String> queryParams = request.getQueryParams();
        String responseType = queryParams.get("response_type");
        String client_id = queryParams.get("client_id");
        String redirect_uri = queryParams.get("redirect_uri");
        String scope = queryParams.get("scope");
        String state = queryParams.get("state");
        String code_challenge = queryParams.get("code_challenge");
        String code_challenge_method = queryParams.get("code_challenge_method");

        OauthClient byClientId = oauthClientRepository.findByClientId(client_id);
        if (byClientId.getRedirectUris().equals(redirect_uri)) {

        }

//        ClientSecretUtil.verifySecret(cli, byClientId.getClientSecretHash();


        String code = SecureRandomUtil.randomBase64Url(32);

        return new HttpResponseData(200, "OK".getBytes(StandardCharsets.UTF_8));
    }
}
