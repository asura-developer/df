
package com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.util.CargoInvoiceStatementUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.util.CompanyPaymentMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.util.CurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.util.InvoiceStatementTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CargoInvoiceStatementDaoImpl implements CargoInvoiceStatementDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CargoInvoiceStatementUtil cargoInvoiceStatementUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CurrencyUtil currencyUtil;
    private final UserAuthUtil userAuthUtil;
    private final CompanyPaymentMethodUtil companyPaymentMethodUtil;
    private final InvoiceStatementTypeUtil invoiceStatementTypeUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("cargoInvoiceStatementId", appUtil.hasColumn(rs, "cargo_invoice_statement_id"));
            objMap.put("cargoInvoiceStatementTitle", appUtil.hasColumn(rs, "invoice_statement_title"));
            objMap.put("taxRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "tax_rate"), 2));
            objMap.put("taxAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "tax_amount"), 2));
            objMap.put("taxAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "tax_amount_usd"), 2));
            objMap.put("quantity", appUtil.hasColumn(rs, "quantity"));
            objMap.put("amount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2));
            objMap.put("amountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount_usd"), 2));
            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "currency":
                            Map<String, Object> currencyMap = new LinkedHashMap<>();
                            currencyMap.put("currencyId", appUtil.hasColumn(rs, "currency_id"));
                            currencyMap.put("currencyCode", appUtil.hasColumn(rs, "currency_code"));
                            currencyMap.put("currencySymbol", appUtil.hasColumn(rs, "currency_symbol"));
                            currencyMap.put("currencyTitle", appUtil.hasColumn(rs, "currency_title_lang"));
                            objMap.put("currency", (currencyMap.get("currencyId") != null && currencyMap.get("currencyCode") != null && currencyMap.get("currencyTitle") != null) ? currencyMap : currencyUtil.getSelectionByCurrencyId(headers, (UUID) currencyMap.get("currencyId"), false));
                            break;

                        case "invoiceStatementType":
                            Map<String, Object> invoiceStatementTypeMap = new LinkedHashMap<>();
                            invoiceStatementTypeMap.put("invoiceStatementTypeId", appUtil.hasColumn(rs, "invoice_statement_type_id"));
                            invoiceStatementTypeMap.put("invoiceStatementTypeCode", appUtil.hasColumn(rs, "invoice_statement_type_code"));
                            invoiceStatementTypeMap.put("invoiceStatementTypeTitle", appUtil.hasColumn(rs, "invoice_statement_type_title_lang"));
                            objMap.put("invoiceStatementType", (invoiceStatementTypeMap.get("invoiceStatementTypeId") != null && invoiceStatementTypeMap.get("invoiceStatementTypeCode") != null && invoiceStatementTypeMap.get("invoiceStatementTypeTitle") != null) ? invoiceStatementTypeMap : invoiceStatementTypeUtil.getSelectionByInvoiceStatementTypeId(headers, (UUID) invoiceStatementTypeMap.get("invoiceStatementTypeId"), false));
                            break;

                        case "companyPaymentMethod":
                            Map<String, Object> companyPaymentMethodMap = new LinkedHashMap<>();
                            companyPaymentMethodMap.put("companyPaymentMethodId", appUtil.hasColumn(rs, "company_payment_method_id"));
                            companyPaymentMethodMap.put("systemPaymentMethodCode", appUtil.hasColumn(rs, "system_payment_method_code"));
                            companyPaymentMethodMap.put("paymentMethodTitle", appUtil.hasColumn(rs, "payment_method_title_lang"));
                            objMap.put("companyPaymentMethod", (companyPaymentMethodMap.get("companyPaymentMethodId") != null && companyPaymentMethodMap.get("systemPaymentMethodCode") != null && companyPaymentMethodMap.get("paymentMethodTitle") != null) ? companyPaymentMethodMap : companyPaymentMethodUtil.getSelectionByCompanyPaymentMethodId(headers, (UUID) companyPaymentMethodMap.get("companyPaymentMethodId"), false));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cis_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cis_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cis_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cis_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cis_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cis_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cis_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cis_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cis_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cis_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cis_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cis_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cis_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cis_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cis_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cis_updated_at")));
                            break;

                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<UUID> cargoIds = (List<UUID>) filter.get("cargoIds");


        SQL sql = new SQL();

        sql.FROM("cargo_invoice_statement as cis");

        if (aliasTables.contains("ciscrb")){

            sql.LEFT_OUTER_JOIN("user_auth as ciscrb on ciscrb.user_auth_id = cis.created_by");

        }

        if (aliasTables.contains("cisupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cisupb on cisupb.user_auth_id = cis.updated_by");

        }

        if (aliasTables.contains("ccy")){
            sql.LEFT_OUTER_JOIN("currency as ccy on ccy.currency_id = cis.currency_id");
            sql.LEFT_OUTER_JOIN("currency_title as ccyt on ccyt.currency_id = ccy.currency_id and ccyt.lang = '"+ headers.getLanguage() +"' and ccyt.enable_status = 1 and ccyt.deleted_status = 0");
        }

        if (aliasTables.contains("ist")){
            sql.LEFT_OUTER_JOIN("invoice_statement_type as ist on ist.invoice_statement_type_id = cis.invoice_statement_type_id");
            sql.LEFT_OUTER_JOIN("invoice_statement_type_title as istt on istt.invoice_statement_type_id = ist.invoice_statement_type_id and istt.lang = '"+ headers.getLanguage() +"' and istt.enable_status = 1 and istt.deleted_status = 0");
        }

        if (aliasTables.contains("cpm")){
            sql.LEFT_OUTER_JOIN("company_payment_method as cpm on cpm.company_payment_method_id = cis.company_payment_method_id");
            sql.LEFT_OUTER_JOIN("system_payment_method as spm on spm.system_payment_method_id = cpm.system_payment_method_id");
            sql.LEFT_OUTER_JOIN("company_payment_method_title as cpmt on cpmt.company_payment_method_id = cpm.company_payment_method_id and cpmt.lang = '"+ headers.getLanguage() +"' and cpmt.enable_status = 1 and cpmt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("cis.company_id = " + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("cis.visible_status = 1", "cis.enable_status = 1", "cis.deleted_status = 0");



        if (cargoIds != null && !cargoIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, cargoIds, 1);
            sql.AND();
            sql.WHERE("cis.cargo_id" + strCondition);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cis.id") : sql;

        // PAGINATE
        if(!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
        // sql = sqlUtil.orderBy(sql, sorting, "id");

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> listingExporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, Integer exportFileStatus){

        String sql = listingExportSqlStatement(headers, filter, fields, sorting, false).toString();
        List<Map<String, Object>> dataSet = jdbcTemplate.query(sql, listMapper(headers, fields));

        switch (exportFileStatus){

            case 1: // CSV File

                break;
            case 2: // Excel (2017)

                break;
            case 3: // PDF

                break;
            default: // NOTHING

                break;
        }

        return dataSet;
    }


    @Override
    public Map<String, Object> getDetailByCargoInvoiceStatementId(Headers headers, UUID cargoInvoiceStatementId) {

        String language = appUtil.getLanguage(headers);
        SQL sql = new SQL();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }
}

