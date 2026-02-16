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
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.papt.R;
import com.example.papt.data.EventWithDetails;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Адаптер RecyclerView для списка мероприятий: карточка (постер, название, дата, бейдж «организатор»/«приглашён»), клик — переход в детали, кнопка удаления.
public class EventListAdapter extends RecyclerView.Adapter<EventListAdapter.EventViewHolder> {
    private final List<EventWithDetails> items = new ArrayList<>();
    private OnEventClickListener clickListener;
    private OnEventDeleteListener deleteListener;
    private Long currentUserId = null;  // для отображения бейджа «Я организатор» / «Я приглашён»

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public void setCurrentUserId(Long currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setItems(List<EventWithDetails> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnEventClickListener(OnEventClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnEventDeleteListener(OnEventDeleteListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        EventWithDetails ewd = items.get(position);
        if (ewd.getEvent() == null) return;
        holder.title.setText(ewd.getEvent().getTitle());
        holder.date.setText(SDF.format(new Date(ewd.getEvent().getDate())));
        // загрузка постера по URL через Glide
        if (ewd.getEvent().getPosterUrl() != null && !ewd.getEvent().getPosterUrl().isEmpty()) {
            Glide.with(holder.poster.getContext())
                .load(ewd.getEvent().getPosterUrl())
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.poster);
        } else {
            holder.poster.setImageDrawable(null);
        }
        boolean isOrganizer = currentUserId != null && ewd.getEvent().getOrganizerId() != null
            && ewd.getEvent().getOrganizerId().equals(currentUserId);
        boolean isGuest = currentUserId != null && ewd.getGuests() != null
            && ewd.getGuests().stream().anyMatch(p -> p.getId() == currentUserId);
        if (currentUserId != null) {
            if (isOrganizer) {
                holder.badge.setText(R.string.i_organizer);
                holder.badge.setBackgroundResource(R.drawable.bg_organizer);
                holder.badge.setVisibility(View.VISIBLE);
            } else if (isGuest) {
                holder.badge.setText(R.string.i_invited);
                holder.badge.setBackgroundResource(R.drawable.bg_invited);
                holder.badge.setVisibility(View.VISIBLE);
            } else {
                holder.badge.setVisibility(View.GONE);
            }
        } else {
            if (ewd.getOrganizer() != null) {
                holder.badge.setText(holder.badge.getContext().getString(R.string.organizer) + ": " + ewd.getOrganizer().getName());
                holder.badge.setBackgroundResource(R.drawable.bg_organizer);
                holder.badge.setVisibility(View.VISIBLE);
            } else {
                holder.badge.setVisibility(View.GONE);
            }
        }
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onEventClick(ewd);
        });
        holder.delete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onEventDelete(ewd);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView title;
        final TextView date;
        final TextView badge;
        final ImageButton delete;

        EventViewHolder(View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.itemEventPoster);
            title = itemView.findViewById(R.id.itemEventTitle);
            date = itemView.findViewById(R.id.itemEventDate);
            badge = itemView.findViewById(R.id.itemEventBadge);
            delete = itemView.findViewById(R.id.itemEventDelete);
        }
    }

    public interface OnEventClickListener {
        void onEventClick(EventWithDetails ewd);
    }

    public interface OnEventDeleteListener {
        void onEventDelete(EventWithDetails ewd);
    }
}
