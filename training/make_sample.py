import random, shutil, os, glob

SRC = SRC = r"C:\Users\STS\Downloads\TFDD"
DST = r"D:\Tomato-AI\training\fruit\dataset_sample"
N = 30

random.seed(0)
total = 0
for split in ["train", "valid", "val", "test"]:
    imgs = glob.glob(os.path.join(SRC, split, "images", "*"))
    if not imgs:
        continue
    print(split, ":", len(imgs), "images")
    total += len(imgs)
    os.makedirs(os.path.join(DST, split, "images"), exist_ok=True)
    os.makedirs(os.path.join(DST, split, "labels"), exist_ok=True)
    for p in random.sample(imgs, min(N, len(imgs))):
        name = os.path.splitext(os.path.basename(p))[0]
        shutil.copy(p, os.path.join(DST, split, "images"))
        lbl = os.path.join(SRC, split, "labels", name + ".txt")
        if os.path.exists(lbl):
            shutil.copy(lbl, os.path.join(DST, split, "labels"))

y = os.path.join(SRC, "data.yaml")
if os.path.exists(y):
    shutil.copy(y, DST)

print("Total:", total, "images")
print("Sample created in:", DST)