package com.tetriax.core.domain.item;

import com.tetriax.core.domain.item.dto.CreateItemRequest;
import com.tetriax.core.domain.item.dto.ItemImportResult;
import com.tetriax.core.domain.item.dto.ItemResponse;
import com.tetriax.core.multitenancy.TenantContext;
import com.tetriax.custom.ItemCustomAttributeService;
import com.tetriax.custom.ItemImportOrchestrator;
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
@RequestMapping("/items")
@Tag(name = "Items", description = "Manage items scoped to the current tenant")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService                itemService;
    private final ItemImportOrchestrator     itemImportOrchestrator;
    private final ItemCustomAttributeService customAttributeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Create an item in the current tenant")
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody CreateItemRequest req) {
        ItemResponse created = itemService.create(req);
        if (req.getCustomAttributes() != null && !req.getCustomAttributes().isEmpty()) {
            customAttributeService.replaceAttributes(created.getId(), TenantContext.getTenantId(), req.getCustomAttributes());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(customAttributeService.enrich(created));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "List items in the current tenant")
    public Page<ItemResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return customAttributeService.enrich(itemService.list(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Get item by ID")
    public ItemResponse getById(@PathVariable UUID id) {
        return customAttributeService.enrich(itemService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Update item")
    public ItemResponse update(@PathVariable UUID id, @Valid @RequestBody CreateItemRequest req) {
        itemService.update(id, req);
        customAttributeService.replaceAttributes(id, TenantContext.getTenantId(), req.getCustomAttributes());
        return customAttributeService.enrich(itemService.getById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete item")
    public void delete(@PathVariable UUID id) {
        itemService.softDelete(id);
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Import items from today's CSV files in the integration folder")
    public List<ItemImportResult> importItems() {
        return itemImportOrchestrator.importForCurrentTenant();
    }
}
