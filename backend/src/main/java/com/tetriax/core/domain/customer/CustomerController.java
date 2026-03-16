package com.tetriax.core.domain.customer;

import com.tetriax.core.domain.customer.dto.CreateCustomerRequest;
import com.tetriax.core.domain.customer.dto.CustomerImportResult;
import com.tetriax.core.domain.customer.dto.CustomerResponse;
import com.tetriax.core.multitenancy.TenantContext;
import com.tetriax.custom.CustomerCustomAttributeService;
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
@RequestMapping("/customers")
@Tag(name = "Customers", description = "Manage customers scoped to the current tenant")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService                customerService;
    private final CustomerImportService          customerImportService;
    private final CustomerCustomAttributeService customAttributeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Create a customer in the current tenant")
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest req) {
        CustomerResponse created = customerService.create(req);
        if (req.getCustomAttributes() != null && !req.getCustomAttributes().isEmpty()) {
            customAttributeService.replaceAttributes(created.getId(), TenantContext.getTenantId(), req.getCustomAttributes());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(customAttributeService.enrich(created));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "List / search customers in the current tenant")
    public Page<CustomerResponse> list(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String attrKey,
            @RequestParam(required = false) String attrValue,
            @PageableDefault(size = 20) Pageable pageable) {

        boolean hasSearch = (code    != null && !code.isBlank())
                         || type    != null
                         || (address != null && !address.isBlank())
                         || (attrKey != null && !attrKey.isBlank());
        if (!hasSearch) {
            return customAttributeService.enrich(customerService.list(pageable));
        }
        List<UUID> attrIds = java.util.Collections.emptyList();
        boolean hasAttr = attrKey != null && !attrKey.isBlank();
        if (hasAttr) {
            attrIds = customAttributeService.findCustomerIdsByAttribute(attrKey, attrValue);
        }
        return customAttributeService.enrich(customerService.search(code, type, address, attrIds, hasAttr, pageable));
    }

    @GetMapping("/attribute-keys")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Get distinct custom attribute keys for the current tenant")
    public List<String> getAttributeKeys() {
        return customAttributeService.getAttributeKeysForCurrentTenant();
    }

    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Get distinct customer types for the current tenant")
    public List<String> getTypes() {
        return customerService.getDistinctTypes();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Get customer by ID")
    public CustomerResponse getById(@PathVariable UUID id) {
        return customAttributeService.enrich(customerService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Update customer")
    public CustomerResponse update(@PathVariable UUID id, @Valid @RequestBody CreateCustomerRequest req) {
        customerService.update(id, req);
        customAttributeService.replaceAttributes(id, TenantContext.getTenantId(), req.getCustomAttributes());
        return customAttributeService.enrich(customerService.getById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete customer")
    public void delete(@PathVariable UUID id) {
        customerService.softDelete(id);
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN_TENANT')")
    @Operation(summary = "Import customers from today's CSV files in the integration folder")
    public List<CustomerImportResult> importCustomers() {
        return customerImportService.importForCurrentTenant();
    }
}
