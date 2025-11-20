package com.example.ap_conexionconapi;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ap_conexionconapi.adapter.ProductAdapter;
import com.example.ap_conexionconapi.model.Product;
import com.example.ap_conexionconapi.repository.ProductRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText etProductName, etProductPrice, etProductStock;
    private Button btnSave, btnClear, btnRefresh;
    private ListView lvProducts;
    private ProductAdapter adapter;
    private List<Product> productList;
    private ProductRepository repository;
    private Product selectedProduct = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        repository = new ProductRepository(this);
        productList = new ArrayList<>();
        adapter = new ProductAdapter(this, productList);
        lvProducts.setAdapter(adapter);

        setupListeners();
        loadProducts();
    }

    private void initializeViews() {
        etProductName = findViewById(R.id.etProductName);
        etProductPrice = findViewById(R.id.etProductPrice);
        etProductStock = findViewById(R.id.etProductStock);
        btnSave = findViewById(R.id.btnSave);
        btnClear = findViewById(R.id.btnClear);
        btnRefresh = findViewById(R.id.btnRefresh);
        lvProducts = findViewById(R.id.lvProducts);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveProduct());
        btnClear.setOnClickListener(v -> clearForm());
        btnRefresh.setOnClickListener(v -> loadProducts());

        lvProducts.setOnItemClickListener((parent, view, position, id) -> {
            selectedProduct = productList.get(position);
            etProductName.setText(selectedProduct.getName());
            etProductPrice.setText(String.valueOf(selectedProduct.getPrice()));
            etProductStock.setText(String.valueOf(selectedProduct.getStock()));
        });

        lvProducts.setOnItemLongClickListener((parent, view, position, id) -> {
            Product product = productList.get(position);
            showDeleteDialog(product);
            return true;
        });
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etProductStock.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = 0;
        int stock = 0;

        try {
            if (!priceStr.isEmpty()) {
                price = Double.parseDouble(priceStr);
            }
            if (!stockStr.isEmpty()) {
                stock = Integer.parseInt(stockStr);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Precio y stock deben ser números válidos", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product;
        if (selectedProduct != null) {
            // Actualizar producto existente
            product = selectedProduct;
            product.setName(name);
            product.setPrice(price);
            product.setStock(stock);
            repository.updateProduct(product, new ProductRepository.ProductCallback() {
                @Override
                public void onSuccess(List<Product> products) {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                        clearForm();
                        loadProducts();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show());
                }
            });
        } else {
            // Crear nuevo producto
            product = new Product();
            product.setName(name);
            product.setPrice(price);
            product.setStock(stock);
            product.setCreatedAt(new Date());
            repository.createProduct(product, new ProductRepository.ProductCallback() {
                @Override
                public void onSuccess(List<Product> products) {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Producto guardado", Toast.LENGTH_SHORT).show();
                        clearForm();
                        loadProducts();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show());
                }
            });
        }
    }

    private void clearForm() {
        etProductName.setText("");
        etProductPrice.setText("");
        etProductStock.setText("");
        selectedProduct = null;
    }

    private void loadProducts() {
        repository.fetchProductsFromApi(new ProductRepository.ProductCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                runOnUiThread(() -> {
                    productList.clear();
                    if (products != null) {
                        productList.addAll(products);
                    }
                    adapter.updateProducts(productList);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    // Intentar cargar desde BD local
                    repository.getProductsFromLocal(new ProductRepository.ProductCallback() {
                        @Override
                        public void onSuccess(List<Product> products) {
                            runOnUiThread(() -> {
                                productList.clear();
                                if (products != null) {
                                    productList.addAll(products);
                                }
                                adapter.updateProducts(productList);
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
                        }
                    });
                });
            }
        });
    }

    private void showDeleteDialog(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Producto")
                .setMessage("¿Está seguro de eliminar " + product.getName() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    repository.deleteProduct(product.getId(), new ProductRepository.ProductCallback() {
                        @Override
                        public void onSuccess(List<Product> products) {
                            runOnUiThread(() -> {
                                Toast.makeText(MainActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                                loadProducts();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
