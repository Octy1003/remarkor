// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

/** A preference that also reacts to a long press. */
public class ReMarkorUnlockPreference extends Preference {
    private Runnable _onLongClick;

    public ReMarkorUnlockPreference(final Context context, final AttributeSet attrs) {
        super(context, attrs);
    }

    public void setOnLongClick(final Runnable onLongClick) {
        _onLongClick = onLongClick;
    }

    @Override
    public void onBindViewHolder(@NonNull final PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        // Rows are only reused between preferences of the same class, so no other row gets this
        holder.itemView.setOnLongClickListener(view -> {
            if (_onLongClick == null) {
                return false;
            }
            _onLongClick.run();
            return true;
        });
    }
}
