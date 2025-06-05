package com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.util;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.util.CommodityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.repository.ShipmentItemRepository;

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
public class ShipmentItemUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentItemRepository shipmentItemRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentItemMapStruct shipmentItemMapStruct;
    private CommodityUtil commodityUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentItemRepository(ShipmentItemRepository shipmentItemRepository) {
        this.shipmentItemRepository = shipmentItemRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentItemMapStruct(ShipmentItemMapStruct shipmentItemMapStruct) {
        this.shipmentItemMapStruct = shipmentItemMapStruct;
    }
    @Autowired
    public void setCommodityUtil(CommodityUtil commodityUtil) {
        this.commodityUtil = commodityUtil;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentItemFilterDto filterDto){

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


    public Map<String, Object> getSelectionByShipmentItemId(Headers headers, UUID shipmentItemId, Boolean isCheckedExist) {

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
    public List<Map<String, Object>> getListByShipmentContainerId(Headers headers, UUID shipmentContainerId) {

        SQL sql = new SQL();

        sql.FROM("shipment_item as sht");

        sql.WHERE("sht.shipment_container_id = " + appUtil.uuidToStringWithQuote(shipmentContainerId));

        sql.AND();
        sql.WHERE("sht.enable_status = 1", "sht.deleted_status = 0");

        sql.SELECT("sht.shipment_item_id");
        sql.SELECT("sht.commodity_id");
        sql.SELECT("sht.commodity_remark");
        sql.SELECT("sht.hs_code");
        sql.SELECT("sht.package_amount");
        sql.SELECT("sht.piece_amount");
        sql.SELECT("sht.dimension_length");
        sql.SELECT("sht.dimension_width");
        sql.SELECT("sht.dimension_height");
        sql.SELECT("sht.dimension_volume");
        sql.SELECT("sht.volume_cbm");
        sql.SELECT("sht.weight_value");
        sql.SELECT("sht.cbm_value");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shipmentItemId", appUtil.hasColumn(rs, "shipment_item_id"));
            objMap.put("commodity", commodityUtil.getSelectionByCommodityId(headers, (UUID) appUtil.hasColumn(rs, "commodity_id"), false));
            objMap.put("commodityRemark", appUtil.hasColumn(rs, "commodity_remark"));
            objMap.put("hsCode", appUtil.hasColumn(rs, "hs_code"));
            objMap.put("packageAmount", appUtil.hasColumn(rs, "package_amount"));
            objMap.put("pieceAmount", appUtil.hasColumn(rs, "piece_amount"));

            objMap.put("dimensionLength", appUtil.hasColumn(rs, "dimension_length"));
            objMap.put("dimensionWidth", appUtil.hasColumn(rs, "dimension_width"));
            objMap.put("dimensionHeight", appUtil.hasColumn(rs, "dimension_height"));
            objMap.put("dimensionVolume", appUtil.hasColumn(rs, "dimension_volume"));
            objMap.put("volumeCbm", appUtil.hasColumn(rs, "volume_cbm"));

            objMap.put("weightValue", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "weight_value"), 3));
            objMap.put("cbmValue", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "cbm_value"), 3));
            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public ShipmentItem shipmentCreateDtoToShipment(ShipmentItemCreateDto createDto){

        return shipmentItemMapStruct.shipmentCreateDtoToShipment(createDto);
    }

    public ShipmentItem shipmentUpdateDtoToShipment(ShipmentItemUpdateDto updateDto){

        return shipmentItemMapStruct.shipmentUpdateDtoToShipment(updateDto);
    }

    public void createValidation(Headers headers, ShipmentItemCreateDto shipmentCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentItemUpdateDto shipmentUpdateDto){
        //LOGIC HERE
    }
    public ShipmentItem data(Headers headers, ShipmentItem shipmentItem, Integer updateStatus){

        ShipmentItem data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


