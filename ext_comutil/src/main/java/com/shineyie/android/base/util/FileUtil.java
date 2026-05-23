package com.shineyie.android.base.util;

import android.text.TextUtils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class FileUtil {

    public static String readString(String path) {
        if (TextUtils.isEmpty(path)) {
            return null;
        }
        File file = new File(path);
        return readString(file);
    }

    public static String readString(File file) {
        return readString(file, null);
    }

    public static String readString(File file, String charsetName) {
        byte[] datas = readBytes(file);
        String str = null;
        if (datas != null) {
            try {
                if (!TextUtils.isEmpty(charsetName)) {
                    str = new String(datas, charsetName);
                } else {
                    str = new String(datas);
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
        return str;
    }

    public static byte[] readBytes(File file) {
        if (file == null || !file.exists()) {
            return null;
        }

        byte[] datas = null;
        BufferedInputStream bis = null;
        try {
            bis = new BufferedInputStream(new FileInputStream(file));
            datas = new byte[bis.available()];
            bis.read(datas);
        } catch (Exception e) {
            e.printStackTrace();

        }finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return datas;
    }

    public static boolean write(File file, byte[] datas) {
        if (file == null || !file.exists() || datas == null) {
            return false;
        }

        boolean ret = false;
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            fos.write(datas);
            fos.flush();
            ret = true;
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return ret;
    }

    public static boolean write(File file, String content) {
        if (TextUtils.isEmpty(content)) {
            return false;
        }
        return write(file, content.getBytes());
    }

}
