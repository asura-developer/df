package com.backend.tl1system_fwf_logistics_spring.util;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
@RequiredArgsConstructor
public class DBDaoUtil {

    private final JdbcTemplate jdbcTemplate;
    public Boolean findRecordExistByString(String tableName, String fieldCondition, String conditionValue){
        String sql = new SQL(){{
            SELECT("select exists(select "+ fieldCondition +" from "+ tableName +" where "+ fieldCondition +" = "+ conditionValue +") as is_record_exist");
        }}.toString();

        RowMapper<Boolean> mapper = new RowMapper<Boolean>() {
            @Override
            public Boolean mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getBoolean("is_record_exist");
            }
        };

        return jdbcTemplate.queryForObject(sql, mapper);
    }
}
