package com.example.project;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;import android.widget.TextView;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ChallengeAdapter extends RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder> {

    private List<Challenge> challengeList;
    private Context context;

    public ChallengeAdapter(Context context, List<Challenge> challengeList) {
        this.context = context;
        this.challengeList = challengeList;
    }

    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.challenge_card, parent, false);
        return new ChallengeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        Challenge challenge = challengeList.get(position);
        holder.challengeName.setText(challenge.getName());
        holder.challengeDescription.setText(challenge.getDescription());

        final int[] colorAttrs = new int[] {
                R.attr.cardColor1,
                R.attr.cardColor2,
                R.attr.cardColor3,
                R.attr.cardColor4
        };

        int attrId = colorAttrs[position % colorAttrs.length];

        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attrId, typedValue, true);
        int color = typedValue.data;

        holder.cardView.setCardBackgroundColor(color);
    }

    @Override
    public int getItemCount() {
        return challengeList.size();
    }

    public static class ChallengeViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView challengeName;
        TextView challengeDescription;
        ImageView challengeIcon;

        public ChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            challengeName = itemView.findViewById(R.id.challengeName);
            challengeDescription = itemView.findViewById(R.id.challengeDescription);
            challengeIcon = itemView.findViewById(R.id.challengeIcon);
        }
    }
}
