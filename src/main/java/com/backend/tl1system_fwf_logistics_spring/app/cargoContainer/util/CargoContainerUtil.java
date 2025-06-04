package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository.CargoContainerRepository;

import com.backend.tl1system_fwf_logistics_spring.app.containerSize.util.ContainerSizeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.util.ShipmentUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class CargoContainerUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoContainerRepository cargoContainerRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoContainerMapStruct cargoContainerMapStruct;
    private ContainerSizeUtil containerSizeUtil;
    private ShipmentUtil shipmentUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoContainerRepository(CargoContainerRepository cargoContainerRepository) {
        this.cargoContainerRepository = cargoContainerRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoContainerMapStruct(CargoContainerMapStruct cargoContainerMapStruct) {
        this.cargoContainerMapStruct = cargoContainerMapStruct;
    }
    @Autowired
    public void setContainerSizeUtil(ContainerSizeUtil containerSizeUtil) {
        this.containerSizeUtil = containerSizeUtil;
    }
    @Autowired
    public void setShipmentUtil(ShipmentUtil shipmentUtil) {
        this.shipmentUtil = shipmentUtil;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoContainerFilterDto filterDto){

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


    public Map<String, Object> getSelectionByCargoContainerId(Headers headers, UUID cargoContainerId, Boolean isCheckedExist) {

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
    public List<Map<String, Object>> getListByCargoId(Headers headers, UUID cargoId) {


        SQL sql = new SQL();

        sql.FROM("cargo_container as ccn");

        sql.WHERE("ccn.cargo_id = " + appUtil.uuidToStringWithQuote(cargoId));

        sql.AND();
        sql.WHERE("ccn.enable_status = 1", "ccn.deleted_status = 0");

        sql.SELECT("ccn.cargo_container_id");
        sql.SELECT("ccn.container_number");
        sql.SELECT("ccn.container_size_id");
        sql.SELECT("ccn.container_seal_number");
        sql.SELECT("ccn.total_package_amount");
        sql.SELECT("ccn.total_piece_amount");
        sql.SELECT("ccn.total_weight");
        sql.SELECT("ccn.total_cbm");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("cargoContainerId", appUtil.hasColumn(rs, "cargo_container_id"));
            objMap.put("containerNumber", appUtil.hasColumn(rs, "container_number"));
            objMap.put("containerSize", containerSizeUtil.getSelectionByContainerSizeId(headers, (UUID) appUtil.hasColumn(rs, "container_size_id"), false));
            objMap.put("containerSealNumber", appUtil.hasColumn(rs, "container_seal_number"));
            objMap.put("totalPackageAmount", appUtil.hasColumn(rs, "total_package_amount"));
            objMap.put("totalPieceAmount", appUtil.hasColumn(rs, "total_piece_amount"));

            objMap.put("totalWeight", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_weight"), 3));
            objMap.put("totalCbm", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_cbm"), 3));

            objMap.put("shipments", shipmentUtil.getListByCargoContainerId(headers, (UUID) appUtil.hasColumn(rs, "cargo_container_id")));

            return objMap;
        };


        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public CargoContainer cargoContainerCreateDtoToCargoContainer(CargoContainerCreateDto createDto){

        return cargoContainerMapStruct.cargoContainerCreateDtoToCargoContainer(createDto);
    }

    public CargoContainer cargoContainerUpdateDtoToCargoContainer(CargoContainerUpdateDto updateDto){

        return cargoContainerMapStruct.cargoContainerUpdateDtoToCargoContainer(updateDto);
    }

    public void createValidation(Headers headers, CargoContainerCreateDto cargoContainerCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoContainerUpdateDto cargoContainerUpdateDto){
        //LOGIC HERE
    }
    public CargoContainer data(Headers headers, CargoContainer cargoContainer, Integer updateStatus){

        CargoContainer data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


