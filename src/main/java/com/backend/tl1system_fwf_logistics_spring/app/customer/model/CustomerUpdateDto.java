package com.backend.tl1system_fwf_logistics_spring.app.customer.model;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddressCreateDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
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
        @NotBlank
        String fullName,
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotBlank
        String gender,
        @NotBlank
        String phoneNumber,
        String email,
        @NotBlank
        String address,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        String remarkDescription,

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

        // Contact & Address
        @NotNull
        String contactPerson,
        @NotNull
        String contactPhone,
        String contactEmail,
        @NotNull
        UUID countryId,
        @NotNull
        UUID provinceId,
        @NotNull
        UUID districtId,
        UUID communeId,
        @NotBlank
        String contactAddress,
        Double mapLatitude,
        Double mapLongitude,
        Integer postalCode,
        Integer podAtBranchStatus,
        UUID operationBranchId,

        // Address
        List<CustomerAddressCreateDto> customerAddresses,
        List<UUID> deletedCustomerAddressIds,

        // Payment & Finance
        @NotNull
        String companyPaymentMethodId,
        String paymentMethodRemark,
        String codEndorsedAccountNumber,
        String codEndorsedAccountRef,
        String codEndorsedAccountRemark,
        Double codCollectedCommission,

        // Customer Personality
        String nationalIdImageId,
        String nationalIdNumber,
        @JsonFormat(pattern="yyyy-MM-dd")
        LocalDate nationalIdExpireDate,
        String passportImageId,
        String passportNumber,
        @JsonFormat(pattern="yyyy-MM-dd")
        LocalDate passportExpireDate
) { }
