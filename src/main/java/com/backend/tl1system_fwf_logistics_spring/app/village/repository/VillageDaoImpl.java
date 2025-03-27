
package com.backend.tl1system_fwf_logistics_spring.app.village.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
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
public class VillageDaoImpl implements VillageDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final VillageUtil villageUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CommuneUtil communeUtil;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
            objMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
            objMap.put("villageShortCode", appUtil.hasColumn(rs, "village_short_code"));
            objMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;


            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "showNextLocationStatus":
                            objMap.put("nextLocationStatus", 0);
                            break;
                            
                        case "commune":
                        case "communeTitle":
                            Map<String, Object> communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
                            communeMap.put("communeShortCode", appUtil.hasColumn(rs, "commune_short_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));

                            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeShortCode") != null && communeMap.get("communeTitle") != null)
                                    ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));
                            break;

                        case "villageTitleNative":
                            objMap.put("villageTitleNative", appUtil.hasColumn(rs, "village_title_native"));
                            break;

                        case "villageTitleGoogle":
                            objMap.put("villageTitleGoogle", appUtil.hasColumn(rs, "village_title_google"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "vlg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "vlg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "vlg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "vlg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "vlg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "vlg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "vlg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "vlg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_updated_at")));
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
        String villageTitle = (String) filter.get("villageTitle");

        List<String> villageCodes = (List<String>) filter.get("villageCodes");
        List<String> villageShortCodes = (List<String>) filter.get("villageShortCodes");
        List<UUID> communeIds = (List<UUID>) filter.get("communeIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("village as vlg");

        sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");

        if (aliasTables.contains("vlgcrb")) {

            sql.LEFT_OUTER_JOIN("village as vlgcrb on vlgcrb.village_id = vlg.created_by");
        }

        if (aliasTables.contains("vlgupb")) {

            sql.LEFT_OUTER_JOIN("village as vlgupb on vlgupb.village_id = vlg.updated_by");
        }

        if (aliasTables.contains("com")) {

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = vlg.commune_id");
        }

        // WHERE


        if (communeIds !=null && !communeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, communeIds, 1);
            sql.WHERE("vlg.commune_id"  + strCondition);
        }

        if (!villageCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, villageCodes);
            sql.WHERE("lower(vlg.village_code)" + strCondition);

        }

        if (!villageShortCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, villageShortCodes);
            sql.WHERE("lower(vlg.village_short_code)" + strCondition);

        }

        if (Strings.isNotBlank(villageTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, villageTitle.trim().toLowerCase());
            sql.WHERE("(" +
                    "lower(vlg.village_title)" + strCondition +
                    "or lower(vlgt.village_title)" + strCondition +
                    ")"
            );
        }




        if (activeStatus != null) {

            sql.WHERE("(" +
                    "case " +
                    "   when (vlg.active_at <= now() and (vlg.expire_at > now( ) or vlg.expire_at is null)) and vlg.enable_status = 1 and vlg.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.WHERE("vlg.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.WHERE("(" +
                    "lower(vlg.village_code)" + strCondition +
                    "or lower(vlg.village_short_code)" + strCondition +
                    "or lower(vlg.village_title)" + strCondition +
                    "or lower(vlgt.village_title)" + strCondition +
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
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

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
    public Map<String, Object> getDetailByVillageId(Headers headers, UUID villageId) {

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

