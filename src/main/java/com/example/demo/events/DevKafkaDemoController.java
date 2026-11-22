package com.example.demo.events;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@Profile("dev")
@Tag(
        name = "Local SIS 3 demo",
        description = "Enabled only with the dev profile"
)
@RequestMapping("/api/v1/demo")
public class DevKafkaDemoController {
    private final TodoEventsProducer producer;

    public DevKafkaDemoController(
            TodoEventsProducer producer
    ) {
        this.producer = producer;
    }

    @Operation(
            summary = "Publish an invalid event to demonstrate retries and DLT"
    )
    @PostMapping("/poison-event")
    public ResponseEntity<PoisonEventResponse> poisonEvent() {

        TodoCreated invalid = new TodoCreated(
                UUID.randomUUID(),
                1L,
                "",
                Instant.now()
        );

        producer.publish(invalid).join();

        return ResponseEntity.accepted().body(
                new PoisonEventResponse(
                        invalid.eventId(),
                        TodoEventsProducer.TOPIC + ".DLT"
                )
        );
    }

    public record PoisonEventResponse(
            UUID eventId,
            String expectedDeadLetterTopic
    ) {}
}