package x21l_5388_com.example.pezziousadmin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreateItemPage extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText itemName, basePrice, itemDescription;
    private Spinner itemTypeSpinner;
    private ImageView imagePreview;
    private Uri imageUri; // To store the selected image URI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_item_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        itemName = findViewById(R.id.itemName);
        basePrice = findViewById(R.id.basePrice);
        itemDescription = findViewById(R.id.itemDescription);
        itemTypeSpinner = findViewById(R.id.itemTypeSpinner);
        imagePreview = findViewById(R.id.imagePreview);
        Button uploadImageButton = findViewById(R.id.uploadImageButton);
        Button submitButton = findViewById(R.id.SubmitButton);

        // Handle Upload Image button
        uploadImageButton.setOnClickListener(v -> openFilePicker());

        // Handle Submit button
        submitButton.setOnClickListener(v -> submitForm());
        LinearLayout catalogButton = findViewById(R.id.catalogButton2);
        LinearLayout ordersButton = findViewById(R.id.ordersButton2);
        LinearLayout createButton = findViewById(R.id.createButton2);

        // Set OnClickListener for Catalog Button
        catalogButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show Toast indicating "Catalog Button Clicked"
                Intent intent = new Intent(CreateItemPage.this, Catalog.class);
                startActivity(intent);
                finish();
            }
        });

        // Set OnClickListener for Orders Button
        ordersButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show Toast indicating "Orders Button Clicked"
                Intent intent = new Intent(CreateItemPage.this, OrdersPage.class);
                startActivity(intent);
                finish();
            }
        });
        // Set OnClickListener for Create Button
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(CreateItemPage.this, "Already on Create Item Page", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData(); // Get the image URI
            imagePreview.setImageURI(imageUri); // Display the selected image in the ImageView
        }
    }

    private void submitForm() {
        // Get the form data
        String name = itemName.getText().toString();
        String price = basePrice.getText().toString();
        String description = itemDescription.getText().toString();
        String type = itemTypeSpinner.getSelectedItem().toString();

        // Check if all fields are filled
        if (name.isEmpty() || price.isEmpty() || description.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Please fill all fields and upload an image!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert price to integer
        int priceInt;
        try {
            priceInt = Integer.parseInt(price);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Price must be a valid number!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an instance of ProductManager
        ProductManager productManager = new ProductManager(this);

        // Add the product to the database
        productManager.addProduct(name, type, priceInt, description, imageUri);

        // Display a success message
        Toast.makeText(this, "Product submitted successfully!", Toast.LENGTH_LONG).show();

        // Optionally clear the form after submission
        clearForm();
    }

    private void clearForm() {
        itemName.setText("");
        basePrice.setText("");
        itemDescription.setText("");
        itemTypeSpinner.setSelection(0); // Reset spinner to first item
        imageUri = null; // Clear the image URI
        imagePreview.setImageResource(R.drawable.baseline_fireplace_24); // Display the selected image in the ImageView

        // Optionally, clear the image preview if you have one
    }
}
