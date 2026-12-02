package com.example.pactdemo.provider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.spring.junit5.PactVerificationSpringProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Vérifie, contre le vrai service Spring Boot, tous les contrats que le Pact Broker
 * détient pour le provider "product-service".
 * Propriétés : pactbroker.url, pact.provider.version, pact.verifier.publishResults
 */
@Provider("product-service")
@PactBroker(url = "${pactbroker.url:http://localhost:9292}")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductProviderPactTest {

    @LocalServerPort
    int port;

    @Autowired
    ProductRepository repository;

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationSpringProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }

    // ---------- Provider states ----------
    @State("product 1 exists")
    void product1Exists() {
        repository.save(new Product(1, "Laptop", 999.99));
    }

    @State("product 999 does not exist")
    void product999DoesNotExist() {
        repository.delete(999);
    }

    @State("products exist")
    void productsExist() {
        repository.save(new Product(1, "Laptop", 999.99));
    }
}
