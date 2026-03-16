package com.tetriax.core.domain.customer;

import com.tetriax.core.domain.customer.dto.CreateCustomerRequest;
import com.tetriax.core.domain.customer.dto.CustomerResponse;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    private UUID currentTenantId() {
        UUID id = TenantContext.getTenantId();
        if (id == null) throw new IllegalStateException("No tenant in context");
        return id;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        UUID tenantId = currentTenantId();
        if (customerRepository.existsByTenantIdAndCodeAndDeletedAtIsNull(tenantId, req.getCode())) {
            throw new ConflictException("Customer code already exists in this tenant: " + req.getCode());
        }
        Customer customer = Customer.builder()
                .tenantId(tenantId)
                .code(req.getCode())
                .name(req.getName())
                .address(req.getAddress())
                .contacts(req.getContacts())
                .customerType(req.getCustomerType() != null ? req.getCustomerType() : "b2b")
                .build();
        return toResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(Pageable pageable) {
        return customerRepository.findByTenantIdAndDeletedAtIsNull(currentTenantId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> search(String code, String type, String address, List<UUID> attrFilterIds, boolean hasAttrFilter, Pageable pageable) {
        UUID tenantId = currentTenantId();
        String codeParam    = (code    == null || code.isBlank())    ? null : "%" + code.toLowerCase()    + "%";
        String addressParam = (address == null || address.isBlank()) ? null : "%" + address.toLowerCase() + "%";
        Page<Customer> result;
        if (hasAttrFilter) {
            if (attrFilterIds.isEmpty()) return org.springframework.data.domain.Page.empty(pageable);
            result = customerRepository.searchWithIds(tenantId, codeParam, type, addressParam, attrFilterIds, pageable);
        } else {
            result = customerRepository.search(tenantId, codeParam, type, addressParam, pageable);
        }
        return result.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(UUID id) {
        return customerRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    @Transactional
    public CustomerResponse update(UUID id, CreateCustomerRequest req) {
        Customer customer = customerRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        customer.setName(req.getName());
        customer.setAddress(req.getAddress());
        customer.setContacts(req.getContacts());
        if (req.getCustomerType() != null) customer.setCustomerType(req.getCustomerType());
        return toResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctTypes() {
        return customerRepository.findDistinctTypesByTenantId(currentTenantId());
    }

    @Transactional
    public void softDelete(UUID id) {
        Customer customer = customerRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        customer.setDeletedAt(Instant.now());
        customerRepository.save(customer);
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .tenantId(c.getTenantId())
                .code(c.getCode())
                .name(c.getName())
                .address(c.getAddress())
                .contacts(c.getContacts())
                .customerType(c.getCustomerType())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
