package com.example.demo.external;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ExternalTodoServiceTest {

    private HttpServer server;
    private ExecutorService executor;

    private final AtomicInteger statusCode = new AtomicInteger(200);
    private volatile long delayMillis;
    private boolean stopped;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0
        );

        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.createContext("/todos", this::respond);
        server.start();
    }

    @AfterEach
    void stopServer() {
        if (!stopped) {
            server.stop(0);
        }

        executor.shutdownNow();
    }

    private void respond(HttpExchange exchange) throws IOException {
        try {
            if (delayMillis > 0) {
                Thread.sleep(delayMillis);
            }

            int status = statusCode.get();

            byte[] body = (status == 200
                    ? "{\"userId\":1,\"id\":7,\"title\":\"External test todo\",\"completed\":false}"
                    : "{}").getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders()
                    .add("Content-Type", "application/json");

            exchange.sendResponseHeaders(status, body.length);

            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } catch (IOException ignored) {
            // Connection may close after timeout.
        } finally {
            exchange.close();
        }
    }

    private ExternalTodoService service(Duration readTimeout) {
        var properties = new ExternalTodoProperties(
                "http://127.0.0.1:" + server.getAddress().getPort(),
                Duration.ofMillis(200),
                readTimeout
        );

        RestClient restClient = new ExternalTodoConfig()
                .externalTodoRestClient(RestClient.builder(), properties);

        return new ExternalTodoService(
                new ExternalTodoClient(restClient)
        );
    }

    @Test
    void fetchesExternalTodoOnSuccess() {
        ExternalTodoResponse result = service(
                Duration.ofSeconds(1)
        ).getById(7);

        assertTrue(result.available());
        assertEquals(7L, result.id());
        assertEquals("External test todo", result.title());
        assertEquals(false, result.completed());
        assertNull(result.message());
    }

    @Test
    void returnsFallbackWhenRemoteServiceIsStopped() {
        ExternalTodoService client = service(
                Duration.ofMillis(200)
        );

        server.stop(0);
        stopped = true;

        ExternalTodoResponse result = client.getById(7);

        assertFalse(result.available());
        assertNull(result.title());
        assertNull(result.completed());
        assertNotNull(result.message());
    }

    @Test
    void returnsFallbackOnRemoteServerError() {
        statusCode.set(503);

        ExternalTodoResponse result = service(
                Duration.ofSeconds(1)
        ).getById(7);

        assertFalse(result.available());
        assertNull(result.title());
    }

    @Test
    void mapsNotFoundTo404InsteadOfFallback() {
        statusCode.set(404);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service(Duration.ofSeconds(1)).getById(7)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    @Test
    void returnsFallbackWhenReadTimesOut() {
        delayMillis = 1000;

        ExternalTodoResponse result = service(
                Duration.ofMillis(150)
        ).getById(7);

        assertFalse(result.available());
        assertNull(result.title());
    }
}