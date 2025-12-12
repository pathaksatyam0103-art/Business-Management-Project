package com.business.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.business.entities.Product;
import com.business.services.ProductServices;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private ProductServices productServices;

	@Override
	public void run(String... args) throws Exception {
		// Check if products already exist
		if (productServices.getAllProducts().isEmpty()) {
			// Add sample products
			Product p1 = new Product();
			p1.setPname("Premium Tea");
			p1.setPprice(250.0);
			p1.setPdescription("High quality premium tea leaves");

			Product p2 = new Product();
			p2.setPname("Green Tea");
			p2.setPprice(180.0);
			p2.setPdescription("Organic green tea with health benefits");

			Product p3 = new Product();
			p3.setPname("Black Tea");
			p3.setPprice(200.0);
			p3.setPdescription("Classic black tea blend");

			Product p4 = new Product();
			p4.setPname("Herbal Tea");
			p4.setPprice(220.0);
			p4.setPdescription("Natural herbal tea mixture");

			productServices.addProduct(p1);
			productServices.addProduct(p2);
			productServices.addProduct(p3);
			productServices.addProduct(p4);

			System.out.println("Sample products initialized!");
		}
	}
}

