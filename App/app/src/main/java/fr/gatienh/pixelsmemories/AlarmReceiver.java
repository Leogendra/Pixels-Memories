package fr.gatienh.pixelsmemories;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // Alarms are one-shot: arm the next one first, so no early return or exception below can break the chain
        AlarmScheduler.schedule(context);

        MemoryNotifier.notifyIfDue(context);
    }
}
