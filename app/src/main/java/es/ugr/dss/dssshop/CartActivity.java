package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtTotal;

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

        recyclerCart= findViewById(R.id.recyclerCart);
        txtTotal= findViewById(R.id.txtTotal);

        //Configurar la lista de productos
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        //Conectar el carrito con el adaptador
        CartAdapter adapter= new CartAdapter(
                ShoppingCart.getInstance().getProducts(),
                this::updateTotal
        );

        recyclerCart.setAdapter(adapter);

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

}
