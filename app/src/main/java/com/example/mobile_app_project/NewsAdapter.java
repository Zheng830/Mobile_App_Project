package com.example.mobile_app_project;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    Context context;
    ArrayList<String> ids, newsTitles, newsDescs;
    ArrayList<Integer> isUserFlags;
    OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDeleteClick(String id);
    }

    public NewsAdapter(Context context, ArrayList<String> ids, ArrayList<String> titles,
                       ArrayList<String> descs, ArrayList<Integer> isUserFlags,
                       OnItemClickListener listener) {
        this.context = context;
        this.ids = ids;
        this.newsTitles = titles;
        this.newsDescs = descs;
        this.isUserFlags = isUserFlags;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.news_item, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        holder.tvTitle.setText(newsTitles.get(position));
        holder.tvDesc.setText(newsDescs.get(position));

        // --- THE SMART LOGIC ---
        // If flag is 1 (It has YOUR ID) -> SHOW Button
        // If flag is 0 (It has NO ID or Someone else's) -> HIDE Button
        if (isUserFlags.get(position) == 1) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                listener.onDeleteClick(ids.get(position));
            });
        } else {
            // This hides the button for "System" or "Other" posts
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnDelete.setOnClickListener(null);
        }

        // Share button works for EVERYONE
        holder.btnShare.setOnClickListener(v -> {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, newsTitles.get(position) + "\n\n" + newsDescs.get(position));
            sendIntent.setType("text/plain");
            context.startActivity(Intent.createChooser(sendIntent, "Share Announcement"));
        });
    }

    @Override
    public int getItemCount() {
        return newsTitles.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc;
        Button btnShare, btnDelete;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.newsTitle);
            tvDesc = itemView.findViewById(R.id.newsDesc);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}