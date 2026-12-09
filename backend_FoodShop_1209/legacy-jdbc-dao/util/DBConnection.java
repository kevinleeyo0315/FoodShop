package com.demo.util;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.stereotype.Component;

@Component
public class DBConnection {
    private final DataSource dataSource;
    public DBConnection(DataSource dataSource) { this.dataSource = dataSource; }
    public Connection getConnection() throws SQLException { return dataSource.getConnection(); }
}
