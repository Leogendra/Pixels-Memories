package fr.gatienh.pixelsmemories;

import android.app.Application;

public class PixelsMemoriesApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Notification.createChannel(this);
    }
}
