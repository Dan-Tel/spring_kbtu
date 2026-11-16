package com.example.demo.external;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(
        name = "External Todos",
        description = "Resilient outbound HTTP calls"
)
@RestController
@RequestMapping("/api/v1/external-todos")
public class ExternalTodoController {

    private final ExternalTodoService service;

    public ExternalTodoController(ExternalTodoService service) {
        this.service = service;
    }

    @Operation(
            summary = "Fetch an external todo",
            description = "Returns fallback if external service is unavailable"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "External todo or fallback",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExternalTodoResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "External todo not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "External service rejected the request",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ExternalTodoResponse getById(@PathVariable long id) {
        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Todo ID must be positive"
            );
        }

        return service.getById(id);
    }
}