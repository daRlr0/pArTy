package com.example.papt.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.papt.R;
import com.example.papt.data.Person;

import java.util.ArrayList;
import java.util.List;

// Адаптер RecyclerView для списка гостей: фото + имя. Используется на экране детали мероприятия (только отображение).
public class GuestListAdapter extends RecyclerView.Adapter<GuestListAdapter.GuestViewHolder> {
    private final List<Person> items = new ArrayList<>();

    public void setItems(List<Person> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GuestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_guest, parent, false);
        return new GuestViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GuestViewHolder holder, int position) {
        Person p = items.get(position);
        holder.name.setText(p.getName());
        if (p.getPhotoUrl() != null && !p.getPhotoUrl().isEmpty()) {
            Glide.with(holder.photo.getContext())
                .load(p.getPhotoUrl())
                .circleCrop()
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.photo);
        } else {
            holder.photo.setImageDrawable(null);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GuestViewHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView name;

        GuestViewHolder(View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.guestPhoto);
            name = itemView.findViewById(R.id.guestName);
        }
    }
}
