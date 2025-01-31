package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.util;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.repository.ShipmentInvoiceStatementTypeRepository;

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
public class ShipmentInvoiceStatementTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentInvoiceStatementTypeRepository shipmentInvoiceStatementTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentInvoiceStatementTypeMapStruct shipmentInvoiceStatementTypeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentInvoiceStatementTypeRepository(ShipmentInvoiceStatementTypeRepository shipmentInvoiceStatementTypeRepository) {
        this.shipmentInvoiceStatementTypeRepository = shipmentInvoiceStatementTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentInvoiceStatementTypeMapStruct(ShipmentInvoiceStatementTypeMapStruct shipmentInvoiceStatementTypeMapStruct) {
        this.shipmentInvoiceStatementTypeMapStruct = shipmentInvoiceStatementTypeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("sist.shipment_invoice_statement_type_id");
        fields.add("sist.shipment_invoice_statement_type_code");
        fields.add("COALESCE(sistt.shipment_invoice_statement_type_title, sist.shipment_invoice_statement_type_title) as shipment_invoice_statement_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentInvoiceStatementTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("shipmentInvoiceStatementTypeCodes", filterDto != null && filterDto.shipmentInvoiceStatementTypeCodes() != null ? filterDto.shipmentInvoiceStatementTypeCodes() : new ArrayList<>());
        filter.put("shipmentInvoiceStatementTypeTitle", filterDto != null ? filterDto.shipmentInvoiceStatementTypeTitle() : null);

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when sist.active_at <= now() and (sist.expire_at > now() or sist.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("sist.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(sist.created_by) as sist_created_by");
                            fields.add("(sistcrb.username) as sist_created_by_username");
                            fields.add("(sistcrb.full_name) as sist_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sist_created_at");
                            }
                            else {
                                fields.add("(sist.created_at) as sist_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(sist.created_by) as sist_created_by");
                            fields.add("(sistcrb.username) as sist_created_by_username");
                            fields.add("(sistcrb.full_name) as sist_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmt_created_at");
                            }
                            else {
                                fields.add("(sist.created_at) as sist_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(sist.updated_by) as sist_updated_by");
                            fields.add("(sistupb.username) as sist_updated_by_username");
                            fields.add("(sistupb.full_name) as sist_updated_by_full_name");
                            fields.add("(sist.updated_at) as sist_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(sist.updated_by) as sist_updated_by");
                            fields.add("(sistupb.username) as sist_updated_by_username");
                            fields.add("(sistupb.full_name) as sist_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(sist.updated_at) as sist_updated_at");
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

                    case "shipmentInvoiceStatementTypeTitle":
                        sort.put("field", "shipment_invoice_statement_type_title_lang");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShipmentInvoiceStatementTypeId(Headers headers, UUID shipmentInvoiceStatementTypeId, Boolean isCheckedExist) {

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

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public ShipmentInvoiceStatementType shipmentInvoiceStatementTypeCreateDtoToShipmentInvoiceStatementType(ShipmentInvoiceStatementTypeCreateDto createDto){

        return shipmentInvoiceStatementTypeMapStruct.shipmentInvoiceStatementTypeCreateDtoToShipmentInvoiceStatementType(createDto);
    }

    public ShipmentInvoiceStatementType shipmentInvoiceStatementTypeUpdateDtoToShipmentInvoiceStatementType(ShipmentInvoiceStatementTypeUpdateDto updateDto){

        return shipmentInvoiceStatementTypeMapStruct.shipmentInvoiceStatementTypeUpdateDtoToShipmentInvoiceStatementType(updateDto);
    }

    public void createValidation(Headers headers, ShipmentInvoiceStatementTypeCreateDto shipmentInvoiceStatementTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentInvoiceStatementTypeUpdateDto shipmentInvoiceStatementTypeUpdateDto){
        //LOGIC HERE
    }
    public ShipmentInvoiceStatementType data(Headers headers, ShipmentInvoiceStatementType shipmentInvoiceStatementType, Integer updateStatus){

        ShipmentInvoiceStatementType data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


