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

## Quick start for reviewers

### Option A — install the APK (fastest, no Android Studio needed)
1. Open the **Releases** section of this repository (right-hand side of the home page) and download
   `tomato-doctor-v1.0.apk` from the latest release.
2. Copy it to an Android phone (Android 8.0 or newer) and open it. Allow **Install unknown apps**
   if the phone asks. If Google Play Protect shows a warning, choose **Install anyway**
   (the APK is signed with a debug key because the app is not published on Google Play).
3. Open the app and grant the camera permission.

### Option B — build from source
1. Click **Code › Download ZIP** (or run `git clone https://github.com/faiziabdallah090/tomato-doctor.git`).
2. Open the folder in a recent version of Android Studio (the project uses Android SDK 37, minSdk 26)
   and wait for the Gradle sync to finish (internet access is needed once to download dependencies).
3. Connect a phone with USB debugging enabled (or start an emulator) and press **Run**.

### Things to try
- **Offline use:** switch on airplane mode; the app still works because the model runs on the device.
- **Image scan:** take pictures from `training/fruit/dataset_sample/test/images`, open them on a screen
  or copy them to the phone, and use **SELECT IMAGE**. The expected classes are in the matching
  `.txt` files under `training/fruit/dataset_sample/test/labels` (the first number of each line is the
  class id: 0 Anthracnose, 1 Blossom End Rot, 2 Cracking, 3 Early Blight, 4 Fruitworm, 5 Healthy,
  6 Late Blight, 7 Mold).
- **Live camera:** point the camera at a sample image shown on a screen; boxes and counters appear.
- **History:** save a scan, open **SAVED SCANS**, check the thumbnail and disease list, delete an entry.
- **Disease pages:** tap a disease name (home screen, scan result or history) to open its detail page.

## How to verify the model results
- The saved outputs of the evaluation are in `training/fruit/results` (`metrics.json`, confusion
  matrices, PR curves, prediction examples). The numbers in the **Evaluation results** section below come from there.
- `training/fruit/evaluate_fruit_model.ipynb` keeps its outputs, so it can be read without running it.
- To **re-run the evaluation** (about 5 minutes on a free Colab GPU):
  1. Download the dataset from the Mendeley link above and keep the file `TFDD.zip`.
  2. Download `training/fruit/model/best.pt` from this repository.
  3. Open the evaluation notebook in Google Colab, upload both files when asked and run all cells.
     The notebook checks that the model classes match the dataset classes, and that the exported ONNX
     output has the shape `[1, 12, 8400]` expected by the app.
- `training/fruit/train_fruit_model.ipynb` is the original training notebook.
- The app bundles `app/src/main/assets/best.onnx`, exported from the checkpoint
  `training/fruit/model/best.pt`; the detection code is in
  `app/src/main/java/com/tomatoai/app/TomatoYoloDetector.kt`.

## About the disease information
The descriptions, causes and advice shown in the app are general summaries written for awareness.
They are not a diagnosis and do not replace an agricultural engineer or local extension services,
especially when choosing pesticides.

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
See **Quick start for reviewers** above (Option A: APK, Option B: build from source).
The detection model must be present at `app/src/main/assets/best.onnx`.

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
