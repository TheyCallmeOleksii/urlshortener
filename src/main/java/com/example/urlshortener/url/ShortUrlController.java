package com.example.urlshortener.url;

import com.example.urlshortener.common.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
@Tag(name = "Short URLs", description = "Manage your short URLs")
@ApiResponse(responseCode = "401", description = "Authentication is required",
        content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
public class ShortUrlController {

    private final ShortUrlService shortUrlService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a short URL",
            description = "If expiresAt is omitted, the link expires in 30 days")
    @ApiResponse(responseCode = "201", description = "Short URL created", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "Could not generate a unique code",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ShortUrlResponse create(@Valid @RequestBody CreateShortUrlRequest request, Principal principal) {
        return shortUrlService.create(request, principal.getName());
    }

    @GetMapping
    @Operation(summary = "Get all your short URLs", description = "Newest first, up to 100 per page")
    @ApiResponse(responseCode = "200", description = "Page of short URLs", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PagedModel<ShortUrlResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Principal principal
    ) {
        return new PagedModel<>(shortUrlService.getAll(principal.getName(), page, size));
    }

    @GetMapping("/active")
    @Operation(summary = "Get your active short URLs", description = "Newest first, up to 100 per page")
    @ApiResponse(responseCode = "200", description = "Page of active short URLs", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PagedModel<ShortUrlResponse> getActive(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Principal principal
    ) {
        return new PagedModel<>(shortUrlService.getActive(principal.getName(), page, size));
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Get one short URL with statistics")
    @ApiResponse(responseCode = "200", description = "Short URL found", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Short URL not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ShortUrlResponse getOne(@PathVariable String shortCode, Principal principal) {
        return shortUrlService.getOne(shortCode, principal.getName());
    }

    @PutMapping("/{shortCode}")
    @Operation(summary = "Update a short URL",
            description = "If expiresAt is omitted, the current expiration date is kept")
    @ApiResponse(responseCode = "200", description = "Short URL updated", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Short URL not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ShortUrlResponse update(
            @PathVariable String shortCode,
            @Valid @RequestBody UpdateShortUrlRequest request,
            Principal principal
    ) {
        return shortUrlService.update(shortCode, request, principal.getName());
    }

    @DeleteMapping("/{shortCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a short URL")
    @ApiResponse(responseCode = "204", description = "Short URL deleted")
    @ApiResponse(responseCode = "404", description = "Short URL not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public void delete(@PathVariable String shortCode, Principal principal) {
        shortUrlService.delete(shortCode, principal.getName());
    }
}