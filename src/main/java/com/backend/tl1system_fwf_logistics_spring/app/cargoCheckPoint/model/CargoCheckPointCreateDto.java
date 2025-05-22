package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CargoCheckPointCreateDto(
        @NotNull
        UUID cargoId,
        UUID siteId,
        @NotNull
        UUID checkPointId,
        @NotNull
        UUID checkPointBy,
        @NotBlank
        String contactPerson,
        @NotBlank
        String contactPhone,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime checkPointAt,
        String remarkDescription
) {}
