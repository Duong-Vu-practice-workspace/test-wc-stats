package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {
    @Id
    private Long id;
    private String name;
    @Column(name = "short_name")
    private String shortName;
    @Column(name = "country_code")
    private String countryCode;
    @Column(name = "page_url")
    private String pageUrl;
    @Column(name = "logo_url")
    private String logoUrl;
    private Instant updatedAt = Instant.now();
}
