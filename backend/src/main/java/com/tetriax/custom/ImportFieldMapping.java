package com.tetriax.custom;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "import_field_mappings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ImportFieldMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "format_id", nullable = false)
    private ImportFormat format;

    @Column(name = "source_column", nullable = false, length = 100)
    private String sourceColumn;

    @Column(name = "target_field", nullable = false, length = 100)
    private String targetField;
}
