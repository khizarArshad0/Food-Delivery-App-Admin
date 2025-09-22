package x21l_5388_com.example.pezziousadmin;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProductManager {

    private DatabaseReference databaseReference;
    private Context context;

    public ProductManager(Context context) {
        // Initialize Firebase reference and store the context
        this.databaseReference = FirebaseDatabase.getInstance().getReference("products");
        this.context = context;
    }

    public void addProduct(String name, String type, int price, String description, Uri imageUri) {
        // Create a unique ID for the product
        String productId = databaseReference.push().getKey();

        // Convert image to Base64 string
        convertImageToBase64(imageUri, base64Image -> {
            // Create a product object with the Base64 image data
            Product product = new Product(name, type, price, description, base64Image);

            // Save product to Realtime Database
            if (productId != null) {
                databaseReference.child(productId).setValue(product)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                System.out.println("Product saved successfully!");
                            } else {
                                System.err.println("Failed to save product: " + task.getException());
                            }
                        });
            }
        });
    }

    private void convertImageToBase64(Uri imageUri, OnImageConvertedListener listener) {
        try {
            // Open an InputStream from the Uri
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            // Convert the Bitmap to a ByteArrayOutputStream
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);

            // Encode the byte array to a Base64 string
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64Image = Base64.encodeToString(byteArray, Base64.DEFAULT);

            // Pass the Base64 string to the listener
            listener.onImageConverted(base64Image);
        } catch (Exception e) {
            System.err.println("Error converting image to Base64: " + e.getMessage());
        }
    }

    // Product class to represent product details
    public static class Product {
        public String name;
        public String type;       // Added type attribute
        public int price;
        public String description;
        public String imageBase64;

        // Default constructor for Firebase
        public Product() {
            // Default constructor required for calls to DataSnapshot.getValue(Product.class)
        }

        // Constructor to initialize the product
        public Product(String name, String type, int price, String description, String imageBase64) {
            this.name = name;
            this.type = type;       // Initialize type
            this.price = price;
            this.description = description;
            this.imageBase64 = imageBase64;  // Store Base64 image string
        }
    }

    // Interface for callback after converting image to Base64
    interface OnImageConvertedListener {
        void onImageConverted(String base64Image);
    }
}
