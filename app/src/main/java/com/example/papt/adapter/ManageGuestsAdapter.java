package com.example.papt.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.papt.R;
import com.example.papt.data.Person;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Адаптер для экрана «Управление гостями»: список выбранных гостей с кнопкой удаления. selectedIds — общий Set с Activity, при удалении вызывается onChanged для обновления списка.
public class ManageGuestsAdapter extends RecyclerView.Adapter<ManageGuestsAdapter.Holder> {
    private final Set<Long> selectedIds;  // ссылка на Set из ManageGuestsActivity
    private final Runnable onChanged;     // после удаления гостя — перерисовать список
    private final List<Person> items = new ArrayList<>();

    public ManageGuestsAdapter(Set<Long> selectedIds, Runnable onChanged) {
        this.selectedIds = selectedIds;
        this.onChanged = onChanged;
    }

    public void setItems(List<Person> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_guest, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Person p = items.get(position);
        holder.name.setText(p.getName());
        if (p.getPhotoUrl() != null && !p.getPhotoUrl().isEmpty()) {
            Glide.with(holder.photo.getContext()).load(p.getPhotoUrl()).circleCrop().into(holder.photo);
        } else {
            holder.photo.setImageDrawable(null);
        }
        holder.remove.setVisibility(View.VISIBLE);
        holder.remove.setOnClickListener(v -> {
            selectedIds.remove(p.getId());
            if (onChanged != null) onChanged.run();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView name;
        final ImageButton remove;

        Holder(View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.guestPhoto);
            name = itemView.findViewById(R.id.guestName);
            remove = itemView.findViewById(R.id.guestRemove);
        }
    }
}
