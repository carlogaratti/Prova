package com.tetriax.custom;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ItemCustomAttributeRepository extends JpaRepository<ItemCustomAttribute, UUID> {
    List<ItemCustomAttribute> findByItemId(UUID itemId);
    List<ItemCustomAttribute> findByItemIdIn(List<UUID> itemIds);
    void deleteByItemIdAndAttributeKey(UUID itemId, String attributeKey);
}
