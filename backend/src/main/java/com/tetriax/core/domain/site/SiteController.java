package com.tetriax.core.domain.site;

import com.tetriax.core.domain.site.dto.CreateSiteRequest;
import com.tetriax.core.domain.site.dto.SiteResponse;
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

import java.util.UUID;

@RestController
@RequestMapping("/sites")
@Tag(name = "Sites", description = "Manage sites scoped to the current tenant")
@RequiredArgsConstructor
public class SiteController {

    private final SiteService siteService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Create a site in the current tenant")
    public ResponseEntity<SiteResponse> create(@Valid @RequestBody CreateSiteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(siteService.create(req));
    }

    @GetMapping
    @Operation(summary = "List sites in the current tenant")
    public Page<SiteResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return siteService.list(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get site by ID")
    public SiteResponse getById(@PathVariable UUID id) {
        return siteService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Update site")
    public SiteResponse update(@PathVariable UUID id, @Valid @RequestBody CreateSiteRequest req) {
        return siteService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete site")
    public void delete(@PathVariable UUID id) {
        siteService.softDelete(id);
    }
}
