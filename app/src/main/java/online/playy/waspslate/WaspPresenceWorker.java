package online.playy.waspslate;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/** Best-effort hourly network-connected presence; no playback APIs accessed. */
public final class WaspPresenceWorker extends Worker {
    public WaspPresenceWorker(@NonNull Context context,@NonNull WorkerParameters params){
        super(context,params);
    }

    @NonNull @Override public Result doWork(){
        return WaspTelemetry.reportNow(getApplicationContext()) ? Result.success() : Result.retry();
    }
}
