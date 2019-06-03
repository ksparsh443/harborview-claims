package com.harborview.services.jobs;

import java.io.File;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.log4j.Logger;

import com.harborview.data.ClaimRepository;

/**
 * Business tier: the nightly payout file for finance. A java.util.Timer started with the application: it fires 24
 * hours after start-up, not at a set time, and runs once on every server that runs the business tier.
 */
public class NightlyPayoutJob {

    private static final Logger LOG = Logger.getLogger(NightlyPayoutJob.class);
    private static final String SHARE = "/mnt/finance/payouts";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private final ClaimRepository claims = new ClaimRepository();

    public void start() {
        new Timer("nightly-payout", true).schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    writeFile();
                } catch (Exception e) {
                    // The failure is swallowed: finance finds out when the file is missing.
                    LOG.error("payout file failed");
                }
            }
        }, DAY_MS, DAY_MS);
    }

    void writeFile() throws Exception {
        List<Map<String, Object>> approved = claims.approvedToday();
        File out = new File(SHARE, "payouts-" + System.currentTimeMillis() + ".csv");
        PrintWriter writer = new PrintWriter(out, "UTF-8");
        for (Map<String, Object> row : approved) {
            writer.println(row.get("CLAIM_ID") + "," + row.get("FULL_NAME") + "," + row.get("IBAN") + ","
                    + row.get("APPROVED_AMOUNT"));
            LOG.info("payout " + row.get("FULL_NAME") + " " + row.get("IBAN") + " " + row.get("APPROVED_AMOUNT"));
        }
        writer.close();
    }
}
