package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model.CompanySystemModuleFilterDto;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.service.CompanySystemModuleService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.util.CompanySystemModuleUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class CompanySystemModuleController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanySystemModuleUtil companySystemModuleUtil;
    private final CompanySystemModuleService companySystemModuleService;


    @PostMapping("/v1/company-system-module/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                                          @RequestParam(required = false) Integer pageSize,
                                                          @RequestBody CompanySystemModuleFilterDto filterDto,
                                                          HttpServletRequest request) {

//      <<<<<< HEADERS >>>>>>
        Headers headers = headerUtil.initHeader(request);

        CompanySystemModuleFilterDto defaultFilter = CompanySystemModuleFilterDto.builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .excludeCompanySystemModuleIds(filterDto.excludeCompanySystemModuleIds())
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .build();

//      <<<<<< DATA GENERATE >>>>>>
        Map<String, Object> filter = companySystemModuleUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companySystemModuleUtil.generateListingFields(headers, defaultFilter.requestFields(), defaultFilter.sorting());
        List<Map<String, String>> sorting = companySystemModuleUtil.generateListingSorting(defaultFilter.sorting());

//      <<<<<< DATA_EXECUTE >>>>>>
        Map<String, Object> companySystemModules = companySystemModuleService.getCompanySystemModuleList(headers, filter, fields, sorting);

//      <<<<<< DATA_RESPONSE >>>>>>
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "LISTING_INFORMATION"))
                .error(null)
                .payload(companySystemModules)
                .build();
    }
    @PostMapping("/v1/company-system-module/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                                 @RequestParam(required = false) Integer pageSize,
                                                 @RequestBody CompanySystemModuleFilterDto filterDto,
                                                 HttpServletRequest request) {

//      <<<<<< HEADERS >>>>>>
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

//      <<<<<< LOGICAL_VALIDATION >>>>>>

//      <<<<<< DATA GENERATE >>>>>>
        Map<String, Object> filter = companySystemModuleUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companySystemModuleUtil.generateListingFields(headers, requestFields, sorts);
        List<Map<String, String>> sorting = companySystemModuleUtil.generateListingSorting(sorts);

//      <<<<<< DATA_EXECUTE >>>>>>
        Map<String, Object> companySystemModules = companySystemModuleService.getCompanySystemModuleList(headers, filter, fields, sorting);

//      <<<<<< DATA_RESPONSE >>>>>>
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "LISTING_INFORMATION"))
                .error(null)
                .payload(companySystemModules)
                .build();
    }

}
