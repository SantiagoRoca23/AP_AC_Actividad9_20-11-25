package com.example.ap_conexionconapi.api;

import com.example.ap_conexionconapi.model.Product;
import com.example.ap_conexionconapi.model.ProductsResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("/api/products")
    Call<ProductsResponse> getProducts(
            @Query("page") int page,
            @Query("pageSize") int pageSize
    );

    @GET("/api/products/{id}")
    Call<Product> getProduct(@Path("id") int id);

    @POST("/api/products")
    Call<Product> createProduct(@Body Product product);

    @PUT("/api/products/{id}")
    Call<Product> updateProduct(
            @Path("id") int id,
            @Body Product product
    );

    @DELETE("/api/products/{id}")
    Call<Void> deleteProduct(@Path("id") int id);
}





