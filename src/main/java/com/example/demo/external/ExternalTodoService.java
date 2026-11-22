package com.example.demo.external;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ExternalTodoService {
    private final ExternalTodoClient client;

    public ExternalTodoService(ExternalTodoClient client) {
        this.client = client;
    }

    public ExternalTodoResponse getById(long id) {
        try {
            ExternalTodoPayload todo = client.getById(id);

            if (todo == null) {
                return ExternalTodoResponse.unavailable(id);
            }

            return ExternalTodoResponse.from(todo);

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "External todo not found",
                    e
            );

        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "External service rejected the request",
                    e
            );

        } catch (RestClientException | CallNotPermittedException e) {
            return ExternalTodoResponse.unavailable(id);
        }
    }
}