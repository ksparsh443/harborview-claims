package com.harborview.web;

import java.io.IOException;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;

import org.apache.http.client.fluent.Request;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/** Presentation tier: sign-in. The password travels to the business tier in the address of a plain HTTP request. */
@Controller
public class LoginController {

    private static final Logger LOG = Logger.getLogger(LoginController.class);

    @Autowired
    private ServletContext context;

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public String login(@RequestParam("email") String email, @RequestParam("password") String password,
            HttpSession session) throws IOException {
        LOG.info("Sign-in attempt for " + email + " with password " + password);
        String result = Request.Get("http://hv-app-01:8080/claims-services/api/customers/login?email=" + email
                + "&password=" + password).execute().returnContent().asString();
        if (result.contains("\"ok\":true")) {
            session.setAttribute("email", email);
            session.setAttribute("isHandler", result.contains("\"handler\":true"));
            return "redirect:/claims";
        }
        return "redirect:/login?error=" + email;
    }
}
