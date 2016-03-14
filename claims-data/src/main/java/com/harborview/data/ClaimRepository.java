package com.harborview.data;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Data tier: claims. Plain JDBC, one connection per call, SQL built by joining strings. */
public class ClaimRepository {

    public List<Map<String, Object>> search(String text) throws Exception {
        String sql = "SELECT c.CLAIM_ID, c.POLICY_NUMBER, c.DESCRIPTION, c.STATUS, p.FULL_NAME FROM CLAIMS c "
                + "JOIN POLICYHOLDERS p ON p.POLICY_NUMBER = c.POLICY_NUMBER "
                + "WHERE c.DESCRIPTION LIKE '%" + text + "%' OR p.FULL_NAME LIKE '%" + text + "%'";
        return query(sql);
    }

    public Map<String, Object> findById(String id) throws Exception {
        List<Map<String, Object>> rows = query("SELECT * FROM CLAIMS WHERE CLAIM_ID = " + id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Map<String, Object> insert(String policyNumber, String description, String amount, int fraudScore)
            throws Exception {
        Connection con = Db.connect();
        Statement st = con.createStatement();
        st.executeUpdate("INSERT INTO CLAIMS (CLAIM_ID, POLICY_NUMBER, DESCRIPTION, CLAIMED_AMOUNT, FRAUD_SCORE, STATUS) "
                + "VALUES (CLAIMS_SEQ.NEXTVAL, '" + policyNumber + "', '" + description + "', " + amount + ", "
                + fraudScore + ", 'NEW')");
        st.close();
        con.close();
        List<Map<String, Object>> rows = query("SELECT * FROM CLAIMS WHERE POLICY_NUMBER = '" + policyNumber
                + "' ORDER BY CLAIM_ID DESC");
        return rows.get(0);
    }

    public void approve(String id, BigDecimal amount) throws Exception {
        Connection con = Db.connect();
        Statement st = con.createStatement();
        st.executeUpdate("UPDATE CLAIMS SET STATUS = 'APPROVED', APPROVED_AMOUNT = " + amount
                + ", APPROVED_ON = SYSDATE WHERE CLAIM_ID = " + id);
        st.close();
        con.close();
    }

    public List<Map<String, Object>> approvedToday() throws Exception {
        return query("SELECT c.CLAIM_ID, p.FULL_NAME, p.IBAN, c.APPROVED_AMOUNT FROM CLAIMS c "
                + "JOIN POLICYHOLDERS p ON p.POLICY_NUMBER = c.POLICY_NUMBER "
                + "WHERE c.STATUS = 'APPROVED' AND TRUNC(c.APPROVED_ON) = TRUNC(SYSDATE)");
    }

    static List<Map<String, Object>> query(String sql) throws Exception {
        Connection con = Db.connect();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        ResultSetMetaData meta = rs.getMetaData();
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        while (rs.next()) {
            Map<String, Object> row = new HashMap<String, Object>();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                row.put(meta.getColumnName(i), rs.getObject(i));
            }
            rows.add(row);
        }
        // The connection is not closed when the query throws.
        rs.close();
        st.close();
        con.close();
        return rows;
    }
}
