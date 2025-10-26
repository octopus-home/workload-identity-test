package com.matt.test.workload_identity.controllers;

import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenRequestContext;
import com.azure.identity.DefaultAzureCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@RestController
@Slf4j
public class WebController {

    @GetMapping("/hello")
    public String hello(String msg) {
        return "hello " + msg;
    }

    @GetMapping("/env")
    public String env() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
//        System.out.println(mapper.writeValueAsString(environment));
        System.out.println("===================================");
        Map<String, String> envMap = System.getenv();
        for (Map.Entry<String, String> entry : envMap.entrySet()) {
            System.out.println(entry.getKey() + ":" + entry.getValue());
        }
        return mapper.writeValueAsString(envMap);
    }

    @GetMapping("/token")
    public String token() {

        DefaultAzureCredential credential = new DefaultAzureCredentialBuilder().build();
        AccessToken tokenSync = credential.getTokenSync(new TokenRequestContext().addScopes("api://c5a48682-dbbe-482e-8064-577cfda906ec/.default"));
        log.info(tokenSync.getToken());
        String token = tokenSync.getToken();
        HttpClient client = HttpClient.newHttpClient();

        // 构建 GET 请求
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://m01apim.azure-api.net/get"))
                .setHeader("Authorization", "Bearer " + token).GET().build();

        // 发送请求并获取响应
        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // 打印响应状态码和内容
        System.out.println("Status code: " + response.statusCode());
        System.out.println("Response body:\n" + response.body());

        return response.body();
    }


    @GetMapping("/getSecret")
    public String getSecret(String key) {

        SecretClient client = new SecretClientBuilder()
                .vaultUrl("https://m01keyvault.vault.azure.net/")
                .credential(new DefaultAzureCredentialBuilder().workloadIdentityClientId("c5a48682-dbbe-482e-8064-577cfda906ec").build())
                .buildClient();

        String secretValue = client.getSecret(key).getValue();
        System.out.println("Secret value: " + secretValue);
        return secretValue;
    }

    @GetMapping("/setSecret")
    public String setSecret(String key, String secretValue) {

        SecretClient client = new SecretClientBuilder()
                .vaultUrl("https://m01keyvault.vault.azure.net/")
                .credential(new DefaultAzureCredentialBuilder().workloadIdentityClientId("c5a48682-dbbe-482e-8064-577cfda906ec").build())
                .buildClient();

        client.setSecret(key, secretValue);
        return "ok";
    }

}
