package io.zenspace.zenspacemeetingdisplay.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.zenspace.zenspacemeetingdisplay.R;
import io.zenspace.zenspacemeetingdisplay.model.TimeSlot;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.TimeSlotViewHolder> {

    private List<TimeSlot> timeSlots;
    private Context context;

    public TimeSlotAdapter(Context context, List<TimeSlot> timeSlots) {
        this.context = context;
        this.timeSlots = timeSlots;
    }

    @NonNull
    @Override
    public TimeSlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_time_slot, parent, false);
        return new TimeSlotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimeSlotViewHolder holder, int position) {
        TimeSlot timeSlot = timeSlots.get(position);
        holder.bind(timeSlot);
    }

    @Override
    public int getItemCount() {
        return timeSlots.size();
    }

    public void updateTimeSlots(List<TimeSlot> newTimeSlots) {
        this.timeSlots = newTimeSlots;
        notifyDataSetChanged();
    }

    class TimeSlotViewHolder extends RecyclerView.ViewHolder {
        private View statusIndicator;
        private TextView timeRange;

        public TimeSlotViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
            timeRange = itemView.findViewById(R.id.time_range);
        }

        public void bind(TimeSlot timeSlot) {
            // Set time range
            timeRange.setText(timeSlot.getTimeFrom());
            
            // Set status text

            // Set status indicator color
            if (timeSlot.isBusy()) {
                statusIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.status_unavailable));
            } else {
                statusIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.status_available));
            }
        }
    }
}
