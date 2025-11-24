package com.pricingplatform.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class DatabaseConnection {
    private static HikariDataSource dataSource = null;

    private static synchronized void initializeDataSource() throws SQLException {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }

        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isEmpty()) {
            throw new SQLException("DATABASE_URL environment variable is not set");
        }

        String username = null;
        String password = null;
        String jdbcUrl = null;
        String host = null;
        String port = "5432";
        String database = null;

        // Parse DATABASE_URL - handle both postgresql:// and jdbc:postgresql:// formats
        // Expected format: postgresql://username:password@host:port/database
        // or: postgres://username:password@host:port/database
        if (databaseUrl.startsWith("postgres://") || databaseUrl.startsWith("postgresql://")) {
            String protocol = databaseUrl.startsWith("postgres://") ? "postgres://" : "postgresql://";
            String remainder = databaseUrl.substring(protocol.length());

            // Extract credentials and connection info
            if (remainder.contains("@")) {
                String credentials = remainder.substring(0, remainder.indexOf("@"));
                String hostAndDb = remainder.substring(remainder.indexOf("@") + 1);

                // Parse username and password
                if (credentials.contains(":")) {
                    username = credentials.substring(0, credentials.indexOf(":"));
                    password = credentials.substring(credentials.indexOf(":") + 1);
                }

                // Parse host:port/database
                String hostPart;
                if (hostAndDb.contains("/")) {
                    hostPart = hostAndDb.substring(0, hostAndDb.indexOf("/"));
                    String dbPart = hostAndDb.substring(hostAndDb.indexOf("/") + 1);
                    
                    // Remove query parameters if present
                    if (dbPart.contains("?")) {
                        database = dbPart.substring(0, dbPart.indexOf("?"));
                    } else {
                        database = dbPart;
                    }
                } else {
                    hostPart = hostAndDb;
                }

                // Parse host and port
                if (hostPart.contains(":")) {
                    host = hostPart.substring(0, hostPart.indexOf(":"));
                    port = hostPart.substring(hostPart.indexOf(":") + 1);
                } else {
                    host = hostPart;
                }

                // Construct JDBC URL with SSL
                jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s?sslmode=require", host, port, database);
            } else {
                throw new SQLException("Invalid DATABASE_URL format - missing credentials");
            }
        } else if (databaseUrl.startsWith("jdbc:postgresql://")) {
            // Already in JDBC format
            jdbcUrl = databaseUrl;
            if (!jdbcUrl.contains("sslmode=")) {
                jdbcUrl += (jdbcUrl.contains("?") ? "&" : "?") + "sslmode=require";
            }
        } else {
            throw new SQLException("Unsupported DATABASE_URL format: " + databaseUrl);
        }

        // Configure HikariCP
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        
        if (username != null) {
            config.setUsername(username);
        }
        if (password != null) {
            config.setPassword(password);
        }

        // Connection pool configuration
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        
        // Additional optimizations
        config.setConnectionTestQuery("SELECT 1");
        config.setPoolName("PricingPlatformPool");
        
        // Auto-commit should be true for most web applications
        config.setAutoCommit(true);

        try {
            dataSource = new HikariDataSource(config);
            System.out.println("HikariCP connection pool initialized successfully");
            System.out.println("Pool configuration: max=" + config.getMaximumPoolSize() + 
                             ", minIdle=" + config.getMinimumIdle() + 
                             ", connectionTimeout=" + config.getConnectionTimeout() + "ms");
        } catch (Exception e) {
            System.err.println("Failed to initialize HikariCP connection pool: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Failed to initialize connection pool", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            initializeDataSource();
        }
        return dataSource.getConnection();
    }

    public static boolean isHealthy() {
        try {
            if (dataSource == null || dataSource.isClosed()) {
                return false;
            }
            try (Connection conn = getConnection()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("SELECT 1");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Health check failed: " + e.getMessage());
            return false;
        }
    }

    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            System.out.println("Shutting down HikariCP connection pool...");
            dataSource.close();
            System.out.println("Connection pool closed successfully");
        }
    }

    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
            executeSqlFile(conn, "/schema.sql");
            System.out.println("Database schema initialized successfully");
            executeSqlFile(conn, "/sample_data.sql");
            System.out.println("Sample data loaded successfully");
            conn.close();
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void executeSqlFile(Connection conn, String fileName) throws Exception {
        InputStream inputStream = DatabaseConnection.class.getResourceAsStream(fileName);
        if (inputStream == null) {
            throw new Exception("SQL file not found: " + fileName);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder sql = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            sql.append(line).append("\n");
        }
        reader.close();

        Statement stmt = conn.createStatement();
        stmt.execute(sql.toString());
        stmt.close();
    }

    @Deprecated
    public static void closeConnection() {
        System.out.println("closeConnection() is deprecated - use shutdown() to close the connection pool");
    }
}
