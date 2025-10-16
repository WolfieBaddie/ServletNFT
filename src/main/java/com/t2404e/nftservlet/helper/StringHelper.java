package com.t2404e.nftservlet.helper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class StringHelper {
    public static String base64UrlEncodes(String input)
    {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    public static String base64UrlEncodes(byte[] input)
    {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(input);
    }

    public static byte[] base64UrlDecodes(String input)
    {
        return Base64.getUrlDecoder().decode(input);
    }

    //Tạo chữ ký MAC-SHA256


}
