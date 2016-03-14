package com.harborview.services.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.harborview.data.ClaimRepository;
import com.harborview.data.CustomerRepository;
import com.harborview.services.client.FraudScoreClient;
import com.harborview.services.security.TokenCipher;

/**
 * Business tier: the internal REST services the web tier calls. The web tier sends an X-Api-Key header, but nothing
 * here checks it, so any machine on the network can call these.
 */
@RestController
@RequestMapping("/api")
public class ClaimsApiController {

    private static final Logger LOG = Logger.getLogger(ClaimsApiController.class);

    private final ClaimRepository claims = new ClaimRepository();
    private final CustomerRepository customers = new CustomerRepository();
    private final FraudScoreClient fraud = new FraudScoreClient();

    @RequestMapping(value = "/claims", method = RequestMethod.GET)
    public List<Map<String, Object>> search(@RequestParam(value = "q", defaultValue = "") String q) throws Exception {
        return claims.search(q);
    }

    @RequestMapping(value = "/claims/{id}", method = RequestMethod.GET)
    public Map<String, Object> get(@PathVariable("id") String id) throws Exception {
        return claims.findById(id);
    }

    @RequestMapping(value = "/claims", method = RequestMethod.POST)
    public Map<String, Object> create(@RequestBody Map<String, String> body) throws Exception {
        int score = fraud.score(body.get("policyNumber"), body.get("description"));
        return claims.insert(body.get("policyNumber"), body.get("description"), body.get("amount"), score);
    }

    /** No check that the caller is a claims handler, and no upper limit on the amount. */
    @RequestMapping(value = "/claims/{id}/approve", method = RequestMethod.POST)
    public Map<String, Object> approve(@PathVariable("id") String id, @RequestParam("amount") BigDecimal amount)
            throws Exception {
        claims.approve(id, amount);
        return claims.findById(id);
    }

    @RequestMapping(value = "/customers/login", method = RequestMethod.GET)
    public String login(@RequestParam("email") String email, @RequestParam("password") String password) throws Exception {
        LOG.debug("login email=" + email + " password=" + password);
        Map<String, Object> customer = customers.findByLogin(email, TokenCipher.hashPassword(password));
        if (customer == null) {
            return "{\"ok\":false}";
        }
        return "{\"ok\":true,\"handler\":" + customer.get("IS_HANDLER") + ",\"token\":\""
                + TokenCipher.encrypt(email) + "\"}";
    }

    @RequestMapping(value = "/customers/{id}", method = RequestMethod.DELETE)
    public void deleteCustomer(@PathVariable("id") String id) throws Exception {
        customers.delete(id);
    }
}
