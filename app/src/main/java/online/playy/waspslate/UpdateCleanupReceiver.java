package online.playy.waspslate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Android broadcasts this only after our APK has been replaced successfully. */
public final class UpdateCleanupReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent){
        if(intent!=null && Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction()))
            AppUpdater.cleanupInstalledApks(context);
    }
}
