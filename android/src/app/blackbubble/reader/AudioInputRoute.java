package app.blackbubble.reader;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

/** Own only a temporary communication route while dictation is active. */
final class AudioInputRoute {
    interface Driver {
        int[] available();
        int selected();
        int mode();
        void mode(int value);
        boolean select(int type);
        void clear();
    }
    private final Driver driver;
    private int wanted,previousMode;
    private boolean owned,changedMode,fallback;
    private long requestedAt;
    private String status="automatic";
    AudioInputRoute(Context context){this(new AndroidDriver(context));}
    AudioInputRoute(Driver driver){this.driver=driver;}
    private static boolean bluetooth(int type){return type==AudioDeviceInfo.TYPE_BLUETOOTH_SCO || type==AudioDeviceInfo.TYPE_BLE_HEADSET;}
    boolean prepare(long now){
        try{
            if(fallback)return true;
            if(owned){
                if(driver.selected()==wanted){status="headsetReady";return true;}
                if(now-requestedAt<5000){status="connectingHeadset";return false;}
                release();fallback=true;status="routeTimeoutAutomatic";return true;
            }
            int current=driver.selected(),candidate=0,count=0;
            for(int type:driver.available()){
                // Wired/USB devices use platform routing and take precedence over Bluetooth.
                if(type==AudioDeviceInfo.TYPE_WIRED_HEADSET || type==AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type==AudioDeviceInfo.TYPE_USB_HEADSET || type==AudioDeviceInfo.TYPE_USB_DEVICE
                        || type==AudioDeviceInfo.TYPE_USB_ACCESSORY){status="wiredAutomatic";return true;}
                if(bluetooth(type)){candidate=type;count++;}
            }
            // An existing headset selection may belong to another application.
            if(bluetooth(current)){status="headsetSystem";return true;}
            if(count!=1){status=count==0?"automatic":"ambiguousAutomatic";return true;}
            previousMode=driver.mode();
            // Do not change routing during someone else's call.
            if(previousMode!=AudioManager.MODE_NORMAL){status="busyAutomatic";return true;}
            changedMode=true;driver.mode(AudioManager.MODE_IN_COMMUNICATION);
            wanted=candidate;owned=true;requestedAt=now;
            if(!driver.select(candidate)){release();fallback=true;status="routeRejectedAutomatic";return true;}
            return prepare(now);
        }catch(RuntimeException unavailable){release();fallback=true;status="routeUnavailableAutomatic";return true;}
    }
    boolean lost(){
        if(!owned || !"headsetReady".equals(status))return false;
        try{return driver.selected()!=wanted;}catch(RuntimeException unavailable){return true;}
    }
    void release(){
        try{if(owned)driver.clear();}catch(RuntimeException ignored){}
        try{if(changedMode)driver.mode(previousMode);}catch(RuntimeException ignored){}
        owned=changedMode=fallback=false;wanted=0;requestedAt=0;
    }
    String diagnostic(){
        int selected=-1;try{selected=driver.selected();}catch(RuntimeException ignored){}
        return "Audio input: route="+status+" requestedType="+wanted+" selectedType="+selected+" owned="+owned;
    }
    private static final class AndroidDriver implements Driver {
        final AudioManager audio;
        AndroidDriver(Context context){audio=context.getSystemService(AudioManager.class);}
        public int[] available(){return audio.getAvailableCommunicationDevices().stream().mapToInt(AudioDeviceInfo::getType).toArray();}
        public int selected(){AudioDeviceInfo d=audio.getCommunicationDevice();return d==null?0:d.getType();}
        public int mode(){return audio.getMode();}
        public void mode(int value){audio.setMode(value);}
        public boolean select(int type){
            for(AudioDeviceInfo device:audio.getAvailableCommunicationDevices())if(device.getType()==type)return audio.setCommunicationDevice(device);
            return false;
        }
        public void clear(){audio.clearCommunicationDevice();}
    }
}
