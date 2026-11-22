package com.example.demo.external;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.function.Supplier;

@Component
public class ExternalTodoClient {
    private static final Logger log =
            LoggerFactory.getLogger(ExternalTodoClient.class);

    private final RestClient restClient;
    private final Retry retry;
    private final CircuitBreaker breaker;

    public ExternalTodoClient(
            @Qualifier("externalTodoRestClient") RestClient restClient
    ) {
        this.restClient = restClient;

        this.retry = Retry.of(
                "externalTodo",
                RetryConfig.custom()
                        .maxAttempts(3)
                        .waitDuration(Duration.ofMillis(200))
                        .retryOnException(
                                ExternalTodoClient::isTransientFailure
                        )
                        .build()
        );

        this.breaker = CircuitBreaker.of(
                "externalTodo",
                CircuitBreakerConfig.custom()
                        .slidingWindowSize(4)
                        .minimumNumberOfCalls(4)
                        .failureRateThreshold(50)
                        .waitDurationInOpenState(
                                Duration.ofSeconds(10)
                        )
                        .recordException(
                                ExternalTodoClient::isTransientFailure
                        )
                        .ignoreExceptions(HttpClientErrorException.class)
                        .build()
        );

        retry.getEventPublisher().onRetry(event ->
                log.warn(
                        "Retrying external todo request: {}",
                        event.getLastThrowable().toString()
                )
        );

        breaker.getEventPublisher().onStateTransition(event ->
                log.warn(
                        "External todo circuit breaker: {}",
                        event.getStateTransition()
                )
        );
    }

    static boolean isTransientFailure(Throwable t) {
        return t instanceof ResourceAccessException
                || t instanceof HttpServerErrorException;
    }

    public ExternalTodoPayload getById(long id) {

        Supplier<ExternalTodoPayload> request =
                () -> restClient.get()
                        .uri("/todos/{id}", id)
                        .retrieve()
                        .body(ExternalTodoPayload.class);

        return Retry.decorateSupplier(
                retry,
                CircuitBreaker.decorateSupplier(
                        breaker,
                        request
                )
        ).get();
    }
}