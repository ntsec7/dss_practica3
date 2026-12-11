package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    private static final ShoppingCart instance = new ShoppingCart();

    private final List<Product> products;

    //Constructor privado: solo existe una instancia del carrito
    private ShoppingCart(){
        products = new ArrayList<>();
    }

    //Obtener la instancia del carrito
    public static ShoppingCart getInstance(){
        return instance;
    }

    //Añadir un producto
    public void addProduct(Product product){
        products.add(product);
    }

    //Obtener los productos
    public List<Product> getProducts(){
        return products;
    }

    //Eliminar un producto por posición
    public void removeProduct(int position){
        if(position >=0 && position < products.size()){
            products.remove(position);
        }
    }

    // Obtener el número de productos
    public int getItemCount() {
        return products.size();
    }

    // Calcular el total
    public double getTotal() {
        double total = 0;

        for (Product product : products) {
            total += product.getPrice();
        }

        return total;
    }

    // Vaciar el carrito
    public void clear() {
        products.clear();
    }

}
