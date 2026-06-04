package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public abstract class BaseDao {

    protected Connection getConnection() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    protected CallableStatement prepareCall(String sql) throws SQLException {
        return getConnection().prepareCall(sql);
    }

    /**
     * Подготавливает CallableStatement с IN-параметрами.
     * Поддерживает: null, Integer, Long, String, Double, Boolean, Date, LocalDate, BigDecimal.
     */
    protected CallableStatement prepareCallWithParams(String sql, Object... params) throws SQLException {
        CallableStatement stmt = prepareCall(sql);
        setParameters(stmt, params);
        return stmt;
    }

    protected void setParameters(CallableStatement stmt, Object... params) throws SQLException {
        int idx = 1;
        for (Object p : params) {
            if (p == null) {
                stmt.setNull(idx, Types.NULL);
            } else if (p instanceof Integer) {
                stmt.setInt(idx, (Integer) p);
            } else if (p instanceof Long) {
                stmt.setLong(idx, (Long) p);
            } else if (p instanceof String) {
                stmt.setString(idx, (String) p);
            } else if (p instanceof Double) {
                stmt.setDouble(idx, (Double) p);
            } else if (p instanceof Boolean) {
                stmt.setBoolean(idx, (Boolean) p);
            } else if (p instanceof Date) {
                stmt.setDate(idx, (Date) p);
            } else if (p instanceof LocalDate) {
                stmt.setDate(idx, Date.valueOf((LocalDate) p));
            } else if (p instanceof BigDecimal) {
                stmt.setBigDecimal(idx, (BigDecimal) p);
            } else if (p instanceof java.sql.Timestamp) {
                stmt.setTimestamp(idx, (java.sql.Timestamp) p);
            }
            idx++;
        }
    }

    /**
     * Выполняет процедуру, возвращающую ResultSet (для SELECT).
     */
    @SuppressWarnings("unchecked")
    protected <T> T executeQueryProcedure(String procCall, Object... params) throws SQLException {
        try (CallableStatement stmt = prepareCallWithParams(procCall, params)) {
            boolean hasResultSet = stmt.execute();
            if (hasResultSet) {
                return (T) stmt.getResultSet();
            }
            return null;
        }
    }
}