package com.example.demo.external;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ExternalTodoClient {

    private final RestClient restClient;

    public ExternalTodoClient(
            @Qualifier("externalTodoRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public ExternalTodoPayload getById(long id) {
        return restClient.get()
                .uri("/todos/{id}", id)
                .retrieve()
                .body(ExternalTodoPayload.class);
    }
}