package com.example.ap_conexionconapi.repository;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import com.example.ap_conexionconapi.api.ApiService;
import com.example.ap_conexionconapi.api.RetrofitClient;
import com.example.ap_conexionconapi.database.AppDatabase;
import com.example.ap_conexionconapi.database.ProductDao;
import com.example.ap_conexionconapi.model.Product;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {
    private ProductDao productDao;
    private ApiService apiService;
    private Context context;

    public ProductRepository(Context context) {
        this.context = context;
        AppDatabase database = AppDatabase.getInstance(context);
        productDao = database.productDao();
        apiService = RetrofitClient.getInstance(context).getApiService();
    }

    // Obtener productos desde API y guardar en BD local
    public void fetchProductsFromApi(ProductCallback callback) {
        Call<com.example.ap_conexionconapi.model.ProductsResponse> call = apiService.getProducts(1, 100);

        call.enqueue(new Callback<com.example.ap_conexionconapi.model.ProductsResponse>() {
            @Override
            public void onResponse(Call<com.example.ap_conexionconapi.model.ProductsResponse> call, Response<com.example.ap_conexionconapi.model.ProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body().getData();
                    // Guardar en BD local (reemplazar todos los productos)
                    if (products != null && !products.isEmpty()) {
                        insertAllProducts(products);
                    }
                    callback.onSuccess(products);
                } else {
                    // Si falla la API, obtener de BD local
                    Log.w("ProductRepository", "Error al obtener productos de API, usando BD local");
                    getProductsFromLocal(callback);
                }
            }

            @Override
            public void onFailure(Call<com.example.ap_conexionconapi.model.ProductsResponse> call, Throwable t) {
                // Si falla la API, obtener de BD local
                Log.w("ProductRepository", "Error de conexión, usando BD local: " + t.getMessage());
                getProductsFromLocal(callback);
            }
        });
    }

    // Obtener productos desde BD local
    public void getProductsFromLocal(ProductCallback callback) {
        new AsyncTask<Void, Void, List<Product>>() {
            @Override
            protected List<Product> doInBackground(Void... voids) {
                return productDao.getAllProducts();
            }

            @Override
            protected void onPostExecute(List<Product> products) {
                callback.onSuccess(products);
            }
        }.execute();
    }

    // Insertar producto en API y BD local
    public void createProduct(Product product, ProductCallback callback) {
        Call<Product> call = apiService.createProduct(product);

        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Product createdProduct = response.body();
                    insertProduct(createdProduct);
                    callback.onSuccess(null);
                } else {
                    // Si falla la API, guardar solo en BD local con ID temporal
                    Log.w("ProductRepository", "Error al crear producto en API, guardando en BD local");
                    Product localProduct = new Product();
                    localProduct.setId(generateTemporaryId());
                    localProduct.setName(product.getName());
                    localProduct.setPrice(product.getPrice());
                    localProduct.setStock(product.getStock());
                    localProduct.setCreatedAt(product.getCreatedAt() != null ? product.getCreatedAt() : new java.util.Date());
                    insertProduct(localProduct);
                    callback.onSuccess(null);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                // Si falla la API, guardar solo en BD local con ID temporal
                Log.w("ProductRepository", "Error de conexión, guardando en BD local: " + t.getMessage());
                Product localProduct = new Product();
                localProduct.setId(generateTemporaryId());
                localProduct.setName(product.getName());
                localProduct.setPrice(product.getPrice());
                localProduct.setStock(product.getStock());
                localProduct.setCreatedAt(product.getCreatedAt() != null ? product.getCreatedAt() : new java.util.Date());
                insertProduct(localProduct);
                callback.onSuccess(null);
            }
        });
    }

    // Actualizar producto en API y BD local
    public void updateProduct(Product product, ProductCallback callback) {
        Call<Product> call = apiService.updateProduct(product.getId(), product);

        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Product updatedProduct = response.body();
                    updateProductLocal(updatedProduct);
                    callback.onSuccess(null);
                } else {
                    // Si falla la API, actualizar solo en BD local
                    Log.w("ProductRepository", "Error al actualizar producto en API, actualizando en BD local");
                    updateProductLocal(product);
                    callback.onSuccess(null);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                // Si falla la API, actualizar solo en BD local
                Log.w("ProductRepository", "Error de conexión, actualizando en BD local: " + t.getMessage());
                updateProductLocal(product);
                callback.onSuccess(null);
            }
        });
    }

    // Eliminar producto de API y BD local
    public void deleteProduct(int productId, ProductCallback callback) {
        Call<Void> call = apiService.deleteProduct(productId);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    deleteProductLocal(productId);
                    callback.onSuccess(null);
                } else {
                    // Si falla la API, eliminar solo de BD local
                    Log.w("ProductRepository", "Error al eliminar producto en API, eliminando de BD local");
                    deleteProductLocal(productId);
                    callback.onSuccess(null);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // Si falla la API, eliminar solo de BD local
                Log.w("ProductRepository", "Error de conexión, eliminando de BD local: " + t.getMessage());
                deleteProductLocal(productId);
                callback.onSuccess(null);
            }
        });
    }

    // Métodos privados para operaciones locales
    private void insertAllProducts(List<Product> products) {
        new AsyncTask<List<Product>, Void, Void>() {
            @Override
            protected Void doInBackground(List<Product>... lists) {
                // Limpiar productos existentes y agregar los nuevos
                productDao.deleteAllProducts();
                productDao.insertAllProducts(lists[0]);
                return null;
            }
        }.execute(products);
    }

    private void insertProduct(Product product) {
        new AsyncTask<Product, Void, Void>() {
            @Override
            protected Void doInBackground(Product... products) {
                productDao.insertProduct(products[0]);
                return null;
            }
        }.execute(product);
    }

    private void updateProductLocal(Product product) {
        new AsyncTask<Product, Void, Void>() {
            @Override
            protected Void doInBackground(Product... products) {
                productDao.updateProduct(products[0]);
                return null;
            }
        }.execute(product);
    }

    private void deleteProductLocal(int productId) {
        new AsyncTask<Integer, Void, Void>() {
            @Override
            protected Void doInBackground(Integer... ids) {
                Product product = productDao.getProductById(ids[0]);
                if (product != null) {
                    productDao.deleteProduct(product);
                }
                return null;
            }
        }.execute(productId);
    }

    // Generar ID temporal negativo para productos creados sin conexión
    private int generateTemporaryId() {
        return (int) (System.currentTimeMillis() % Integer.MAX_VALUE) * -1;
    }

    public interface ProductCallback {
        void onSuccess(List<Product> products);
        void onError(String error);
    }
}

