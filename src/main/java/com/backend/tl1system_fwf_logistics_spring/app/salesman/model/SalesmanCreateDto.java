package com.backend.tl1system_fwf_logistics_spring.app.salesman.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesmanCreateDto(
        @NotNull
        UUID branchId,
        @NotNull
        UUID operationBranchId,
        @NotNull
        UUID salesmanTypeId,
        UUID userAuthId,
        @NotBlank
        String firstName,
        String middleName,
        @NotBlank
        String lastName,
        @NotBlank
        String fullName,
        @NotBlank
        String gender,
        @NotBlank
        String contactPhone,
        @NotBlank
        String username,
        @NotBlank
        String password,
        Integer forceChangePassword,
        Integer allowChangePassword,
        Integer passwordNeverExpire,
        Integer passwordExpireInSecond,
        Integer enableStatus,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime operationActiveAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime operationExpireAt,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) {

}
