package com.backend.tl1system_fwf_logistics_spring.app.customer.model;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManagerSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerUpdateDto(

        // General Info
        @NotNull
        UUID customerId,
        @NotBlank
        String customerName,
        @NotNull
        UUID branchId,
        UUID parentCustomerId,
        @NotNull
        UUID companyCustomerTypeId,
        UUID companyCustomerPlatformId,
        UUID salesmanTeamId,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        String remarkDescription,

        // Contact
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotBlank
        String fullName,
        @NotBlank
        String gender,
        @NotBlank
        String phoneNumber,
        String email,
        @NotBlank
        String address,
        @NotNull
        UUID countryId,
        @NotNull
        UUID provinceId,
        @NotNull
        UUID districtId,
        UUID communeId,
        UUID villageId,
        Double mapLatitude,
        Double mapLongitude,

        // Security
        @NotBlank
        String username,
        @NotBlank
        String password,
        String authPassword,
        Integer forceChangePassword,
        Integer allowChangePassword,
        Integer passwordNeverExpire,
        Integer passwordExpireInSecond,
        String verifyEmail,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime verifyEmailAt,
        String verifyPhoneNumber,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime verifyPhoneNumberAt,
        Integer postalCode,
        Integer podAtBranchStatus,
        UUID operationBranchId,
        List<CustomerFileManagerSaveDto> customerFileManagers,
        List<UUID> deletedCustomerFileManagerIds,

        // Payment & Finance
        String companyPaymentMethodId,
        String paymentMethodRemark,
        String codEndorsedAccountNumber,
        String codEndorsedAccountRef,
        String codEndorsedAccountRemark,
        Double codCollectedCommission

        // Attach file
) { }
