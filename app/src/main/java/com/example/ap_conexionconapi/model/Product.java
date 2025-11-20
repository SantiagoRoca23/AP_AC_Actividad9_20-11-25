package com.example.ap_conexionconapi.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.ap_conexionconapi.database.DateConverter;
import java.util.Date;

@Entity(tableName = "products")
@TypeConverters(DateConverter.class)
public class Product {
    @PrimaryKey
    private int id;
    private String name;
    private double price;
    private int stock;
    private Date createdAt;

    public Product() {
    }

    @Ignore
    public Product(int id, String name, double price, int stock, Date createdAt) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}





