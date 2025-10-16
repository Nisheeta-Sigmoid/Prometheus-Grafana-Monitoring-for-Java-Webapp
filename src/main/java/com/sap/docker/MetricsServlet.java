package com.sap.docker;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.common.TextFormat;
import io.prometheus.client.hotspot.DefaultExports;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Writer;

public class MetricsServlet extends HttpServlet {
    
    private CollectorRegistry registry;

    @Override
    public void init() throws ServletException {
        super.init();
        registry = CollectorRegistry.defaultRegistry;
        
        // Register JVM metrics (memory, CPU, threads, GC, etc.)
        DefaultExports.initialize();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType(TextFormat.CONTENT_TYPE_004);
        
        Writer writer = resp.getWriter();
        try {
            TextFormat.write004(writer, registry.metricFamilySamples());
            writer.flush();
        } finally {
            writer.close();
        }
    }
}