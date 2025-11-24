package com.pricingplatform;

import com.pricingplatform.api.DataServlet;
import com.pricingplatform.api.PricingServlet;
import com.pricingplatform.db.DatabaseConnection;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.servlet.DefaultServlet;

public class PricingPlatformApplication {

    public static void main(String[] args) {
        try {
            System.out.println("==============================================");
            System.out.println("  Pricing Platform MVP - Pricefx-Inspired");
            System.out.println("  Groovy Rule Engine + JDBC + PostgreSQL");
            System.out.println("==============================================\n");

            int port = 5000;
            Server server = new Server(port);

            ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
            context.setContextPath("/");
            server.setHandler(context);

            context.addServlet(new ServletHolder(new PricingServlet()), "/api/calculate-price");
            context.addServlet(new ServletHolder(new DataServlet()), "/api/data/*");

            String staticResourceBase = PricingPlatformApplication.class.getClassLoader()
                .getResource("static").toExternalForm();
            context.setResourceBase(staticResourceBase);
            context.setWelcomeFiles(new String[]{"index.html"});

            ServletHolder staticHolder = new ServletHolder("static", DefaultServlet.class);
            staticHolder.setInitParameter("dirAllowed", "false");
            staticHolder.setInitParameter("cacheControl", "no-cache");
            context.addServlet(staticHolder, "/");

            System.out.println("\nStarting Jetty server on port " + port + "...");
            server.start();

            System.out.println("\n==============================================");
            System.out.println("  Server running successfully!");
            System.out.println("==============================================");
            System.out.println("\nWeb Interface:");
            System.out.println("  http://localhost:5000");
            System.out.println("\nAvailable API Endpoints:");
            System.out.println("  POST   /api/calculate-price  - Calculate price with Groovy rules");
            System.out.println("  GET    /api/data/products    - List all products");
            System.out.println("  GET    /api/data/customers   - List all customers");
            System.out.println("  GET    /api/data/rules       - List all pricing rules");
            System.out.println("\nExample Request:");
            System.out.println("  curl -X POST http://localhost:5000/api/calculate-price \\");
            System.out.println("    -H \"Content-Type: application/json\" \\");
            System.out.println("    -d '{\"productId\": 1, \"customerId\": 1, \"quantity\": 60}'");
            System.out.println("\n==============================================\n");

            server.join();

        } catch (Exception e) {
            System.err.println("Failed to start application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
}
