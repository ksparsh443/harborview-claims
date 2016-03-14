package com.harborview.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.io.IOUtils;
import org.apache.http.client.fluent.Request;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/** Presentation tier: the claims pages. Every action calls the business tier over HTTP. */
@Controller
@RequestMapping("/claims")
public class ClaimsController {

    private static final Logger LOG = Logger.getLogger(ClaimsController.class);
    private static final String UPLOAD_DIR = "/data/harborview/uploads";

    @Autowired
    private ServletContext context;

    private String services() {
        return context.getInitParameter("servicesBaseUrl");
    }

    @RequestMapping(method = RequestMethod.GET)
    public String search(@RequestParam(value = "q", defaultValue = "") String q, Model model) throws IOException {
        String json = Request.Get(services() + "/api/claims?q=" + URLEncoder.encode(q, "UTF-8"))
                .addHeader("X-Api-Key", context.getInitParameter("servicesApiKey"))
                .execute().returnContent().asString();
        model.addAttribute("q", q);
        model.addAttribute("claimsJson", json);
        return "claims";
    }

    /** Anyone signed in can open any claim by changing the number in the address. */
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public String view(@PathVariable("id") String id, Model model) throws IOException {
        model.addAttribute("claimJson", Request.Get(services() + "/api/claims/" + id).execute().returnContent().asString());
        return "claims";
    }

    /** Approval is meant for claims handlers, but the handler flag kept in the session is never read here. */
    @RequestMapping(value = "/{id}/approve", method = RequestMethod.POST)
    public String approve(@PathVariable("id") String id, @RequestParam("amount") String amount, HttpSession session)
            throws IOException {
        Request.Post(services() + "/api/claims/" + id + "/approve?amount=" + amount).execute().discardContent();
        LOG.info("Claim " + id + " approved for " + amount + " by " + session.getAttribute("email"));
        return "redirect:/claims/" + id;
    }

    /** The file keeps the name the browser sent, so a crafted name can leave the uploads folder. */
    @RequestMapping(value = "/{id}/photos", method = RequestMethod.POST)
    public String upload(@PathVariable("id") String id, @RequestParam("photo") MultipartFile photo) throws IOException {
        File target = new File(UPLOAD_DIR + "/" + id + "/" + photo.getOriginalFilename());
        target.getParentFile().mkdirs();
        photo.transferTo(target);
        return "redirect:/claims/" + id;
    }

    @RequestMapping(value = "/photos", method = RequestMethod.GET)
    public void download(@RequestParam("name") String name, HttpServletResponse response) throws IOException {
        FileInputStream in = new FileInputStream(UPLOAD_DIR + "/" + name);
        IOUtils.copy(in, response.getOutputStream());
        in.close();
    }
}
