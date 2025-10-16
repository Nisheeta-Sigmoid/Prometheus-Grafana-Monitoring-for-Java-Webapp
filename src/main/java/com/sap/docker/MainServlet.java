package com.sap.docker;

import io.prometheus.client.Counter;
import io.prometheus.client.Histogram;
import io.prometheus.client.Gauge;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {

    // Counter: Total number of requests
    private static final Counter requestsTotal = Counter.build()
            .name("http_requests_total")
            .help("Total number of HTTP requests")
            .labelNames("method", "endpoint", "status")
            .register();

    // Histogram: Request duration in seconds
    private static final Histogram requestDuration = Histogram.build()
            .name("http_request_duration_seconds")
            .help("HTTP request latency in seconds")
            .labelNames("method", "endpoint")
            .register();

    // Gauge: Active requests
    private static final Gauge activeRequests = Gauge.build()
            .name("http_active_requests")
            .help("Number of active HTTP requests")
            .register();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        super.doPost(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        // Start tracking request
        activeRequests.inc();
        Histogram.Timer timer = requestDuration.labels("GET", "/").startTimer();
        
        String status = "200";
        
        try {
            String name = req.getParameter("name");
            if (name == null || name.isEmpty()) {
                name = "World";
            }
            
            resp.getWriter().write("Hello1 " + name);
            resp.getWriter().close();
            
        } catch (Exception e) {
            status = "500";
            throw e;
        } finally {
            // Record metrics
            timer.observeDuration();
            activeRequests.dec();
            requestsTotal.labels("GET", "/", status).inc();
        }
    }
}