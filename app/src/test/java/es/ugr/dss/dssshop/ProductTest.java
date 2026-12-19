package es.ugr.dss.dssshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import es.ugr.dss.dssshop.model.Product;

public class ProductTest {

    @Test
    public void testCreateProduct() {

        Product product = new Product(1L, "Laptop", 899.99);

        assertNotNull(product);
        assertEquals(Long.valueOf(1L), product.getId());
        assertEquals("Laptop", product.getName());
        assertEquals(899.99, product.getPrice(), 0.001);
    }

    @Test
    public void testUpdateProductName() {

        Product product = new Product(1L, "Laptop", 899.99);

        product.setName("Gaming Laptop");

        assertEquals("Gaming Laptop", product.getName());
    }

    @Test
    public void testUpdateProductPrice() {

        Product product = new Product(1L, "Laptop", 899.99);

        product.setPrice(999.99);

        assertEquals(999.99, product.getPrice(), 0.001);
    }

    @Test
    public void testEmptyProductConstructor() {

        Product product = new Product();

        assertNotNull(product);
    }
}
