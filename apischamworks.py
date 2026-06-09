#!/usr/bin/env python3
from flask import Flask, request, jsonify
from pymongo import MongoClient
import os

# Opcional: bcrypt para hashing de contraseñas
try:
    import bcrypt
    HAS_BCRYPT = True
except Exception:
    HAS_BCRYPT = False

app = Flask(__name__)

# Conexión a MongoDB (mejor usar variables de entorno)
MONGO_URI = os.getenv(
    "MONGO_URI",
    "mongodb+srv://chambitas_app:V1cto3N0Reprueb4s@empleos0.6zi2k1h.mongodb.net/?appName=Empleos0"
)
client = MongoClient(MONGO_URI)
db = client["Chambitas"]
usuarios_col = db["usuarios"]

# ==========================================
# LOGIN USUARIO
# ==========================================
@app.route("/usuarios/login", methods=["POST"])
def login_usuario():
    datos = request.get_json(silent=True) or {}
    correo = datos.get("correo")
    password = datos.get("password")

    if not correo or not password:
        return jsonify({"mensaje": "Datos incompletos"}), 400

    usuario = usuarios_col.find_one({"correo": correo})
    if not usuario:
        return jsonify({"mensaje": "incorrecto"}), 401

    stored_password = usuario.get("password")
    autenticado = False

    if isinstance(stored_password, str) and stored_password:
        if HAS_BCRYPT:
            try:
                autenticado = bcrypt.checkpw(password.encode("utf-8"), stored_password.encode("utf-8"))
            except Exception:
                autenticado = (password == stored_password)
        else:
            autenticado = (password == stored_password)

    if autenticado:
        return jsonify({"mensaje": "inicia sesion"}), 200
    else:
        return jsonify({"mensaje": "incorrecto"}), 401

# ==========================================
# REGISTRAR USUARIO
# ==========================================
@app.route("/usuarios", methods=["POST"])
def registrar_usuario():
    data = request.get_json(silent=True) or {}
    nombre = data.get("nombre")
    password = data.get("password")
    correo = data.get("correo")
    tipo = data.get("tipo")

    if not all([nombre, password, correo, tipo]):
        return jsonify({"mensaje": "Datos incompletos"}), 400

    if usuarios_col.find_one({"correo": correo}):
        return jsonify({"mensaje": "Correo ya registrado"}), 409

    if HAS_BCRYPT:
        try:
            hashed = bcrypt.hashpw(password.encode("utf-8"), bcrypt.gensalt()).decode("utf-8")
        except Exception:
            hashed = password
    else:
        hashed = password

    usuario = {
        "nombre": nombre,
        "password": hashed,
        "correo": correo,
        "tipo": tipo
    }

    usuarios_col.insert_one(usuario)
    return jsonify({"message": "Usuario registrado correctamente"}), 201

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5001, debug=True)
