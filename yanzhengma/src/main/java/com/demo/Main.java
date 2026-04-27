package com.demo;

import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final String BASE_URL = "http://www.fwwb.org.cn";
    private static final String LOGIN_PAGE_URL = BASE_URL + "/login"; 
    private static final String LOGIN_SUBMIT_URL = BASE_URL + "/doLogin";
    private static final String CAPTCHA_IMG_URL = BASE_URL + "/mCode.jpg"; 
    
    private static final String USERNAME = "18835447665";
    private static final String PASSWORD = "777110"; 
    
    private static final int MAX_ATTEMPTS = 5;

    public static void main(String[] args) {
        BasicCookieStore cookieStore = new BasicCookieStore();

        try (CloseableHttpClient client = HttpClients.custom()
                .setDefaultCookieStore(cookieStore)
                .build()) {

            boolean loginSuccess = false;

            // 自动创建 captcha 文件夹
            File captchaDir = new File("resources/captcha/");
            if (!captchaDir.exists()) {
                captchaDir.mkdirs();
            }

            // 自动获取 OCR 脚本绝对路径
            File ocrScript = new File("C:/Users/zdt/Downloads/1/yanzhengma/resources/ocr_ddddocr.py");
            if (!ocrScript.exists()) {
                System.err.println("OCR 脚本不存在: " + ocrScript.getAbsolutePath());
                return;
            }
            String ocrPath = ocrScript.getAbsolutePath();

            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                System.out.println("\n--- 尝试第 " + attempt + " 次登录 ---");
                try {
                    HttpGet initGet = new HttpGet(LOGIN_PAGE_URL);
                    client.execute(initGet).close();
                    System.out.println("[Step 1] 已访问登录页，初始化 Session");

                    String captchaImagePath = captchaDir.getAbsolutePath() + "/captcha_current.jpg";
                    downloadCaptcha(client, CAPTCHA_IMG_URL, captchaImagePath);
                    System.out.println("[Step 2] 验证码图片已下载: " + captchaImagePath);

                    // OCR 调用 Python
                    String captchaCode = OcrUtil.recognizeCaptcha(ocrPath, captchaImagePath);
                    System.out.println("[Step 3] OCR 识别结果: [" + captchaCode + "]");

                    if (captchaCode == null || captchaCode.length() < 4) {
                        System.out.println("[Warn] 识别结果异常，跳过本次尝试");
                        continue;
                    }

                    HttpPost post = new HttpPost(LOGIN_SUBMIT_URL);
                    List<BasicNameValuePair> params = new ArrayList<>();
                    params.add(new BasicNameValuePair("userId", USERNAME));
                    params.add(new BasicNameValuePair("userPass", PASSWORD));
                    params.add(new BasicNameValuePair("mCode", captchaCode));

                    post.setEntity(new UrlEncodedFormEntity(params, StandardCharsets.UTF_8));
                    post.setHeader("User-Agent", "Mozilla/5.0");
                    post.setHeader("Referer", LOGIN_PAGE_URL);

                    try (CloseableHttpResponse response = client.execute(post)) {
                        String resultHtml = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                        if (!resultHtml.contains("id=\"loginForm\"")) {
                            System.out.println("[Success] >>> 登录成功！ <<<");
                            saveHtml(captchaDir.getAbsolutePath() + "/success_result.html", resultHtml);
                            loginSuccess = true;
                            break;
                        } else {
                            System.out.println("[Fail] 登录失败。");
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (!loginSuccess) {
                System.out.println("\n达到最大重试次数，程序结束。");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void downloadCaptcha(CloseableHttpClient client, String url, String savePath) throws Exception {
        HttpGet get = new HttpGet(url);
        get.setHeader("Cache-Control", "no-cache");
        try (CloseableHttpResponse response = client.execute(get)) {
            byte[] bytes = EntityUtils.toByteArray(response.getEntity());
            Files.write(new File(savePath).toPath(), bytes);
        }
    }

    private static void saveHtml(String path, String html) {
        try (FileWriter fw = new FileWriter(path)) {
            fw.write(html);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}