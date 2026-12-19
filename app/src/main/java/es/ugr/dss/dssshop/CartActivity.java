package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Order;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtTotal;

    private CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Button btnContinueShopping = findViewById(R.id.btnContinueShopping);

        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); //cierra la pantalla del carrito
        });

        Button btnCheckout = findViewById(R.id.btnCheckout);

        btnCheckout.setOnClickListener(v -> {
            if(ShoppingCart.getInstance().getItemCount()==0){
                Toast.makeText(
                        CartActivity.this,
                        "Your cart is empty",
                        Toast.LENGTH_SHORT
                ).show();
            }else{
                showCheckoutDialog();
            }
        });

        recyclerCart= findViewById(R.id.recyclerCart);
        txtTotal= findViewById(R.id.txtTotal);

        //Configurar la lista de productos
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        //Conectar el carrito con el adaptador
        cartAdapter= new CartAdapter(
                ShoppingCart.getInstance().getProducts(),
                this::updateTotal
        );

        recyclerCart.setAdapter(cartAdapter);

        //Mostrar el total inicial
        updateTotal();

    }

    private void updateTotal(){
        txtTotal.setText(String.format(
                Locale.getDefault(),
                "Total: %.2f EUR",
                ShoppingCart.getInstance().getTotal()
        ));
    }

    private void updateCart() {
        cartAdapter.notifyDataSetChanged();
        updateTotal();
    }

    private void showCheckoutDialog(){

        LinearLayout layout= new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50,20,50,10);

        EditText inputUsername= new EditText(this);
        inputUsername.setHint("Username");

        EditText inputPassword= new EditText(this);
        inputPassword.setHint("Password");
        inputPassword.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        layout.addView(inputUsername);
        layout.addView(inputPassword);

        new AlertDialog.Builder(this)
                .setTitle("Checkout")
                .setMessage("Enter your credentials to confirm your purchase")
                .setView(layout)
                .setPositiveButton("Login", (dialog, which) -> {

                    String username= inputUsername.getText().toString().trim();
                    String password= inputPassword.getText().toString();

                    if (username.isEmpty() || password.isEmpty()){
                        Toast.makeText(
                               this,
                               "Please enter username and password",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    performCheckout(username, password);

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performCheckout(String username, String password){

        //Obtener los productos del carrito
        List<Long> productIds = new ArrayList<>();

        for (Product product: ShoppingCart.getInstance().getProducts()){
            productIds.add(product.getId());
        }

        //Codificar las credenciales para Basic Auth
        String credentials = username + ':' + password;

        String authorization= "Basic " +
                Base64.encodeToString(
                  credentials.getBytes(StandardCharsets.UTF_8),
                        Base64.NO_WRAP
                );

        //Enviar el pedido al backend
        ApiClient.getOrderApi().checkout(authorization,productIds).enqueue(new Callback<Order>() {
            @Override
            public void onResponse(Call<Order> call, Response<Order> response) {

                if(response.isSuccessful() && response.body() != null){

                    Order order= response.body();

                    //Vaciar el carrito tras la compra
                    ShoppingCart.getInstance().clear();

                    //Actualizar la pantalla
                    updateCart();

                    //Mostrar confirmacion
                    new AlertDialog.Builder(CartActivity.this)
                            .setTitle("Order confirmed")
                            .setMessage(
                                    "Order ID: " + order.getOrderId() +
                                            "\nStatus: " + order.getStatus() +
                                            "\nTotal: " + String.format("%.2f", order.getTotal()) + " €"
                            )
                            .setPositiveButton("OK", (dialog, which) -> {
                                finish();
                            })
                            .show();
                } else if(response.code()==401 || response.code()==403){
                    Toast.makeText(CartActivity.this, "Invalid credentials", Toast.LENGTH_LONG).show();
                } else{
                    Toast.makeText(CartActivity.this, "Checkout failed: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Order> call, Throwable t) {
                Toast.makeText(CartActivity.this,
                        "Connection error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });

    }

}
