# ncnn-android-ppocrv5

This project is based on the great work of nihui in the [ncnn-android-ppocrv5](https://github.com/nihui/ncnn-android-ppocrv5) repository. Many thanks to him for providing this excellent starting point.

This is a sample Android project that demonstrates text recognition (OCR) from a captured camera image. It utilizes the [ncnn](https://github.com/Tencent/ncnn) deep learning framework and [OpenCV](https://github.com/nihui/opencv-mobile). The application displays a camera preview, and upon a button press, it captures the current frame and performs OCR on it.

The key modification in this version is the replacement of the original Chinese text recognition model with a model trained for **Cyrillic** characters. The recognition model used is [cyrillic_PP-OCRv5_mobile_rec from Hugging Face](https://huggingface.co/PaddlePaddle/cyrillic_PP-OCRv5_mobile_rec), converted to the ncnn format.

After recognizing the text, the application performs a fuzzy string matching search against a local SQLite database of department names. This matching is powered by the Jaro-Winkler similarity algorithm to robustly handle minor OCR inaccuracies. If a sufficiently strong match is found, the application displays detailed information about the corresponding department and its staff.

![download](https://img.shields.io/github/downloads/nihui/ncnn-android-ppocrv5/total.svg)

## android apk file download
https://github.com/nihui/ncnn-android-ppocrv5/releases/latest

## how to build and run
### step1
https://github.com/Tencent/ncnn/releases

* Download ncnn-YYYYMMDD-android-vulkan.zip or build ncnn for android yourself
* Extract ncnn-YYYYMMDD-android-vulkan.zip into **app/src/main/jni** and change the **ncnn_DIR** path to yours in **app/src/main/jni/CMakeLists.txt**

### step2
https://github.com/nihui/opencv-mobile

* Download opencv-mobile-XYZ-android.zip
* Extract opencv-mobile-XYZ-android.zip into **app/src/main/jni** and change the **OpenCV_DIR** path to yours in **app/src/main/jni/CMakeLists.txt**

### step3
* Open this project with Android Studio, build it and enjoy!

## some notes
* Android ndk camera is used for best efficiency
* Crash may happen on very old devices for lacking HAL3 camera interface
* All models are manually modified to accept dynamic input shape
* Most small models run slower on GPU than on CPU, this is common
* FPS may be lower in dark environment because of longer camera exposure time

## screenshot
![](screenshot0.jpg)
![](screenshot1.jpg)

## guidelines for converting PPOCRv5 models

(Note: The project already includes a Cyrillic model. These are the original instructions for converting your own model.)

1. install paddleocr
```shell
pip install paddlepaddle==3.0.0
pip install paddleocr==3.0.0
paddlex --install paddle2onnx
```

2. test paddleocr and export onnx models
```shell
paddleocr ocr -i test.png
paddlex --paddle2onnx --paddle_model_dir ~/.paddlex/official_models/PP-OCRv5_mobile_det --onnx_model_dir PP-OCRv5_mobile_det
paddlex --paddle2onnx --paddle_model_dir ~/.paddlex/official_models/PP-OCRv5_mobile_rec --onnx_model_dir PP-OCRv5_mobile_rec
```

3. convert onnx models to ncnn with pnnx tool
```shell
pip install -U pnnx
pnnx PP-OCRv5_mobile_det.onnx inputshape=[1,3,320,320] inputshape2=[1,3,256,256]
pnnx PP-OCRv5_mobile_rec.onnx inputshape=[1,3,48,160] inputshape2=[1,3,48,256]
pnnx PP-OCRv5_server_det.onnx inputshape=[1,3,320,320] inputshape2=[1,3,256,256] fp16=0
pnnx PP-OCRv5_server_rec.onnx inputshape=[1,3,48,160] inputshape2=[1,3,48,256] fp16=0
```
