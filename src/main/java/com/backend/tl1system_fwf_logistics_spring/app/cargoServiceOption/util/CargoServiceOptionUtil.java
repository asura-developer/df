package com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.repository.CargoServiceOptionRepository;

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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class CargoServiceOptionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoServiceOptionRepository cargoServiceOptionRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoServiceOptionMapStruct cargoServiceOptionMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoServiceOptionRepository(CargoServiceOptionRepository cargoServiceOptionRepository) {
        this.cargoServiceOptionRepository = cargoServiceOptionRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoServiceOptionMapStruct(CargoServiceOptionMapStruct cargoServiceOptionMapStruct) {
        this.cargoServiceOptionMapStruct = cargoServiceOptionMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoServiceOptionFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        String language = appUtil.getLanguage(headers);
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


    public Map<String, Object> getSelectionByCargoServiceOptionId(Headers headers, UUID cargoServiceOptionId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("");

        sql.WHERE("");

        sql.SELECT("");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ID_NOT_FOUND");
            }
        }

        return null;
    }

    public List<Map<String, Object>> getSelectionByCargoServiceId(Headers headers, UUID cargoServiceId) {

        SQL sql = new SQL();

        sql.FROM("cargo_service_option as cso");

        sql.JOIN("shipping_method as shpm on shpm.shipping_method_id = cso.shipping_method_id");
        sql.LEFT_OUTER_JOIN("shipping_method_title as shpmt on shpmt.shipping_method_id = shpm.shipping_method_id and shpmt.lang = '"+ headers.getLanguage() +"' and shpmt.enable_status = 1 and shpmt.deleted_status = 0");

        sql.WHERE("cso.cargo_service_id = " + appUtil.uuidToStringWithQuote(cargoServiceId));

        sql.AND();
        sql.WHERE("cso.enable_status = 1", "cso.deleted_status = 0");

        sql.SELECT("cso.cargo_service_option_id");
        sql.SELECT("shpm.shipping_method_id");
        sql.SELECT("shpm.shipping_method_code");
        sql.SELECT("COALESCE(shpmt.shipping_method_title, shpm.shipping_method_title) as shipping_method_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("cargoServiceOptionId", appUtil.hasColumn(rs, "cargo_service_option_id"));

            Map<String, Object> shippingMethodMap = new LinkedHashMap<>();
            shippingMethodMap.put("shippingMethodId", appUtil.hasColumn(rs, "shipping_method_id"));
            shippingMethodMap.put("shippingMethodCode", appUtil.hasColumn(rs, "shipping_method_code"));
            shippingMethodMap.put("shippingMethodTitle", appUtil.hasColumn(rs, "shipping_method_title_lang"));

            objMap.put("shippingMethod", shippingMethodMap);

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public CargoServiceOption cargoServiceOptionCreateDtoToCargoServiceOption(CargoServiceOptionCreateDto createDto){

        return cargoServiceOptionMapStruct.cargoServiceOptionCreateDtoToCargoServiceOption(createDto);
    }

    public CargoServiceOption cargoServiceOptionUpdateDtoToCargoServiceOption(CargoServiceOptionUpdateDto updateDto){

        return cargoServiceOptionMapStruct.cargoServiceOptionUpdateDtoToCargoServiceOption(updateDto);
    }

    public void createValidation(Headers headers, CargoServiceOptionCreateDto cargoServiceOptionCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoServiceOptionUpdateDto cargoServiceOptionUpdateDto){
        //LOGIC HERE
    }
    public CargoServiceOption data(Headers headers, CargoServiceOption cargoServiceOption, Integer updateStatus){

        CargoServiceOption data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


