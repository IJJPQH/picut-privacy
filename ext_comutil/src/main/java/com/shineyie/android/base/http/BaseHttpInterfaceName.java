package com.shineyie.android.base.http;

public class BaseHttpInterfaceName {

    protected static String generateUrl(String baseUrl, String interfaceName) {
        if (baseUrl.endsWith("/")) {
            return baseUrl + interfaceName;
        }
        return baseUrl+"/"+interfaceName;
    }

}
