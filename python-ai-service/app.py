from io import BytesIO
import base64

import cv2
import numpy as np
from flask import Flask, jsonify, request
from PIL import Image, ImageEnhance


app = Flask(__name__)
app.config['JSON_AS_ASCII'] = False
app.config['JSONIFY_MIMETYPE'] = 'application/json;charset=utf-8'


@app.get("/health")
def health():
    return jsonify({"message": "python ai service ok"})


@app.post("/analyze")
def analyze():
    if "file" not in request.files:
        return jsonify({"detail": "请上传图片文件"}), 400

    file_storage = request.files["file"]
    image, processed_bytes = preprocess_image(file_storage)
    result = analyze_locally(image)
    result["processed_image_base64"] = base64.b64encode(processed_bytes).decode("utf-8")
    return jsonify(result)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8001, debug=True)
