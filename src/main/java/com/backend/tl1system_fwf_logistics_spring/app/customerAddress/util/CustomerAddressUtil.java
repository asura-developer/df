package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.util;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository.CustomerAddressRepository;

import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class CustomerAddressUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CustomerAddressRepository customerAddressRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CustomerAddressMapStruct customerAddressMapStruct;
    private  CountryUtil countryUtil;
    private  ProvinceUtil provinceUtil;
    private  DistrictUtil districtUtil;
    private  CommuneUtil communeUtil;

    public CustomerAddressUtil(CustomerAddressMapStruct customerAddressMapStruct) {
        this.customerAddressMapStruct = customerAddressMapStruct;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCustomerAddressRepository(CustomerAddressRepository customerAddressRepository) {
        this.customerAddressRepository = customerAddressRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCountryUtil(CountryUtil countryUtil) {
        this.countryUtil = countryUtil;
    }
    @Autowired
    public void setProvinceUtil(ProvinceUtil provinceUtil) {
        this.provinceUtil = provinceUtil;
    }
    @Autowired
    public void setDistrictUtil(DistrictUtil districtUtil) {
        this.districtUtil = districtUtil;
    }
    @Autowired
    public void setCommuneUtil(CommuneUtil communeUtil) {
        this.communeUtil = communeUtil;
    }


    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cadd.customer_address_id");
        fields.add("cadd.customer_address_code");
        fields.add("cadd.primary_status");
        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerAddressFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("customerIds", filterDto != null && filterDto.customerIds() != null ? filterDto.customerIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if(requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if(sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "":
                        sort.put("field", "");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerAddressId(Headers headers, UUID customerAddressId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer_address as cadd");

        sql.WHERE("cadd.customer_address_id = " + appUtil.uuidToStringWithQuote(customerAddressId));
        sql.WHERE("cadd.deleted_status = 0");

        sql.SELECT("cadd.customer_address_id");
        sql.SELECT("cadd.customer_address_code");
        sql.SELECT("cadd.primary_status");
        sql.SELECT("cadd.country_id");
        sql.SELECT("cadd.province_id");
        sql.SELECT("cadd.district_id");
        sql.SELECT("cadd.commune_id");
        sql.SELECT("cadd.address");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerAddressId", rs.getObject("customer_address_id"));
            objMap.put("customerAddressCode", rs.getObject("customer_address_code"));
            objMap.put("primaryStatus", rs.getObject("primary_status"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("address", rs.getObject("address"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }
    public List<Map<String, Object>> getSelectionByCustomerId(Headers headers, UUID customerId) {

        SQL sql = new SQL();

        sql.FROM("customer_address as cadd");

        sql.WHERE("cadd.customer_id = " + appUtil.uuidToStringWithQuote(customerId));

        sql.AND();
        sql.WHERE("cadd.enable_status = 1", "cadd.deleted_status = 0");

        sql.SELECT("cadd.customer_address_id");
        sql.SELECT("cadd.customer_address_code");
        sql.SELECT("cadd.primary_status");
        sql.SELECT("cadd.country_id");
        sql.SELECT("cadd.province_id");
        sql.SELECT("cadd.district_id");
        sql.SELECT("cadd.commune_id");
        sql.SELECT("cadd.address");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerAddressId", rs.getObject("customer_address_id"));
            objMap.put("customerAddressCode", rs.getObject("customer_address_code"));
            objMap.put("primaryStatus", rs.getObject("primary_status"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("address", rs.getObject("address"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public CustomerAddress customerAddressCreateDtoToCustomerAddress(CustomerAddressCreateDto createDto){

        CustomerAddress customerAddress = customerAddressMapStruct.customerAddressCreateDtoToCustomerAddress(createDto);

        Integer primaryStatus = createDto.primaryStatus() != null ? createDto.primaryStatus() : 0;
        customerAddress.setPrimaryStatus(primaryStatus);

        if (createDto.countryId() == null) {
            customerAddress.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            customerAddress.setProvince(null);
        }

        if (createDto.districtId() == null) {
            customerAddress.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            customerAddress.setCommune(null);
        }
        return customerAddress;
    }

    public CustomerAddress customerAddressUpdateDtoToCustomerAddress(CustomerAddressUpdateDto updateDto){

        return customerAddressMapStruct.customerAddressUpdateDtoToCustomerAddress(updateDto);
    }

    public void createValidation(Headers headers, CustomerAddressCreateDto customerAddressCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CustomerAddressUpdateDto customerAddressUpdateDto){
        //LOGIC HERE
    }
    public CustomerAddress data(Headers headers, CustomerAddress customerAddress, Integer updateStatus){

        CustomerAddress data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


