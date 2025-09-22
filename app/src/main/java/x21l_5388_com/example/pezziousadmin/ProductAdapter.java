package x21l_5388_com.example.pezziousadmin;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private OnDatabaseUpdatedListener databaseUpdatedListener;

    // Constructor
    public ProductAdapter(Context context, List<Product> productList, OnDatabaseUpdatedListener listener) {
        this.context = context;
        this.productList = productList;
        this.databaseUpdatedListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        // Set data
        holder.productName.setText(product.getName());
        holder.productDescription.setText(product.getDescription());
        holder.productPrice.setText("Rs. " + product.getPrice());

        // Decode and display the image
        Bitmap productImage = decodeBase64ToBitmap(product.getImageBase64());
        if (productImage != null) {
            holder.productImage.setImageBitmap(productImage);
        } else {
            holder.productImage.setImageResource(R.drawable.baseline_fireplace_24);
        }

        // Handle Edit button click
        holder.editButton.setOnClickListener(view -> {
            openEditDialog(product, position);
        });

        // Handle Delete button click
        holder.deleteButton.setOnClickListener(view -> {
            productList.remove(position);
            notifyItemRemoved(position);
            databaseUpdatedListener.onProductDeleted(product);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder class
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productDescription, productPrice;
        ImageButton editButton;
        ImageButton deleteButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productDescription = itemView.findViewById(R.id.product_description);
            productPrice = itemView.findViewById(R.id.product_price);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }

    // Decode Base64 string to Bitmap
    private Bitmap decodeBase64ToBitmap(String base64String) {
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Open Edit Dialog
    private void openEditDialog(Product product, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);


        // Inflate dialog layout
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_product, null);
        builder.setView(dialogView);

        // Find views in the dialog
        EditText nameEditText = dialogView.findViewById(R.id.edit_product_name);
        EditText descriptionEditText = dialogView.findViewById(R.id.edit_product_description);
        EditText priceEditText = dialogView.findViewById(R.id.edit_product_price);
        Button saveButton = dialogView.findViewById(R.id.save_button);

        // Set current product values
        nameEditText.setText(product.getName());
        descriptionEditText.setText(product.getDescription());
        priceEditText.setText(String.valueOf(product.getPrice()));

        AlertDialog dialog = builder.create();

        // Handle Save button click
        saveButton.setOnClickListener(view -> {
            String updatedName = nameEditText.getText().toString().trim();
            String updatedDescription = descriptionEditText.getText().toString().trim();
            String updatedPrice = priceEditText.getText().toString().trim();

            if (updatedName.isEmpty() || updatedDescription.isEmpty() || updatedPrice.isEmpty()) {
                Toast.makeText(context, "All fields must be filled", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update product details
            product.setName(updatedName);
            product.setDescription(updatedDescription);
            double price = Double.parseDouble(updatedPrice);
            product.setPrice(price);
            // Notify adapter and listener
            notifyItemChanged(position);
            databaseUpdatedListener.onProductUpdated(product);

            dialog.dismiss();
        });

        dialog.show();
    }

    // Listener for database updates
    public interface OnDatabaseUpdatedListener {
        void onProductUpdated(Product product);

        void onProductDeleted(Product product);
    }
}
