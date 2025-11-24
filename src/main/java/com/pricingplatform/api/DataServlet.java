package com.pricingplatform.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.pricingplatform.dao.CustomerDAO;
import com.pricingplatform.dao.PricingRuleDAO;
import com.pricingplatform.dao.ProductDAO;
import com.pricingplatform.model.PricingRule;
import com.pricingplatform.model.Product;
import com.pricingplatform.model.Customer;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.math.BigDecimal;

public class DataServlet extends HttpServlet {
    private final ProductDAO productDAO;
    private final CustomerDAO customerDAO;
    private final PricingRuleDAO ruleDAO;
    private final Gson gson;

    public DataServlet() {
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
        this.ruleDAO = new PricingRuleDAO();
        this.gson = new Gson();
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();
        String path = req.getPathInfo();

        try {
            if (path == null || path.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Please specify /products, /customers, or /rules\"}");
                return;
            }

            switch (path) {
                case "/products":
                    out.println(gson.toJson(productDAO.getAll()));
                    break;
                case "/customers":
                    out.println(gson.toJson(customerDAO.getAll()));
                    break;
                case "/rules":
                    out.println(gson.toJson(ruleDAO.getAll()));
                    break;
                default:
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();
        String path = req.getPathInfo();

        try {
            String body = readRequestBody(req);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            if ("/products".equals(path)) {
                String sku = json.get("sku").getAsString();
                String name = json.get("name").getAsString();
                BigDecimal basePrice = json.get("basePrice").getAsBigDecimal();
                Product product = productDAO.create(sku, name, basePrice);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson(product));
            } else if ("/customers".equals(path)) {
                String name = json.get("name").getAsString();
                String segment = json.get("segment").getAsString();
                Customer customer = customerDAO.create(name, segment);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson(customer));
            } else if ("/rules".equals(path)) {
                String name = json.get("name").getAsString();
                String description = json.has("description") ? json.get("description").getAsString() : "";
                String groovyCode = json.get("groovyCode").getAsString();
                int priority = json.get("priority").getAsInt();
                PricingRule rule = ruleDAO.create(name, description, groovyCode, priority);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson(rule));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();
        String path = req.getPathInfo();

        try {
            String body = readRequestBody(req);
            JsonObject json = gson.fromJson(body, JsonObject.class);

            if ("/products".equals(path)) {
                int id = json.get("id").getAsInt();
                String sku = json.get("sku").getAsString();
                String name = json.get("name").getAsString();
                BigDecimal basePrice = json.get("basePrice").getAsBigDecimal();
                Product product = productDAO.update(id, sku, name, basePrice);
                if (product != null) {
                    out.println(gson.toJson(product));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Product not found\"}");
                }
            } else if ("/customers".equals(path)) {
                int id = json.get("id").getAsInt();
                String name = json.get("name").getAsString();
                String segment = json.get("segment").getAsString();
                Customer customer = customerDAO.update(id, name, segment);
                if (customer != null) {
                    out.println(gson.toJson(customer));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Customer not found\"}");
                }
            } else if ("/rules".equals(path)) {
                int id = json.get("id").getAsInt();
                String name = json.get("name").getAsString();
                String description = json.has("description") ? json.get("description").getAsString() : "";
                String groovyCode = json.get("groovyCode").getAsString();
                int priority = json.get("priority").getAsInt();
                boolean active = json.has("active") ? json.get("active").getAsBoolean() : true;
                PricingRule rule = ruleDAO.update(id, name, description, groovyCode, priority, active);
                if (rule != null) {
                    out.println(gson.toJson(rule));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Rule not found\"}");
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();
        String path = req.getPathInfo();

        try {
            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Missing id parameter\"}");
                return;
            }

            int id = Integer.parseInt(idParam);

            if ("/products".equals(path)) {
                boolean deleted = productDAO.delete(id);
                if (deleted) {
                    out.println("{\"success\": true, \"message\": \"Product deleted successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Product not found\"}");
                }
            } else if ("/customers".equals(path)) {
                boolean deleted = customerDAO.delete(id);
                if (deleted) {
                    out.println("{\"success\": true, \"message\": \"Customer deleted successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Customer not found\"}");
                }
            } else if ("/rules".equals(path)) {
                boolean deleted = ruleDAO.delete(id);
                if (deleted) {
                    out.println("{\"success\": true, \"message\": \"Rule deleted successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Rule not found\"}");
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    private String readRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
}
