package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.model.ShoppingCart;
import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<Product> products;
    private final Runnable onCartChanged;

    public CartAdapter(List<Product> products, Runnable onCartChanged) {
        this.products = products;
        this.onCartChanged = onCartChanged;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);

        return new CartViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = products.get(position);

        holder.txtName.setText(product.getName());

        holder.txtPrice.setText(String.format(
                Locale.getDefault(),
                "%.2f EUR",
                product.getPrice()
        ));

        holder.btnRemove.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {
                ShoppingCart.getInstance().removeProduct(currentPosition);
                notifyItemRemoved(currentPosition);
                onCartChanged.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        TextView txtPrice;
        Button btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtCartProductName);
            txtPrice = itemView.findViewById(R.id.txtCartProductPrice);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}