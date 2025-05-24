package com.backend.tl1system_fwf_logistics_spring.app.agent.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AgentUpdateDto(
        @NotNull UUID agentId,
        @NotBlank
        String agentCode,
        @NotBlank
        String agentName,
        String contactName,
        String contactPhone,
        String email,
        String faxNumber,
        String fmcNumber,
        String vatNumber,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        UUID villageId,
        String address,
        UUID companyLogoFileId,
        String companyTitle,
        String companySubtitle,
        String description,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
