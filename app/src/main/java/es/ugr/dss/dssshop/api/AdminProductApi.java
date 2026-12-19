package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AdminProductApi {

    @GET("api/admin/products")
    Call<List<Product>> getProductsForAdmin(
            @Header("Authorization") String authorization
    );
    @POST("/api/admin/products")
    Call<Product> addProduct(
      @Header("Authorization") String authorization,
      @Body Product product
    );

    @PUT("/api/admin/products/{id}")
    Call<Product> editProduct(
            @Header("Authorization") String authorization,
            @Path("id") Long id,
            @Body Product product
    );

    @DELETE("api/admin/products/{id}")
    Call<Void> deleteProduct(
      @Header("Authorization") String authorization,
      @Path("id") Long id
    );

}
