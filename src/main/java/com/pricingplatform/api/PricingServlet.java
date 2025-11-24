package com.pricingplatform.api;

import com.google.gson.Gson;
import com.pricingplatform.engine.PricingEngine;
import com.pricingplatform.model.PriceCalculationRequest;
import com.pricingplatform.model.PriceCalculationResult;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class PricingServlet extends HttpServlet {
    private final PricingEngine pricingEngine;
    private final Gson gson;

    public PricingServlet() {
        this.pricingEngine = new PricingEngine();
        this.gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();

        try {
            BufferedReader reader = req.getReader();
            PriceCalculationRequest request = gson.fromJson(reader, PriceCalculationRequest.class);

            if (request.getProductId() <= 0 || request.getCustomerId() <= 0 || request.getQuantity() <= 0) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson(new ErrorResponse("Invalid request parameters")));
                return;
            }

            PriceCalculationResult result = pricingEngine.calculatePrice(
                request.getProductId(), 
                request.getCustomerId(), 
                request.getQuantity()
            );

            resp.setStatus(HttpServletResponse.SC_OK);
            out.println(gson.toJson(result));

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.println(gson.toJson(new ErrorResponse(e.getMessage())));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson(new ErrorResponse("Internal server error: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private static class ErrorResponse {
        private final String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }
}
