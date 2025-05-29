package com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.repository.CargoInvoiceStatementRepository;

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
public class CargoInvoiceStatementUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoInvoiceStatementRepository cargoInvoiceStatementRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoInvoiceStatementMapStruct cargoInvoiceStatementMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoInvoiceStatementRepository(CargoInvoiceStatementRepository cargoInvoiceStatementRepository) {
        this.cargoInvoiceStatementRepository = cargoInvoiceStatementRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoInvoiceStatementMapStruct(CargoInvoiceStatementMapStruct cargoInvoiceStatementMapStruct) {
        this.cargoInvoiceStatementMapStruct = cargoInvoiceStatementMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cis.cargo_invoice_statement_id");
        fields.add("cis.invoice_statement_title");
        fields.add("cis.tax_rate");
        fields.add("cis.tax_amount");
        fields.add("cis.tax_amount_usd");
        fields.add("cis.quantity");
        fields.add("cis.amount");
        fields.add("cis.amount_usd");
        fields.add("cis.total_amount");
        fields.add("cis.total_amount_usd");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoInvoiceStatementFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("cargoIds", filterDto != null && filterDto.cargoIds() != null ? filterDto.cargoIds() : new ArrayList<>());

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

                        case "currency":
                            fields.add("ccy.currency_id");
                            fields.add("ccy.currency_code");
                            fields.add("ccy.currency_symbol");
                            fields.add("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");
                            break;

                        case "invoiceStatementType":
                            fields.add("ist.invoice_statement_type_id");
                            fields.add("ist.invoice_statement_type_code");
                            fields.add("COALESCE(istt.invoice_statement_type_title, ist.invoice_statement_type_title) as invoice_statement_type_title_lang");
                            break;

                        case "companyPaymentMethod":
                            fields.add("cpm.company_payment_method_id");
                            fields.add("spm.system_payment_method_code");
                            fields.add("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");
                            break;

                        case "createdInfo":
                            fields.add("(cis.created_by) as cis_created_by");
                            fields.add("(ciscrb.username) as cis_created_by_username");
                            fields.add("(ciscrb.full_name) as cis_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cis_created_at");
                            }
                            else {
                                fields.add("(cis.created_at) as cis_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cis.created_by) as cis_created_by");
                            fields.add("(ciscrb.username) as cis_created_by_username");
                            fields.add("(ciscrb.full_name) as cis_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cis_created_at");
                            }
                            else {
                                fields.add("(cis.created_at) as cis_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cis.updated_by) as cis_updated_by");
                            fields.add("(cisupb.username) as cis_updated_by_username");
                            fields.add("(cisupb.full_name) as cis_updated_by_full_name");
                            fields.add("(cis.updated_at) as cis_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cis.updated_by) as cis_updated_by");
                            fields.add("(cisupb.username) as cis_updated_by_username");
                            fields.add("(cisupb.full_name) as cis_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cis.updated_at) as cis_updated_at");
                            break;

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

                    case "createdBy":
                        sort.put("field", "cis.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cis.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cis.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cis.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCargoInvoiceStatementId(Headers headers, UUID cargoInvoiceStatementId, Boolean isCheckedExist) {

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

    public CargoInvoiceStatement cargoInvoiceStatementCreateDtoToCargoInvoiceStatement(CargoInvoiceStatementCreateDto createDto){

        return cargoInvoiceStatementMapStruct.cargoInvoiceStatementCreateDtoToCargoInvoiceStatement(createDto);
    }

    public CargoInvoiceStatement cargoInvoiceStatementUpdateDtoToCargoInvoiceStatement(CargoInvoiceStatementUpdateDto updateDto){

        return cargoInvoiceStatementMapStruct.cargoInvoiceStatementUpdateDtoToCargoInvoiceStatement(updateDto);
    }

    public void createValidation(Headers headers, CargoInvoiceStatementCreateDto cargoInvoiceStatementCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoInvoiceStatementUpdateDto cargoInvoiceStatementUpdateDto){
        //LOGIC HERE
    }
    public CargoInvoiceStatement data(Headers headers, CargoInvoiceStatement cargoInvoiceStatement, Integer updateStatus){

        CargoInvoiceStatement data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


