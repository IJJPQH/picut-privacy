package com.shineyie.android.base.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.UUID;

public class AppUtil {

    private static final String TAG = AppUtil.class.getSimpleName();

    //SharedPreference文件名
    //private static final String SP_NAME = "app_util";
    private static final String SP_NAME = "app";
    //private static final String KEY_DEVICE_ID = "device_id";
    private static final String KEY_DEVICE_ID = "sp_device_id";
    private static final String KEY_SAVE_TO_SDCARD_FLAG = "save_sdcard_flag";

    //保存设备ID的文件名
    private static final String DEVICE_FILE_NAME = "device";
    //设备唯一ID
    private static String sDeviceId;

    /**
     * 获取应用的名称
     * @param context
     * @return
     */
    public static String getAppName(Context context) {
        PackageManager pm = context.getPackageManager();
        String appName = "";
        try {
            PackageInfo info = pm.getPackageInfo(context.getPackageName(), 0);
            appName = (String) info.applicationInfo.loadLabel(pm);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return appName;
    }

    /**
     * 获取应用版本名称
     * @param context
     * @return
     */
    public static String getAppVersionName(Context context) {
        String verName = "Unknown";
        PackageManager pm = context.getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(context.getPackageName(), 0);
            verName = info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return verName;
    }

    /**
     * 获取应用的版本号
     * @param context
     * @return
     */
    public static long getAppVersionCode(Context context) {
        long verCode = 0;
        PackageManager pm = context.getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(context.getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                verCode = info.getLongVersionCode();
            } else {
                verCode = info.versionCode;
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return verCode;
    }

    /**
     * 获取设备名称
     * @return 直接以设备的型号来作为设备名称
     */
    public static String getDeviceName() {
        return Build.MODEL;
    }

    /**
     * 获取设备厂商
     * @return
     */
    public static String getEquipmentVendor() {
        return Build.MANUFACTURER;
    }

    /**
     * 获取设备唯一ID
     * @param context
     * @return
     */
    public static String getDeviceId(Context context) {
        //first, read from memory
        if (!TextUtils.isEmpty(sDeviceId)) {
            return sDeviceId;
        }

        String deviceId = null;
        //second, read from shared preference
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        deviceId = sp.getString(KEY_DEVICE_ID, null);
        if (!TextUtils.isEmpty(deviceId)) {
            sDeviceId = deviceId;
            boolean haveSaved = sp.getBoolean(KEY_SAVE_TO_SDCARD_FLAG, false);
            if (!haveSaved) {
                boolean ret = saveDeviceIdToSdcard(context, deviceId);
                if (ret) {
                    SharedPreferences.Editor editor = sp.edit();
                    editor.putBoolean(KEY_SAVE_TO_SDCARD_FLAG, true);
                    editor.apply();
                }
            }
            return deviceId;
        }

        //third, read from sdcard file
        deviceId = readDeviceIdFromFile(context);
        if (!TextUtils.isEmpty(deviceId)) {
            sDeviceId = deviceId;
            SharedPreferences.Editor editor = sp.edit();
            editor.putString(KEY_DEVICE_ID, deviceId);
            editor.putBoolean(KEY_SAVE_TO_SDCARD_FLAG, true);
            editor.apply();
            return deviceId;
        }

        //forth, generate the device id
        deviceId = generateDeviceId(context);
        sDeviceId = deviceId;
        //save to shared preference
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(KEY_DEVICE_ID, deviceId);

        //save to sdcard
        boolean ret = saveDeviceIdToSdcard(context, deviceId);
        if (ret) {
            editor.putBoolean(KEY_SAVE_TO_SDCARD_FLAG, true);
        }
        editor.apply();
        return deviceId;
    }

    private static String readDeviceIdFromFile(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            String deviceFilePath = generateDeviceFilePath(context);
            if (TextUtils.isEmpty(deviceFilePath)) {
                return null;
            }
            File file = new File(deviceFilePath);
            if (!file.exists()) {
                return null;
            }
            String deviceId = FileUtil.readString(file);
            return deviceId;
        }

        //发现getLocalMac获取的mac字符串是唯一的,所以其实压根可以无需保存的外部存储的文件中,从而也就无需读取
        return null;
    }

    private static String generateDeviceFolder(Context context) {
        File file = Environment.getExternalStorageDirectory();
        if (file == null || !file.exists()) {
            return null;
        }
        String deviceFolder = file.getAbsolutePath() + File.separator + "." + context.getPackageName();
        Log.i(TAG, "generateDeviceFolder: deviceFolder = "+deviceFolder);
        return deviceFolder;
    }

    private static String generateDeviceFilePath(Context context) {
        String deviceFolder = generateDeviceFolder(context);
        String deviceFilePath = deviceFolder + File.separator + DEVICE_FILE_NAME;
        Log.i(TAG, "generateDeviceFilePath: deviceFilePath = "+deviceFilePath);
        return deviceFilePath;
    }

    @SuppressLint("MissingPermission")
    private static String generateDeviceId(Context context) {
        StringBuffer sb = new StringBuffer();
        //Telephone device id
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                sb.append(tm.getDeviceId());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //mac
        sb.append(getLocalMac(context));

        // 如果以上都没有获取到则自己生成相应的UUID作为相应设备唯一标识符
        if (TextUtils.isEmpty(sb.toString())) {
            UUID uuid = UUID.randomUUID();
            String strUuid = uuid.toString().replace("-", "");
            sb.append(strUuid);
        }
        // 为了统一格式对设备的唯一标识进行md5加密 最终生成32位字符串
        String deviceId = Md5Util.getMd5OfString(sb.toString());
        return deviceId;
    }

    /**
     * 获取设备MAC 地址 由于 6.0 以后 WifiManager 得到的 MacAddress得到都是 相同的没有意义的内容
     * 所以采用以下方法获取Mac地址
     * @param context
     * @return
     */
    private static String getLocalMac(Context context) {
        String macAddress = null;
        StringBuffer buf = new StringBuffer();
        NetworkInterface networkInterface = null;
        try {
            networkInterface = NetworkInterface.getByName("eth1");
            if (networkInterface == null) {
                networkInterface = NetworkInterface.getByName("wlan0");
            }
            if (networkInterface == null) {
                return "";
            }
            byte[] addr = networkInterface.getHardwareAddress();

            if (addr != null) {
                for (byte b : addr) {
                    buf.append(String.format("%02X:", b));
                }
            }
            if (buf.length() > 0) {
                buf.deleteCharAt(buf.length() - 1);
            }
            macAddress = buf.toString();
        } catch (SocketException e) {
            e.printStackTrace();
            return "";
        }
        //Log.e(TAG, "macAddress = " + macAddress);
        return macAddress;


    }

    private static boolean saveDeviceIdToSdcard(Context context, String deviceId) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            //Android 10以下系统
            String deviceFolder = generateDeviceFolder(context);
            if (TextUtils.isEmpty(deviceFolder)) {
                return false;
            }
            //check and create the folder
            File file = new File(deviceFolder);
            if (!file.exists()) {
                if (!file.mkdirs()) {
                    Log.e(TAG, "saveDeviceIdToSdcard : make "+file.getAbsolutePath()+" folder failure.");
                    return false;
                }
            }

            String deviceFilePath = generateDeviceFilePath(context);
            file = new File(deviceFilePath);
            if (!file.exists()) {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            }

            return FileUtil.write(file, deviceId);
        }

        //发现getLocalMac获取的mac字符串是唯一的,所以其实压根可以无需保存的外部存储的文件中
        return true;
    }

}
