package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.Order;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface OrderApi {

    @POST("api/orders")
    Call<Order> checkout(
            @Header("Authorization") String authorization,
            @Body List<Long> productIds
    );
}
