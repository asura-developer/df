package com.backend.tl1system_fwf_logistics_spring.app.country.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "country")
public class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID countryId;
    private String referenceId;
    private String referenceCode;
    //    private String referenceValue;
    private String countryCode;
    private String countryShortCode;
    private String countryTitle;
    private String countryTitleNative;
    private String countryTitleGoogle;
    private Integer visibleStatus;
    private Integer enableStatus;
    private Integer deletedStatus;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserAuth createdBy;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;
    private LocalDateTime updatedAt;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;
}
