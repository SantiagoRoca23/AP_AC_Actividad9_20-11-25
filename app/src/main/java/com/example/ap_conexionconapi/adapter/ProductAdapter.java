package com.example.ap_conexionconapi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.ap_conexionconapi.R;
import com.example.ap_conexionconapi.model.Product;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends BaseAdapter {
    private Context context;
    private List<Product> products;
    private LayoutInflater inflater;
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;

    public ProductAdapter(Context context, List<Product> products) {
        this.context = context;
        this.products = products;
        this.inflater = LayoutInflater.from(context);
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    @Override
    public int getCount() {
        return products != null ? products.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return products != null ? products.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return products != null ? products.get(position).getId() : 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_product, parent, false);
            holder = new ViewHolder();
            holder.tvProductName = convertView.findViewById(R.id.tvProductName);
            holder.tvProductPrice = convertView.findViewById(R.id.tvProductPrice);
            holder.tvProductStock = convertView.findViewById(R.id.tvProductStock);
            holder.tvProductId = convertView.findViewById(R.id.tvProductId);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Product product = products.get(position);
        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText("Precio: " + currencyFormat.format(product.getPrice()));
        holder.tvProductStock.setText("Stock: " + product.getStock());
        holder.tvProductId.setText("ID: " + product.getId());

        return convertView;
    }

    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    private static class ViewHolder {
        TextView tvProductName;
        TextView tvProductPrice;
        TextView tvProductStock;
        TextView tvProductId;
    }
}






