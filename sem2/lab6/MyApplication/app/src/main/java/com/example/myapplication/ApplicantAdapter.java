package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.ApplicantViewHolder> {
    private List<Applicant> applicantList;

    public ApplicantAdapter(List<Applicant> applicantList) {
        this.applicantList = applicantList;
    }

    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_applicant, parent, false);
        return new ApplicantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicantViewHolder holder, int position) {
        Applicant applicant = applicantList.get(position);

        holder.nameTextView.setText("#" + applicant.getId() + " " + applicant.getFullName());

        String status = applicant.isAccepted() ? "Зачислен" : "На рассмотрении";
        String details = applicant.getSpecialty()
                + " | ЕГЭ: " + applicant.getScore()
                + " | Статус: " + status;
        holder.detailsTextView.setText(details);

        List<Comment> comments = applicant.getComments();
        if (comments != null && !comments.isEmpty()) {
            StringBuilder sb = new StringBuilder("Комментарии: ");
            for (int i = 0; i < comments.size(); i++) {
                if (i > 0) sb.append("; ");
                sb.append(comments.get(i).getText());
            }
            holder.commentsTextView.setText(sb.toString());
            holder.commentsTextView.setVisibility(View.VISIBLE);
        } else {
            holder.commentsTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return applicantList.size();
    }

    public static class ApplicantViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView detailsTextView;
        TextView commentsTextView;

        public ApplicantViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            detailsTextView = itemView.findViewById(R.id.detailsTextView);
            commentsTextView = itemView.findViewById(R.id.commentsTextView);
        }
    }
}