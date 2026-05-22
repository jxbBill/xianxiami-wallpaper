package com.xxmserver.handler;

import com.alibaba.fastjson.JSON;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@MappedTypes(List.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class JsonListTypeHandler extends BaseTypeHandler<List<String>> {
    private static final Logger logger = LoggerFactory.getLogger(JsonListTypeHandler.class);

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        String json = JSON.toJSONString(parameter);
        logger.debug("Setting parameter value: {}", json);
        ps.setString(i, json);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        logger.debug("Retrieved JSON value from column {}: {}", columnName, json);
        return json != null ? JSON.parseArray(json, String.class) : null;
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        logger.debug("Retrieved JSON value from column index {}: {}", columnIndex, json);
        return json != null ? JSON.parseArray(json, String.class) : null;
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        logger.debug("Retrieved JSON value from callable statement column index {}: {}", columnIndex, json);
        return json != null ? JSON.parseArray(json, String.class) : null;
    }
}