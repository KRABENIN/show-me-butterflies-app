package org.mobutterfly.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a butterfly family.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@Entity
@Table(name = "butterfly_families")
public class ButterflyFamily {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Integer id;

    @Column(name = "family_name", nullable = false, unique = true, length = 100)
    private String familyName;

    @Column(name = "common_name", length = 100)
    private String commonName;

    @Column(name = "description")
    private String description;
}