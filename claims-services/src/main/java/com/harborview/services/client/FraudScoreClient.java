package com.harborview.services.client;

import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.client.fluent.Request;
import org.apache.http.entity.ContentType;

/**
 * Business tier: asks the partner's fraud service for a score. The partner's certificate expired once in 2017, so
 * certificate and host name checks were switched off for the whole application and never switched back on.
 */
public class FraudScoreClient {

    private static final String URL = "https://fraud.harborview-partners.example/v1/score";
    private static final String PARTNER_TOKEN = "fs_sample_7f3a9c21d4e84b06a1c5";

    static {
        try {
            TrustManager[] trustAll = new TrustManager[] { new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            } };
            SSLContext context = SSLContext.getInstance("TLSv1");
            context.init(null, trustAll, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(context.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Sends the policy number and the claim text to the partner; no timeout, so a slow partner blocks the request. */
    public int score(String policyNumber, String description) throws Exception {
        String body = "{\"policy\":\"" + policyNumber + "\",\"text\":\"" + description + "\"}";
        String answer = Request.Post(URL).addHeader("Authorization", "Bearer " + PARTNER_TOKEN)
                .bodyString(body, ContentType.APPLICATION_JSON).execute().returnContent().asString();
        return Integer.parseInt(answer.replaceAll("\\D", ""));
    }
}
