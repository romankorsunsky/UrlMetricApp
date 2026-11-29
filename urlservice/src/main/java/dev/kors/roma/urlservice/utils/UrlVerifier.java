package dev.kors.roma.urlservice.utils;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;

public class UrlVerifier {
    private final static String[] PROTOCOLS = {"http","https"};

    public static boolean isValidUrl(String urlString){
        if(urlString == null){
            return false;
        }
        boolean validPrefix = false;
        for (var str : PROTOCOLS) {
            if(urlString.startsWith(str)){
                validPrefix = true;
                break;
            }
        }
        if(!validPrefix){
            return false;
        }
        try {
            new URI(urlString).toURL();
            return true;
        } catch (URISyntaxException | MalformedURLException e) {
            return false;
        }

    }
}
