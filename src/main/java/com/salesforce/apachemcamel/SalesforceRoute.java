package com.salesforce.apachemcamel;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class SalesforceRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        // Global Error Handler agar connection ya query me koi dikkat aaye
        onException(Exception.class)
                .handled(true)
                .log("Salesforce Operation Error: ${exception.message}");

        // Application start hone par ek baar trigger hoga (Testing ke liye)
        from("timer:salesforceTimer?repeatCount=1&delay=3000")
                .routeId("Salesforce-JWT-Route")
                .log("Salesforce connect thourgh JWT")

                .process(exchange -> {
                    String query = "SELECT Website, Type, Description FROM Account";
                    exchange.getMessage().setHeader("q", query);
                })
                .setHeader("q", simple("${header.q}"))
                // Salesforce Query Endpoint (Account object se 5 records fetch karna)
                .to("salesforce:raw?format=JSON&rawMethod=GET&rawQueryParameters=q&maxRecords=100&rawPath=/services/data/v60.0/query")

                .log("Salesforce successfully data fetched!")
                .log("Response Body: ${body}");
    }
}