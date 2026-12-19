package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.nio.charset.StandardCharsets;
import java.util.List;

import es.ugr.dss.dssshop.adapter.AdminProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private EditText edtUsername;
    private EditText edtPassword;
    private EditText edtProductName;
    private EditText edtProductPrice;

    private TextView txtMessage;
    private TextView txtFormTitle;

    private LinearLayout layoutAdminLogin;
    private LinearLayout layoutAdminPanel;

    private RecyclerView recyclerAdminProducts;

    private Button btnSaveProduct;
    private Button btnCancelEdit;

    private Button btnBackAdmin;

    // ID del producto que estamos editando.
    // Si es null, estamos añadiendo un producto nuevo.
    private Long editingProductId= null;

    //Guardamos las credenciales para las operaciones de añadir, editar y eliminar productos
    private String authorization;

    @Override
    protected void onCreate(Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Elementos del login
        edtUsername=findViewById(R.id.edtAdminUsername);
        edtPassword=findViewById(R.id.edtAdminPassword);

        txtMessage= findViewById(R.id.txtAdminMessage);

        layoutAdminLogin = findViewById(R.id.layoutAdminLogin);
        layoutAdminPanel = findViewById(R.id.layoutAdminPanel);

        //Elementos del formulario
        edtProductName= findViewById(R.id.edtProductName);
        edtProductPrice= findViewById(R.id.edtProductPrice);

        txtFormTitle= findViewById(R.id.txtFormTitle);

        // Recuperar sesión de administrador si ya existe.
        if (AdminSession.isLoggedIn()) {

            authorization = AdminSession.getAuthorization();

            layoutAdminLogin.setVisibility(View.GONE);
            layoutAdminPanel.setVisibility(View.VISIBLE);
            txtMessage.setVisibility(View.GONE);

            loadProducts();

        } else {

            layoutAdminLogin.setVisibility(View.VISIBLE);
            layoutAdminPanel.setVisibility(View.GONE);
        }

        btnSaveProduct= findViewById(R.id.btnSaveProduct);
        btnCancelEdit= findViewById(R.id.btnCancelEdit);

        //Lista de productos
        recyclerAdminProducts= findViewById(R.id.recyclerAdminProducts);

        recyclerAdminProducts.setLayoutManager(new LinearLayoutManager(this));

        //Botón de acceso
        Button btnLogin = findViewById(R.id.btnAdminLogin);
        btnLogin.setOnClickListener(v -> login());

        //Botón de atras
        btnBackAdmin = findViewById(R.id.btnBackAdmin);

        btnBackAdmin.setOnClickListener(v -> finish());

        //Guardar producto
        btnSaveProduct.setOnClickListener(v -> saveProduct());

        //Cancelar edición
        btnCancelEdit.setOnClickListener(v -> resetForm());

    }

    private void login(){

        String username= edtUsername.getText().toString().trim();
        String password= edtPassword.getText().toString();

        if(username.isEmpty() || password.isEmpty()){
            txtMessage.setText("Enter username and password");
            return;
        }

        authorization = "Basic " + Base64.encodeToString(
                (username + ":" + password).getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );

        txtMessage.setText("Checking credentials...");

        ApiClient.getAdminProductApi()
                .getProductsForAdmin(authorization)
                .enqueue(new Callback<List<Product>>(){

                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response){

                        if(response.isSuccessful()){

                            //Ocultar login
                            layoutAdminLogin.setVisibility(View.GONE);

                            //Mostrar panel de administracion
                            layoutAdminPanel.setVisibility(View.VISIBLE);

                            //Guardar la sesión
                            AdminSession.login(authorization);

                            txtMessage.setText("");
                            txtMessage.setVisibility(View.GONE);

                            // Obtener productos
                            List<Product> products = response.body();

                            if (products != null) {
                                showProducts(products);

                                Toast.makeText(AdminActivity.this, "Products received: " + products.size(), Toast.LENGTH_SHORT).show();
                            }

                        }else if (response.code() == 401) {

                            authorization = null;
                            txtMessage.setText("Incorrect username or password");

                        } else if (response.code() == 403) {

                            authorization = null;
                            txtMessage.setText(
                                    "You do not have administrator permissions"
                            );

                        } else {

                            authorization = null;
                            txtMessage.setText(
                                    "Server error: " + response.code()
                            );
                        }
                    }

                   @Override
                   public void onFailure(Call<List<Product>> call, Throwable t){
                        authorization = null;
                        txtMessage.setText("Connection error: " + t.getMessage());
                   }

                });
    }

    private void showProducts(List<Product> products){

        AdminProductAdapter adapter= new AdminProductAdapter(
                products,
                new AdminProductAdapter.OnProductActionListener() {
                    @Override
                    public void onEdit(Product product) {
                        editProduct(product);
                    }

                    @Override
                    public void onDelete(Product product) {
                        confirmDelete(product);
                    }
                }
       );

        recyclerAdminProducts.setAdapter(adapter);

    }

    //Volver a consultar los productos al servidor
    private void loadProducts(){

        ApiClient.getAdminProductApi()
                .getProductsForAdmin(authorization)
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {

                        if(response.isSuccessful() && response.body()!=null){
                            showProducts(response.body());
                        }
                        else{
                            Toast.makeText(AdminActivity.this, "Could not load products", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable throwable) {
                        Toast.makeText(AdminActivity.this, "Connection error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveProduct(){

        String name= edtProductName.getText().toString().trim();
        String priceText= edtProductPrice.getText().toString().trim();

        if(name.isEmpty() || priceText.isEmpty()){
            Toast.makeText(this, "Complete all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;

        try {
            price = Double.parseDouble(priceText.replace(',', '.'));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price <= 0) {
            Toast.makeText(this, "Price must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product= new Product(null, name, price);

        if (editingProductId==null){
            addProduct(product);
        } else{
            updateProduct(product);
        }
    }

    //Añadir un producto nuevo
    private void addProduct(Product product){

        ApiClient.getAdminProductApi()
                .addProduct(authorization,product)
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {

                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this, "Product added successfully", Toast.LENGTH_SHORT).show();

                            resetForm();
                            loadProducts();
                        } else {
                            Toast.makeText(AdminActivity.this, "Error admin product: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Product> call, Throwable throwable) {
                        Toast.makeText(AdminActivity.this, "Connection error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    //Actualizar producto existente
    private void updateProduct(Product product){

        ApiClient.getAdminProductApi().editProduct(
                        authorization,
                        editingProductId,
                        product
                ).enqueue( new Callback<Product>(){

                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {

                        if (response.isSuccessful()) {

                            Toast.makeText(AdminActivity.this, "Product updated successfully", Toast.LENGTH_SHORT).show();

                            resetForm();
                            loadProducts();

                        } else {
                            Toast.makeText(AdminActivity.this, "Error updating product: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                     @Override
                     public void onFailure(Call<Product> call, Throwable t) {

                         Toast.makeText(AdminActivity.this, "Connection error", Toast.LENGTH_SHORT).show();
                     }

                });
    }

    private void editProduct(Product product) {

        editingProductId = product.getId();

        edtProductName.setText(product.getName());
        edtProductPrice.setText(String.valueOf(product.getPrice()));

        txtFormTitle.setText("Edit product");
        btnSaveProduct.setText("Save changes");

        btnCancelEdit.setVisibility(View.VISIBLE);

        // Desplazar la pantalla hacia el formulario.
        edtProductName.requestFocus();
    }

    // Restaurar el formulario para añadir productos.
    private void resetForm() {

        editingProductId = null;

        edtProductName.setText("");
        edtProductPrice.setText("");

        txtFormTitle.setText("Add new product");
        btnSaveProduct.setText("Add product");

        btnCancelEdit.setVisibility(View.GONE);
    }

    //
    // Borrar producto
    //
    private void confirmDelete(Product product) {

        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Are you sure you want to delete " + product.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteProduct(product.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteProduct(Long productId) {

        ApiClient.getAdminProductApi()
                .deleteProduct(authorization, productId)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {

                        if (response.isSuccessful()) {

                            Toast.makeText(AdminActivity.this, "Product deleted successfully", Toast.LENGTH_SHORT).show();

                            loadProducts();

                        } else {
                            Toast.makeText(AdminActivity.this, "Error deleting product: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(AdminActivity.this, "Connection error", Toast.LENGTH_SHORT).show();
                    }

                });
    }

}
