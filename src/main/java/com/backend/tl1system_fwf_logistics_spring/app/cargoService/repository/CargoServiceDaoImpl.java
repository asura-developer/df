
package com.backend.tl1system_fwf_logistics_spring.app.cargoService.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoService.util.CargoServiceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.util.CargoServiceOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util.ShippingMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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
public class CargoServiceDaoImpl implements CargoServiceDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CargoServiceUtil cargoServiceUtil;
    private final JdbcTemplate jdbcTemplate;
    private final ShippingMethodUtil shippingMethodUtil;
    private final UserAuthUtil userAuthUtil;
    private final CargoServiceOptionUtil cargoServiceOptionUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("cargoServiceId", appUtil.hasColumn(rs, "cargo_service_id"));
            objMap.put("cargoServiceCode", appUtil.hasColumn(rs, "cargo_service_code"));
            objMap.put("cargoServiceTitle", appUtil.hasColumn(rs, "cargo_service_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "serviceStatus":
                            objMap.put("serviceStatus", appUtil.hasColumn(rs, "service_status"));
                            break;

                        case "cargoServiceOption":
                            objMap.put("cargoServiceOptions", cargoServiceOptionUtil.getSelectionByCargoServiceId(headers, (UUID) appUtil.hasColumn(rs, "cargo_service_id")));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cgs_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cgs_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cgs_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cgs_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cgs_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cgs_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cgs_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cgs_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cgs_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cgs_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cgs_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cgs_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cgs_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cgs_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cgs_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cgs_updated_at")));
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

        List<String> cargoServiceCodes = (List<String>) filter.get("cargoServiceCodes");
        String cargoServiceTitle = (String) filter.get("cargoServiceTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("cargo_service as cgs");

        sql.LEFT_OUTER_JOIN("cargo_service_title as cgst on cgst.cargo_service_id = cgs.cargo_service_id and cgst.lang = '"+ headers.getLanguage() +"' and cgst.enable_status = 1 and cgst.deleted_status = 0");

        if (aliasTables.contains("cgscrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cgscrb on cgscrb.user_auth_id = cgs.created_by");

        }

        if (aliasTables.contains("cgsupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cgsupb on cgsupb.user_auth_id = cgs.updated_by");

        }

        // WHERE
        sql.WHERE("cgs.visible_status = 1", "cgs.deleted_status = 0");

        if (cargoServiceCodes != null && !cargoServiceCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, cargoServiceCodes);
            sql.AND();
            sql.WHERE("lower(cgs.cargo_service_code)" + strCondition);
        }

        if (Strings.isNotBlank(cargoServiceTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, cargoServiceTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cgs.cargo_service_title)" + strCondition +
                    "or lower(cgst.cargo_service_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cgs.active_at <= now() and (cgs.expire_at > now( ) or cgs.expire_at is null)) and cgs.enable_status = 1 and cgs.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cgs.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cgs.cargo_service_code)" + strCondition +
                    "or lower(cgs.cargo_service_title)" + strCondition +
                    "or lower(cgst.cargo_service_title)" + strCondition +
                    ")"
            );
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cgs.id") : sql;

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
    public Map<String, Object> getDetailByCargoServiceId(Headers headers, UUID cargoServiceId) {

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

