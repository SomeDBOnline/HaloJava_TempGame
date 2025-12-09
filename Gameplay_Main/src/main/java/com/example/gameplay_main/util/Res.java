package com.example.gameplay_main.util;

import java.net.URL;

public class Res {
    public static String path(String relative) {
        URL url = Res.class.getClassLoader().getResource(relative);
        if (url == null) {
            throw new RuntimeException("Resource not found: " + relative);
        }
        return url.toExternalForm();
    }
}
