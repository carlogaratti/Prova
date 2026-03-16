package com.tetriax.core.domain.location;

import com.tetriax.core.domain.location.dto.CreateLocationRequest;
import com.tetriax.core.domain.location.dto.LocationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sites/{siteId}/locations")
@Tag(name = "Locations", description = "Manage locations within a site")
@PreAuthorize("hasRole('ADMIN_TENANT')")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    @Operation(summary = "List locations for a site")
    public Page<LocationResponse> list(@PathVariable UUID siteId,
                                       @PageableDefault(size = 50) Pageable pageable) {
        return locationService.list(siteId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get location by ID")
    public LocationResponse getById(@PathVariable UUID siteId, @PathVariable UUID id) {
        return locationService.getById(siteId, id);
    }

    @PostMapping
    @Operation(summary = "Create a location")
    public ResponseEntity<LocationResponse> create(@PathVariable UUID siteId,
                                                    @Valid @RequestBody CreateLocationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.create(siteId, req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a location")
    public LocationResponse update(@PathVariable UUID siteId, @PathVariable UUID id,
                                   @Valid @RequestBody CreateLocationRequest req) {
        return locationService.update(siteId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a location")
    public void delete(@PathVariable UUID siteId, @PathVariable UUID id) {
        locationService.softDelete(siteId, id);
    }

    // ── Sides ────────────────────────────────────────────────────────────────

    @GetMapping("/sides")
    @Operation(summary = "List available side values for the current tenant")
    public List<String> listSides(@PathVariable UUID siteId) {
        return locationService.listSides();
    }

    @PostMapping("/sides")
    @Operation(summary = "Add a new side value for the current tenant")
    public ResponseEntity<String> addSide(@PathVariable UUID siteId, @RequestBody String value) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.addSide(value));
    }
}
