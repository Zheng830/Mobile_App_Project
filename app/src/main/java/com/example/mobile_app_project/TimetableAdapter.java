package com.example.mobile_app_project;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.MyViewHolder> {

    Context context;
    ArrayList<String> ids, subjects, times;

    // Interface to handle clicks
    public interface OnItemClickListener {
        void onItemClick(String id, String subject, String time);
    }
    private OnItemClickListener listener;

    public TimetableAdapter(Context context, ArrayList<String> ids, ArrayList<String> subjects, ArrayList<String> times, OnItemClickListener listener) {
        this.context = context;
        this.ids = ids;
        this.subjects = subjects;
        this.times = times;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This line connects to the XML file we created in Step 1
        View v = LayoutInflater.from(context).inflate(R.layout.item_timetable, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.tvSubject.setText(subjects.get(position));
        holder.tvTime.setText(times.get(position));
        holder.tvId.setText("(ID: " + ids.get(position) + ")");

        // When a row is clicked, send data back to TimetableActivity
        holder.itemView.setOnClickListener(v -> {
            listener.onItemClick(ids.get(position), subjects.get(position), times.get(position));
        });
    }

    @Override
    public int getItemCount() {
        return ids.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvTime, tvId;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvId = itemView.findViewById(R.id.tvId);
        }
    }
}