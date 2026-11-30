package com.example.wellness1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WellnessAdapter extends RecyclerView.Adapter<WellnessAdapter.WellnessViewHolder> {

    private List<WellnessItem> items;

    public WellnessAdapter(List<WellnessItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public WellnessViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wellness, parent, false);
        return new WellnessViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WellnessViewHolder holder, int position) {
        WellnessItem item = items.get(position);
        holder.tvIcon.setText(item.getIcon());
        holder.tvTitle.setText(item.getTitle());
        holder.tvSubtitle.setText(item.getSubtitle());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class WellnessViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvSubtitle;

        public WellnessViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvItemIcon);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
        }
    }
}
