package x21l_5388_com.example.pezziousadmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Catalog extends AppCompatActivity implements ProductAdapter.OnDatabaseUpdatedListener {

    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private List<Product> productList;


    // Firebase reference
    private DatabaseReference productsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        // Edge-to-Edge setup (UI padding)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase reference
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        // Initialize views
        recyclerView = findViewById(R.id.recycler_view);
        LinearLayout catalogButton = findViewById(R.id.catalogButton1);
        LinearLayout ordersButton = findViewById(R.id.ordersButton1);
        LinearLayout createButton = findViewById(R.id.createButton1);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        productList = new ArrayList<>();

        // Initialize adapter with an empty list
        productAdapter = new ProductAdapter(this, productList, this); // Passing 'this' as the listener
        recyclerView.setAdapter(productAdapter);

        // Set OnClickListener for Catalog Button
        catalogButton.setOnClickListener(v -> Toast.makeText(Catalog.this, "Already on Catalog Page", Toast.LENGTH_SHORT).show());

        // Set OnClickListener for Orders Button
        ordersButton.setOnClickListener(v -> {
            Intent intent = new Intent(Catalog.this, OrdersPage.class);
            startActivity(intent);
            finish();
        });

        // Set OnClickListener for Create Button
        createButton.setOnClickListener(v -> {
            Intent intent = new Intent(Catalog.this, CreateItemPage.class);
            startActivity(intent);
            finish();
        });

        // Fetch data from Firebase
        fetchProductsFromFirebase();
        EditText searchBar = findViewById(R.id.search_bar);
        ImageButton searchButton = findViewById(R.id.search_button);
        searchButton.setOnClickListener(v -> {
            String searchTerm = searchBar.getText().toString().trim().toLowerCase();
            if (!searchTerm.isEmpty()) {
                List<Product> filteredList = new ArrayList<>();
                for (Product product : productList) {
                    if (product.getName() != null && product.getName().toLowerCase().contains(searchTerm)) {
                        filteredList.add(product);
                    }
                }
                productAdapter = new ProductAdapter(this, filteredList, this);
                recyclerView.setAdapter(productAdapter);
            } else {
                productAdapter = new ProductAdapter(this, productList, this);
                recyclerView.setAdapter(productAdapter);
            }
        });

    }

    private void fetchProductsFromFirebase() {
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        product.setId(snapshot.getKey()); // Set the Firebase key as the ID
                        productList.add(product);
                    }
                }
                productAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Catalog.this, "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onProductUpdated(Product product) {
        // Update the product in Firebase
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("products").child(product.getId());
        productRef.setValue(product) // Update product details in Firebase
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Catalog.this, "Product updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Catalog.this, "Failed to update product", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onProductDeleted(Product product) {
        if (product.getId() == null) {
            Toast.makeText(getApplicationContext(), "Product ID is null", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("products").child(product.getId());
        productRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Catalog.this, "Product deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Catalog.this, "Failed to delete product", Toast.LENGTH_SHORT).show();
                });
    }

}
