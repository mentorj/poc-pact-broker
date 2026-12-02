package com.example.pactdemo.consumer;

import java.util.Optional;

/**
 * Usage :
 *   java -jar product-cli.jar list
 *   java -jar product-cli.jar get <id>
 * URL du service : variable d'environnement PRODUCT_SERVICE_URL (défaut http://localhost:8080)
 */
public class ProductCli {

    public static void main(String[] args) throws Exception {
        String baseUrl = System.getenv().getOrDefault("PRODUCT_SERVICE_URL", "http://localhost:8080");
        ProductClient client = new ProductClient(baseUrl);

        if (args.length == 1 && args[0].equals("list")) {
            client.findAll().forEach(p -> System.out.printf("%d\t%s\t%.2f%n", p.id(), p.name(), p.price()));
        } else if (args.length == 2 && args[0].equals("get")) {
            Optional<Product> product = client.findById(Long.parseLong(args[1]));
            if (product.isPresent()) {
                Product p = product.get();
                System.out.printf("%d\t%s\t%.2f%n", p.id(), p.name(), p.price());
            } else {
                System.err.println("Produit introuvable : " + args[1]);
                System.exit(2);
            }
        } else {
            System.err.println("Usage : product-cli list | get <id>");
            System.exit(1);
        }
    }
}
