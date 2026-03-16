package com.tetriax.core.domain.location;

import com.tetriax.core.domain.location.dto.CreateLocationRequest;
import com.tetriax.core.domain.location.dto.LocationResponse;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository     locationRepository;
    private final LocationSideRepository sideRepository;

    public Page<LocationResponse> list(UUID siteId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        return locationRepository.findBySiteIdAndTenantIdAndDeletedAtIsNull(siteId, tenantId, pageable)
                .map(this::toResponse);
    }

    public LocationResponse getById(UUID siteId, UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        return toResponse(locationRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId)
                .filter(l -> l.getSiteId().equals(siteId))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id)));
    }

    @Transactional
    public LocationResponse create(UUID siteId, CreateLocationRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        if (locationRepository.existsBySiteIdAndTenantIdAndSideAndLaneAndColAndDeletedAtIsNull(
                siteId, tenantId, req.getSide(), req.getLane(), req.getCol())) {
            throw new ConflictException("Location already exists for side=" + req.getSide()
                    + " lane=" + req.getLane() + " col=" + req.getCol());
        }
        Location loc = locationRepository.save(Location.builder()
                .siteId(siteId).tenantId(tenantId)
                .side(req.getSide()).lane(req.getLane()).col(req.getCol())
                .checkDigit(req.getCheckDigit())
                .build());
        return toResponse(loc);
    }

    @Transactional
    public LocationResponse update(UUID siteId, UUID id, CreateLocationRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        Location loc = locationRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId)
                .filter(l -> l.getSiteId().equals(siteId))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id));
        loc.setSide(req.getSide());
        loc.setLane(req.getLane());
        loc.setCol(req.getCol());
        loc.setCheckDigit(req.getCheckDigit());
        return toResponse(locationRepository.save(loc));
    }

    @Transactional
    public void softDelete(UUID siteId, UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        Location loc = locationRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId)
                .filter(l -> l.getSiteId().equals(siteId))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id));
        loc.setDeletedAt(Instant.now());
        locationRepository.save(loc);
    }

    // ── Sides ────────────────────────────────────────────────────────────────

    public List<String> listSides() {
        UUID tenantId = TenantContext.getTenantId();
        return sideRepository.findByTenantIdAndActiveTrue(tenantId)
                .stream().map(LocationSide::getValue).sorted().collect(Collectors.toList());
    }

    @Transactional
    public String addSide(String value) {
        UUID tenantId = TenantContext.getTenantId();
        String v = value.trim().toLowerCase();
        if (sideRepository.findByTenantIdAndValue(tenantId, v).isPresent()) {
            throw new ConflictException("Side already exists: " + v);
        }
        sideRepository.save(LocationSide.builder().tenantId(tenantId).value(v).build());
        return v;
    }

    private LocationResponse toResponse(Location l) {
        return LocationResponse.builder()
                .id(l.getId()).siteId(l.getSiteId())
                .side(l.getSide()).lane(l.getLane()).col(l.getCol())
                .checkDigit(l.getCheckDigit())
                .createdAt(l.getCreatedAt()).updatedAt(l.getUpdatedAt())
                .build();
    }
}
