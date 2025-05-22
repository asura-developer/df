package com.backend.tl1system_fwf_logistics_spring.app.agent.util;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.agent.repository.AgentRepository;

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
public class AgentUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private AgentRepository agentRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private AgentMapStruct agentMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setAgentRepository(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAgentMapStruct(AgentMapStruct agentMapStruct) {
        this.agentMapStruct = agentMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("agn.agent_id");
        fields.add("agn.agent_code");
        fields.add("agn.agent_name");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, AgentFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("agentCodes", filterDto != null && filterDto.agentCodes() != null ? filterDto.agentCodes() : new ArrayList<>());
        filter.put("agentName", filterDto != null ? filterDto.agentName() : null);
        filter.put("phoneNumber", filterDto != null ? filterDto.phoneNumber() : null);
        filter.put("email", filterDto != null ? filterDto.email() : null);
        filter.put("faxNumber", filterDto != null ? filterDto.faxNumber() : null);
        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());
        filter.put("provinceIds", filterDto != null && filterDto.provinceIds() != null ? filterDto.provinceIds() : new ArrayList<>());
        filter.put("districtIds", filterDto != null && filterDto.districtIds() != null ? filterDto.districtIds() : new ArrayList<>());
        filter.put("communeIds", filterDto != null && filterDto.communeIds() != null ? filterDto.communeIds() : new ArrayList<>());
        filter.put("villageIds", filterDto != null && filterDto.villageIds() != null ? filterDto.villageIds() : new ArrayList<>());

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

                        case "phoneNumber":
                            fields.add("agn.phone_number");
                            break;

                        case "email":
                            fields.add("agn.email");
                            break;

                        case "faxNumber":
                            fields.add("agn.fax_number");
                            break;

                        case "location":
                            fields.add("ctr.country_id");
                            fields.add("ctr.country_code");
                            fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

                            fields.add("prv.province_id");
                            fields.add("prv.province_code");
                            fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

                            fields.add("dst.district_id");
                            fields.add("dst.district_code");
                            fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

                            fields.add("com.commune_id");
                            fields.add("com.commune_code");
                            fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

                            fields.add("vlg.village_id");
                            fields.add("vlg.village_code");
                            fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when agn.active_at <= now() and (agn.expire_at > now() or agn.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("agn.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(agn.created_by) as agn_created_by");
                            fields.add("(agncrb.username) as agn_created_by_username");
                            fields.add("(agncrb.full_name) as agn_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((agn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as agn_created_at");
                            }
                            else {
                                fields.add("(agn.created_at) as agn_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(agn.created_by) as agn_created_by");
                            fields.add("(agncrb.username) as agn_created_by_username");
                            fields.add("(agncrb.full_name) as agn_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((agn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as agn_created_at");
                            }
                            else {
                                fields.add("(agn.created_at) as agn_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(agn.updated_by) as agn_updated_by");
                            fields.add("(agnupb.username) as agn_updated_by_username");
                            fields.add("(agnupb.full_name) as agn_updated_by_full_name");
                            fields.add("(agn.updated_at) as agn_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(agn.updated_by) as agn_updated_by");
                            fields.add("(agnupb.username) as agn_updated_by_username");
                            fields.add("(agnupb.full_name) as agn_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(agn.updated_at) as agn_updated_at");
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


    public Map<String, Object> getSelectionByAgentId(Headers headers, UUID agentId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent agn");

        sql.WHERE("agn.agent_id = " + appUtil.uuidToStringWithQuote(agentId));

        sql.SELECT("agn.agent_id");
        sql.SELECT("agn.agent_code");
        sql.SELECT("agn.agent_name");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));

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
    public Map<String, Object> getByAgentId(Headers headers, UUID agentId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent agn");

        sql.WHERE("agn.agent_id = " + appUtil.uuidToStringWithQuote(agentId));

        sql.SELECT("agn.agent_id");
        sql.SELECT("agn.agent_code");
        sql.SELECT("agn.agent_name");
        sql.SELECT("agn.contact_name");
        sql.SELECT("agn.contact_phone");
        sql.SELECT("agn.fax_number");
        sql.SELECT("agn.email");
        sql.SELECT("agn.vat_number");
        sql.SELECT("agn.fmc_number");
        sql.SELECT("agn.address");
        sql.SELECT("agn.company_title");
        sql.SELECT("agn.company_subtitle");
        sql.SELECT("agn.description");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("faxNumber", appUtil.hasColumn(rs, "fax_number"));
            objMap.put("email", appUtil.hasColumn(rs, "email"));
            objMap.put("vatNumber", appUtil.hasColumn(rs, "vat_number"));
            objMap.put("fmcNumber", appUtil.hasColumn(rs, "fmc_number"));
            objMap.put("address", appUtil.hasColumn(rs, "address"));
            objMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
            objMap.put("companySubtitle", appUtil.hasColumn(rs, "company_subtitle"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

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

    public Agent agentCreateDtoToAgent(AgentCreateDto createDto){

        return agentMapStruct.agentCreateDtoToAgent(createDto);
    }

    public Agent agentUpdateDtoToAgent(AgentUpdateDto updateDto){

        return agentMapStruct.agentUpdateDtoToAgent(updateDto);
    }

    public void createValidation(Headers headers, AgentCreateDto agentCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, AgentUpdateDto agentUpdateDto){
        //LOGIC HERE
    }
    public Agent data(Headers headers, Agent agent, Integer updateStatus){

        Agent data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


