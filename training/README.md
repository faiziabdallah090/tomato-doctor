# Training

`train_tomato_leaf_yolo.ipynb` — Colab notebook that downloads a YOLO-format tomato leaf dataset
(Roboflow Universe or a zip from Drive), maps class names to the app's names, trains YOLO11,
validates, and exports `leaf_model.onnx` in the format the app expects (`[1, 4+nc, 8400]`).

Before committing the notebook: make sure `ROBOFLOW_API_KEY` is empty.
