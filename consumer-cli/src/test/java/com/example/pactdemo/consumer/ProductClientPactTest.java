package com.example.pactdemo.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonArray;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.core.model.annotations.Pact;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "product-service", pactVersion = PactSpecVersion.V3)
class ProductClientPactTest {

    private static final String JSON_CT_REGEX = "application/json(;\\s?charset=[\\w\\-]+)?";

    // ---------- Interaction 1 : produit existant ----------
    @Pact(consumer = "product-cli")
    RequestResponsePact productExists(PactDslWithProvider builder) {
        return builder
                .given("product 1 exists")
                .uponReceiving("a request for product 1")
                    .path("/products/1")
                    .method("GET")
                .willRespondWith()
                    .status(200)
                    .matchHeader("Content-Type", JSON_CT_REGEX, "application/json")
                    .body(new PactDslJsonBody()
                            .integerType("id", 1L)
                            .stringType("name", "Laptop")
                            .decimalType("price", 999.99))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "productExists")
    void shouldGetExistingProduct(MockServer mockServer) throws Exception {
        Optional<Product> product = new ProductClient(mockServer.getUrl()).findById(1);

        assertTrue(product.isPresent());
        assertEquals(1L, product.get().id());
        assertEquals("Laptop", product.get().name());
    }

    // ---------- Interaction 2 : produit inexistant ----------
    @Pact(consumer = "product-cli")
    RequestResponsePact productNotFound(PactDslWithProvider builder) {
        return builder
                .given("product 999 does not exist")
                .uponReceiving("a request for unknown product 999")
                    .path("/products/999")
                    .method("GET")
                .willRespondWith()
                    .status(404)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "productNotFound")
    void shouldReturnEmptyWhenProductUnknown(MockServer mockServer) throws Exception {
        Optional<Product> product = new ProductClient(mockServer.getUrl()).findById(999);

        assertFalse(product.isPresent());
    }

    // ---------- Interaction 3 : liste ----------
    @Pact(consumer = "product-cli")
    RequestResponsePact productList(PactDslWithProvider builder) {
        return builder
                .given("products exist")
                .uponReceiving("a request for all products")
                    .path("/products")
                    .method("GET")
                .willRespondWith()
                    .status(200)
                    .matchHeader("Content-Type", JSON_CT_REGEX, "application/json")
                    .body(PactDslJsonArray.arrayMinLike(1)
                            .integerType("id", 1L)
                            .stringType("name", "Laptop")
                            .decimalType("price", 999.99)
                            .closeObject())
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "productList")
    void shouldListProducts(MockServer mockServer) throws Exception {
        List<Product> products = new ProductClient(mockServer.getUrl()).findAll();

        assertFalse(products.isEmpty());
        assertEquals("Laptop", products.get(0).name());
    }
}
