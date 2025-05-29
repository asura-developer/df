package com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.util;

import com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.repository.InvoiceStatementTypeRepository;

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
public class InvoiceStatementTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private InvoiceStatementTypeRepository invoiceStatementTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private InvoiceStatementTypeMapStruct invoiceStatementTypeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setInvoiceStatementTypeRepository(InvoiceStatementTypeRepository invoiceStatementTypeRepository) {
        this.invoiceStatementTypeRepository = invoiceStatementTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setInvoiceStatementTypeMapStruct(InvoiceStatementTypeMapStruct invoiceStatementTypeMapStruct) {
        this.invoiceStatementTypeMapStruct = invoiceStatementTypeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ist.invoice_statement_type_id");
        fields.add("ist.invoice_statement_type_code");
        fields.add("COALESCE(istt.invoice_statement_type_title, ist.invoice_statement_type_title) as invoice_statement_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, InvoiceStatementTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("invoiceStatementTypeCodes", filterDto != null && filterDto.invoiceStatementTypeCodes() != null ? filterDto.invoiceStatementTypeCodes() : new ArrayList<>());
        filter.put("invoiceStatementTypeTitle", filterDto != null ? filterDto.invoiceStatementTypeTitle() : null);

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
                                    "       when ist.active_at <= now() and (ist.expire_at > now() or ist.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ist.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ist.created_by) as ist_created_by");
                            fields.add("(istcrb.username) as ist_created_by_username");
                            fields.add("(istcrb.full_name) as ist_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ist_created_at");
                            } else {
                                fields.add("(ist.created_at) as ist_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ist.created_by) as ist_created_by");
                            fields.add("(istcrb.username) as ist_created_by_username");
                            fields.add("(istcrb.full_name) as ist_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ist_created_at");
                            } else {
                                fields.add("(ist.created_at) as ist_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ist.updated_by) as ist_updated_by");
                            fields.add("(istupb.username) as ist_updated_by_username");
                            fields.add("(istupb.full_name) as ist_updated_by_full_name");
                            fields.add("(ist.updated_at) as ist_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ist.updated_by) as ist_updated_by");
                            fields.add("(istupb.username) as ist_updated_by_username");
                            fields.add("(istupb.full_name) as ist_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ist.updated_at) as ist_updated_at");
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

                    case "invoiceStatementTypeCode":
                        sort.put("field", "ist.invoice_statement_type_code");
                        sortFields.add(sort);
                        break;

                    case "invoiceStatementTypeTitle":
                        sort.put("field", "invoice_statement_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ist.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ist.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ist.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ist.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByInvoiceStatementTypeId(Headers headers, UUID invoiceStatementTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("invoice_statement_type as ist");

        sql.WHERE("ist.invoice_statement_type_id = " + appUtil.uuidToStringWithQuote(invoiceStatementTypeId));

        sql.SELECT("ist.invoice_statement_type_id");
        sql.SELECT("ist.invoice_statement_type_code");
        sql.SELECT("COALESCE(istt.invoice_statement_type_title, ist.invoice_statement_type_title) as invoice_statement_type_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("invoiceStatementTypeId", appUtil.hasColumn(rs, "invoice_statement_type_id"));
            objMap.put("invoiceStatementTypeCode", appUtil.hasColumn(rs, "invoice_statement_type_code"));
            objMap.put("invoiceStatementTypeTitle", appUtil.hasColumn(rs, "invoice_statement_type_title_lang"));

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

    public InvoiceStatementType invoiceStatementTypeCreateDtoToInvoiceStatementType(InvoiceStatementTypeCreateDto createDto){

        return invoiceStatementTypeMapStruct.invoiceStatementTypeCreateDtoToInvoiceStatementType(createDto);
    }

    public InvoiceStatementType invoiceStatementTypeUpdateDtoToInvoiceStatementType(InvoiceStatementTypeUpdateDto updateDto){

        return invoiceStatementTypeMapStruct.invoiceStatementTypeUpdateDtoToInvoiceStatementType(updateDto);
    }

    public void createValidation(Headers headers, InvoiceStatementTypeCreateDto invoiceStatementTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, InvoiceStatementTypeUpdateDto invoiceStatementTypeUpdateDto){
        //LOGIC HERE
    }
    public InvoiceStatementType data(Headers headers, InvoiceStatementType invoiceStatementType, Integer updateStatus){

        InvoiceStatementType data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


