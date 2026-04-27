
# ocr_ddddocr.py
import sys
import ddddocr

def main():
    if len(sys.argv) < 2:
        print("Usage: python ocr_ddddocr.py <captcha_image>")
        sys.exit(1)

    image_path = sys.argv[1]

    ocr = ddddocr.DdddOcr(show_ad=False)
    with open(image_path, "rb") as f:
        image_bytes = f.read()
    code = ocr.classification(image_bytes)
    print(code.strip().upper())  # 输出识别结果给 Java 捕获

if __name__ == "__main__":
    main()
