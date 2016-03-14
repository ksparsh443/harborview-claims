package com.harborview.data;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/** Data tier: opens a new Oracle connection for every call, as the schema owner. */
final class Db {

    private Db() {
    }

    static Connection connect() throws Exception {
        Properties p = new Properties();
        InputStream in = Db.class.getResourceAsStream("/db.properties");
        p.load(in);
        in.close();
        Class.forName("oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.username"),
                p.getProperty("db.password"));
    }
}
