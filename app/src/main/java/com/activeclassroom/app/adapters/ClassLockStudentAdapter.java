package com.activeclassroom.app.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.activeclassroom.app.models.ClassLockStudent;
import com.activeclassroom.app.utils.Constants;
import java.util.List;

public class ClassLockStudentAdapter
        extends RecyclerView.Adapter<ClassLockStudentAdapter.ViewHolder> {

    public interface OnActionCallback {
        void onAction(String uid, String action);
    }

    private List<ClassLockStudent> students;
    private Context context;
    private OnActionCallback callback;

    public ClassLockStudentAdapter(
            List<ClassLockStudent> students,
            OnActionCallback callback) {
        this.students = students;
        this.context = null;  // Will get from parent
        this.callback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_class_lock_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClassLockStudent student = students.get(position);

        // Show name if available, otherwise uid
        String displayName = (student.name != null && !student.name.isEmpty())
                ? student.name : student.uid;
        holder.tvName.setText(displayName);

        // Show roll number if available
        if (student.roll != null && !student.roll.isEmpty()) {
            holder.tvRoll.setText("Roll: " + student.roll);
            holder.tvRoll.setVisibility(View.VISIBLE);
        } else {
            holder.tvRoll.setVisibility(View.GONE);
        }

        // Set status color and icon
        String status = student.status != null ? student.status : Constants.STATUS_NOT_JOINED;

        switch (status) {
            case Constants.STATUS_ACTIVE:  // "active"
                holder.tvStatus.setText("🟢 IN CLASS");
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                holder.itemView.setBackgroundColor(Color.parseColor("#1B5E20"));
                break;

            case Constants.STATUS_EXIT:    // "exit"
                holder.tvStatus.setText("🟠 LEFT CLASS");
                holder.tvStatus.setTextColor(Color.parseColor("#FF9800"));
                holder.itemView.setBackgroundColor(Color.parseColor("#E65100"));
                break;

            case Constants.STATUS_LEFT:    // "left"
                holder.tvStatus.setText("🔴 PERMANENTLY LEFT");
                holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
                holder.itemView.setBackgroundColor(Color.parseColor("#B71C1C"));
                break;

            default:  // Constants.STATUS_NOT_JOINED
                holder.tvStatus.setText("🔴 NOT JOINED");
                holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
                holder.itemView.setBackgroundColor(Color.parseColor("#1a1a2e"));
                break;
        }

        // Mark Present button
        holder.btnMarkPresent.setOnClickListener(v -> {
            if (callback != null) {
                callback.onAction(student.uid, "mark_present");
            }
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    // ── ViewHolder ────────────────────────────────────────────
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoll, tvStatus;
        Button btnMarkPresent;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName         = itemView.findViewById(R.id.tvName);
            tvRoll         = itemView.findViewById(R.id.tvRoll);
            tvStatus       = itemView.findViewById(R.id.tvStatus);
            btnMarkPresent = itemView.findViewById(R.id.btnMarkPresent);
        }
    }
}