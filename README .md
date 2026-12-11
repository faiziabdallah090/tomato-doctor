# 🍅 Tomato Doctor — Tomato Disease Detection

An Android app (Kotlin + Jetpack Compose) that detects diseases on **tomato fruits** using
artificial intelligence. It works **offline**, with a YOLOv8n model in ONNX format bundled
inside the app.

## Features
- Live detection with the camera (CameraX): boxes drawn around the fruits and a counter
  (healthy / diseased / total)
- Analysis of an image picked from the phone gallery
- Local scan history: date, time, detected diseases and a thumbnail; a single scan or the whole
  history can be deleted
- A detail page for each disease: overview, symptoms, causes and advice
- English user interface

> The treatment advice shown in the app is general and for information only.
> It does not replace the advice of an agricultural engineer.

## Supported diseases (8 classes)
Anthracnose, Blossom End Rot, Cracking, Early Blight, Fruitworm, Healthy, Late Blight, Mold

## Project structure
```
app/src/main/java/com/tomatoai/app/   app source code
app/src/main/assets/best.onnx         detection model
training/fruit/                       training, evaluation and dataset sample
training/make_sample.py               script that creates the dataset sample
```

## Build and run
1. Open the project in Android Studio.
2. Make sure `best.onnx` is present in `app/src/main/assets/`.
3. Run the app on a phone with Android 8.0 (API 26) or newer, or build an APK from the Build menu.

## Training data

- **Source:** Naboni, S. B., Wasif, W. H., Saleh, S., Hossain, M. S., Rahman, A., Nur, K.,
  Rahat, T., Parvin, S. (2025). "TFDD: A High-Quality Image Dataset for Accurate Tomato Fruit
  Disease Detection and Classification". Mendeley Data.
  DOI: 10.17632/ktfnhjspjn.3 — https://data.mendeley.com/datasets/ktfnhjspjn
- **License:** CC BY 4.0 — https://creativecommons.org/licenses/by/4.0/
- **Number of images:** 682 (595 train / 58 validation / 29 test). The dataset contains
  288 original images; the training images were tripled by data augmentation (rotation,
  brightness, etc.), according to the dataset description.
- **Format:** YOLO, 640×640 images with bounding boxes
- **Full dataset:** available at the Mendeley link above
- **Sample in this repository:** `training/fruit/dataset_sample` (unmodified copy,
  partial subset only — see `DATASET_LICENSE.txt`)
- **Sampling script:** `training/make_sample.py`

## Evaluation results

- Model: YOLOv8n — configured epochs: 100 — image size: 640
- Validation set (58 images): mAP50 = 0.914, mAP50-95 = 0.594,
  precision = 0.886, recall = 0.898
- Test set (29 images): mAP50 = 0.942, mAP50-95 = 0.657,
  precision = 0.966, recall = 0.868
- Full outputs (confusion matrices, PR curves, sample predictions): `training/fruit/results`
- Original training notebook: `training/fruit/train_fruit_model.ipynb`
- Evaluation notebook: `training/fruit/evaluate_fruit_model.ipynb`

### Model limitations
The test set is very small (29 images, 2 to 6 objects per class), so the numbers are
approximate and may differ on photos from other fields or other lighting conditions.

## License
To be defined: add a `LICENSE` file and state its type here.
