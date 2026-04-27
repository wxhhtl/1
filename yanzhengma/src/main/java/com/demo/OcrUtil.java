package com.demo;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class OcrUtil {

    public static String recognizeCaptcha(String ocrScriptPath, String imagePath) {
        String code = "0000";
        try {
            String[] cmd = {"python", ocrScriptPath, imagePath};
            Process p = Runtime.getRuntime().exec(cmd);

            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            if ((line = reader.readLine()) != null) {
                code = line.trim();
            }
            p.waitFor();
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return code;
    }
}