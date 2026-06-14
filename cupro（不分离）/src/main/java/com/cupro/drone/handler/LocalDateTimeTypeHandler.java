package com.cupro.drone.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * MyBatis LocalDateTime 类型处理器
 * 
 * <p>用于解决 SQLite 数据库不支持 JDBC TIMESTAMP 类型的问题。
 * SQLite 没有原生的 TIMESTAMP 类型，时间数据以 TEXT 格式存储，
 * 默认的 MyBatis 类型处理器会调用 getTimestamp() 方法导致 SQLFeatureNotSupportedException。
 * 
 * <p>本处理器实现了 LocalDateTime 与字符串之间的双向转换：
 * - 写入数据库：统一使用 "yyyy-MM-dd HH:mm:ss" 格式
 * - 读取数据库：支持多种常见时间格式，包括 ISO_LOCAL_DATE_TIME、带微秒/纳秒的格式等
 * 
 * <p>支持的读取格式：
 * <ul>
 *   <li>ISO_LOCAL_DATE_TIME (yyyy-MM-ddTHH:mm:ss)</li>
 *   <li>yyyy-MM-dd HH:mm:ss</li>
 *   <li>yyyy-MM-dd HH:mm:ss.SSSSSSSSS (9位纳秒)</li>
 *   <li>yyyy-MM-dd HH:mm:ss.SSSSSS (6位微秒)</li>
 *   <li>yyyy-MM-ddTHH:mm:ss.SSSSSS (带T分隔符+微秒)</li>
 *   <li>yyyy-MM-ddTHH:mm:ss.SSSSSSXXX (带时区)</li>
 * </ul>
 * 
 * @see org.apache.ibatis.type.BaseTypeHandler
 */
@MappedTypes(LocalDateTime.class)
public class LocalDateTimeTypeHandler extends BaseTypeHandler<LocalDateTime> {

    /**
     * 写入数据库时使用的日期时间格式：yyyy-MM-dd HH:mm:ss
     */
    private static final DateTimeFormatter WRITE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 读取数据库时支持的日期时间格式数组
     * 按匹配优先级从高到低排列
     */
    private static final DateTimeFormatter[] READ_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSSSS"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX")
    };

    /**
     * 设置非空参数到 PreparedStatement
     * 
     * @param ps        PreparedStatement 对象
     * @param i         参数索引（从1开始）
     * @param parameter LocalDateTime 参数值
     * @param jdbcType  JDBC 类型
     * @throws SQLException 如果设置参数失败
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.format(WRITE_FORMATTER));
    }

    /**
     * 从 ResultSet 中按列名获取 LocalDateTime 值
     * 
     * @param rs        ResultSet 对象
     * @param columnName 列名
     * @return LocalDateTime 值，若列值为 null 则返回 null
     * @throws SQLException 如果读取失败
     */
    @Override
    public LocalDateTime getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return parse(value);
    }

    /**
     * 从 ResultSet 中按列索引获取 LocalDateTime 值
     * 
     * @param rs         ResultSet 对象
     * @param columnIndex 列索引（从1开始）
     * @return LocalDateTime 值，若列值为 null 则返回 null
     * @throws SQLException 如果读取失败
     */
    @Override
    public LocalDateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return parse(value);
    }

    /**
     * 从 CallableStatement 中按参数索引获取 LocalDateTime 值
     * 
     * @param cs         CallableStatement 对象
     * @param columnIndex 参数索引（从1开始）
     * @return LocalDateTime 值，若值为 null 则返回 null
     * @throws SQLException 如果读取失败
     */
    @Override
    public LocalDateTime getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return parse(value);
    }

    /**
     * 解析字符串为 LocalDateTime 对象
     * 
     * <p>依次尝试多种格式解析，提高兼容性。
     * 如果所有格式都无法匹配，最后尝试 ISO_LOCAL_DATE_TIME。
     * 
     * @param value 日期时间字符串
     * @return LocalDateTime 对象，若输入为空则返回 null
     */
    private LocalDateTime parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        for (DateTimeFormatter fmt : READ_FORMATTERS) {
            try {
                return LocalDateTime.parse(trimmed, fmt);
            } catch (DateTimeParseException ignored) {
                // 尝试下一个格式
            }
        }
        return LocalDateTime.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
