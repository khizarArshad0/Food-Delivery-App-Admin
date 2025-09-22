package x21l_5388_com.example.pezziousadmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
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

public class OrdersPage extends AppCompatActivity {
    private RecyclerView orderRV;
    private OrderAdapter orderAdapter;
    private DatabaseReference productsRef;
    private List<Order> orderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_orders_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize RecyclerView
        orderRV = findViewById(R.id.orderRV);
        orderRV.setLayoutManager(new LinearLayoutManager(this));
        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(orderList,this);
        orderRV.setAdapter(orderAdapter);

        // Initialize Firebase Database reference
        productsRef = FirebaseDatabase.getInstance().getReference("orders");

        // Load pending orders from Firebase
        loadPendingOrders();

        // Set OnClickListener for Catalog Button
        LinearLayout catalogButton = findViewById(R.id.catalogButton);
        catalogButton.setOnClickListener(v -> {
            Intent intent = new Intent(OrdersPage.this, Catalog.class);
            startActivity(intent);
            finish();
        });

        // Set OnClickListener for Orders Button
        LinearLayout ordersButton = findViewById(R.id.ordersButton);
        ordersButton.setOnClickListener(v -> {
            Toast.makeText(OrdersPage.this, "Already on the Orders Page", Toast.LENGTH_SHORT).show();
        });

        // Set OnClickListener for Create Button
        LinearLayout createButton = findViewById(R.id.createButton);
        createButton.setOnClickListener(v -> {
            Intent intent = new Intent(OrdersPage.this, CreateItemPage.class);
            startActivity(intent);
            finish();
        });
    }

    // Load pending orders from Firebase
    private void loadPendingOrders() {
        productsRef.orderByChild("status").equalTo("pending").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                orderList.clear();
                for (DataSnapshot orderSnapshot : dataSnapshot.getChildren()) {
                    Order order = orderSnapshot.getValue(Order.class);
                    if (order != null) {
                        orderList.add(order);
                    }
                }
                orderAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(OrdersPage.this, "Failed to load orders", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
