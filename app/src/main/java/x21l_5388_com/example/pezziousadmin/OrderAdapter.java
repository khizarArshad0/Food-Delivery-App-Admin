package x21l_5388_com.example.pezziousadmin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<Order> orderList;
    private DatabaseReference productsRef;
    private  Context context;

    public OrderAdapter(List<Order> orderList,Context context) {
        this.orderList = orderList;
        this.context=context;
        productsRef = FirebaseDatabase.getInstance().getReference("orders");
    }

    @Override
    public OrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.phoneTextView.setText("Phone: " + order.getPhone());
        holder.addressTextView.setText("Address: " + order.getAddress());
        holder.statusTextView.setText("Status: " + order.getStatus());
        holder.orderDetailsTextView.setText("Details: " + order.getOrderDetails());
        holder.totalPriceTextView.setText("Total Price: Rs. " + order.getTotalPrice());

        holder.confirmButton.setOnClickListener(v -> {
            // Mark the order as completed in Firebase using the order key
            markOrderAsCompleted(order, position);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    private void markOrderAsCompleted(Order order, int position) {
        // Get the unique key of the order in Firebase
        String orderKey = orderList.get(position).getUserId(); // You should pass the unique key, not userId.

        DatabaseReference orderRef = productsRef.child(orderKey);
        orderRef.child("status").setValue("Completed").addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Remove the order from the list
                orderList.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Order marked as completed", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView phoneTextView, addressTextView, statusTextView, orderDetailsTextView, totalPriceTextView;
        Button confirmButton;

        public OrderViewHolder(View itemView) {
            super(itemView);
            phoneTextView = itemView.findViewById(R.id.cart_item_phone);
            addressTextView = itemView.findViewById(R.id.cart_item_address);
            statusTextView = itemView.findViewById(R.id.cart_item_status);
            orderDetailsTextView = itemView.findViewById(R.id.cart_item_order_details);
            totalPriceTextView = itemView.findViewById(R.id.cart_item_total_price);
            confirmButton = itemView.findViewById(R.id.ConfirmButton);
        }
    }
}
