package io.github.becomputerscientist.jhsboothelper;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

/** Starts SmartRemote's exported key service; the service has its own side effects. */
public final class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "SmartRemoteBootHelper";

    @Override
    public void onReceive(Context context, Intent received) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(received.getAction())) return;
        Intent service = new Intent();
        service.setComponent(new ComponentName(
                "com.stb.smartremote", "com.stb.smartremote.RemoteKeyService"));
        try {
            ComponentName started = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? context.startForegroundService(service) : context.startService(service);
            if (started == null) Log.w(TAG, "SmartRemote service was not found");
            else Log.i(TAG, "SmartRemote start requested");
        } catch (RuntimeException error) {
            Log.e(TAG, "Could not start SmartRemote key service", error);
        }
    }
}
