package com.example.spotmate.RecyclerViews.PaymentMethod;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.spotmate.R;
import com.example.spotmate.models.PaymentMethod;

import java.util.List;

public class PaymentMethodAdapter extends RecyclerView.Adapter<PaymentMethodAdapter.ViewHolder> {
    private List<PaymentMethod> paymentMethods;
    private Context context;
    private int selectedItem = -1;


    public PaymentMethodAdapter(List<PaymentMethod> paymentMethods, Context context) {
        this.paymentMethods = paymentMethods;
        this.context = context;
    }
    public void updatePaymentMethods(List<PaymentMethod> newPaymentMethods) {
        this.paymentMethods = newPaymentMethods;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_method, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PaymentMethod paymentMethod = paymentMethods.get(position);
        holder.icon.setImageResource(R.drawable.credit_card);
        holder.name.setText(paymentMethod.getName());
        holder.radioButton.setChecked(position == selectedItem);
        holder.itemView.setSelected(position == selectedItem);
    }

    @Override
    public int getItemCount() {
        return paymentMethods.size();
    }
    public int getSelectedItem() {
        return selectedItem;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;
        RadioButton radioButton;


        ViewHolder(View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.paymentMethodIcon);
            name = itemView.findViewById(R.id.paymentMethodName);
            radioButton = itemView.findViewById(R.id.radio_button);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedItem = getAdapterPosition();
                    notifyDataSetChanged();
                }
            });
        }
    }
}
