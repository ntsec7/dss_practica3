package es.ugr.dss.dssshop;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import es.ugr.dss.dssshop.adapter.ProductAdapter;

import android.content.Intent;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnCart= findViewById(R.id.btnCart);

        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CartActivity.class);
            startActivity(intent);
        });

        Button btnStore= findViewById(R.id.btnStoresMap);

        btnStore.setOnClickListener(v -> {
            Intent intent= new Intent(MainActivity.this, MapsActivity.class);
            startActivity(intent);
        });

        Button btnAdmin= findViewById(R.id.btnAdmin);

        btnAdmin.setOnClickListener( v -> {
            Intent intent= new Intent(MainActivity.this, AdminActivity.class);
            startActivity(intent);
        });

        recyclerProducts = findViewById(R.id.recyclerProducts);

        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this));

    }

    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            Call<List<Product>> call,
                            Response<List<Product>> response) {

                        if (!response.isSuccessful()) {
                            return;
                        }

                        List<Product> products = response.body();

                        if (products == null) {
                            return;
                        }

                        recyclerProducts.setAdapter(new ProductAdapter(products));
                    }

                    @Override
                    public void onFailure(
                            Call<List<Product>> call,
                            Throwable t) {
                        t.printStackTrace();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

}
