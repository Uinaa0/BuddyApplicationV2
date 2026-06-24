package com.example.buddyapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    private List<Friend> friends;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Friend friend);
    }

    public FriendAdapter(List<Friend> friends, OnItemClickListener listener) {
        this.friends = friends;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friends.get(position);
        holder.bind(friend, listener);
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        private TextView nameTextView;
        private TextView detailsTextView;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.friend_name);
            detailsTextView = itemView.findViewById(R.id.friend_details);
        }

        public void bind(final Friend friend, final OnItemClickListener listener) {
            nameTextView.setText(friend.getName());
            detailsTextView.setText(friend.getDetails());
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(friend);
                }
            });
        }
    }
}