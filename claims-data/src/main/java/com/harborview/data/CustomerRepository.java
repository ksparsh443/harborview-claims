package com.harborview.data;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/** Data tier: policyholders and claims handlers. */
public class CustomerRepository {

    public Map<String, Object> findByLogin(String email, String passwordHash) throws Exception {
        List<Map<String, Object>> rows = ClaimRepository.query("SELECT POLICY_NUMBER, FULL_NAME, EMAIL, IS_HANDLER "
                + "FROM POLICYHOLDERS WHERE EMAIL = '" + email + "' AND PASSWORD_MD5 = '" + passwordHash + "'");
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void delete(String id) throws Exception {
        Connection con = Db.connect();
        Statement st = con.createStatement();
        st.executeUpdate("DELETE FROM POLICYHOLDERS WHERE POLICY_NUMBER = '" + id + "'");
        st.close();
        con.close();
    }
}
