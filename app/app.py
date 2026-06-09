from flask import Flask, request, jsonify
from pymongo import MongoClient
from bson.objectid import ObjectId
from bson.errors import InvalidId

app = Flask(__name__)

# Conexión a MongoDB Atlas
chambitas = MongoClient(
    "mongodb+srv://chambitas_app:V1cto3N0Reprueb4s@empleos0.6zi2k1h.mongodb.net/?appName=Empleos0"
)

db = chambitas["Chambitas"]

# Colecciones
usuarios = db["usuarios"]
trabajos = db["trabajos"]
citas = db["citas"]

# ==========================================
# LOGIN USUARIO
# ==========================================
@app.route("/usuarios/login", methods=["POST"])
def login_usuario():
    datos = request.get_json()
    correo = datos.get("correo")
    password = datos.get("password")
    tipo = datos.get("tipo")

    usuario = usuarios.find_one({
        "correo": correo,
        "password": password
    })

    if usuario:
        if usuario["tipo"] == tipo:
            return jsonify({
                "mensaje": "inicia sesion",
                "tipo": usuario["tipo"],
                "usuario_id": str(usuario["_id"]),
                "correo": usuario["correo"]
            }), 200
        else:
            return jsonify({"mensaje": "tipo incorrecto"}), 403
    else:
        return jsonify({"mensaje": "incorrecto"}), 401

# ==========================================
# REGISTRAR USUARIO
# ==========================================
@app.route("/usuarios", methods=["POST"])
def registrar_usuario():
    data = request.get_json()
    usuario = {
        "nombre": data["nombre"],
        "password": data["password"],
        "correo": data["correo"],
        "tipo": data["tipo"]
    }
    usuarios.insert_one(usuario)
    return jsonify({"message": "Usuario registrado correctamente"}), 201

# ==========================================
# PUBLICAR TRABAJO
# ==========================================
@app.route("/trabajos", methods=["POST"])
def publicar_trabajo():
    data = request.get_json()
    trabajo = {
        "nombre_trabajo": data["nombre_trabajo"],
        "descripcion": data["descripcion"],
        "turno": data["turno"],
        "categoria": data["categoria"],
        "empresa": data["empresa"],
        "fechas_disponibles": data.get("fechas_disponibles", []),
        "empleador_id": ObjectId(data["empleador_id"])
    }
    trabajos.insert_one(trabajo)
    return jsonify({"message": "Trabajo publicado correctamente"}), 201

# ==========================================
# MOSTRAR TODOS LOS TRABAJOS
# ==========================================
@app.route("/trabajos", methods=["GET"])
def obtener_trabajos():
    lista = []
    for trabajo in trabajos.find({
        "fechas_disponibles": {"$exists": True, "$ne": []}  # 👈 filtro agregado
    }):
        lista.append({
            "id": str(trabajo["_id"]),
            "nombre_trabajo": trabajo["nombre_trabajo"],
            "descripcion": trabajo["descripcion"],
            "turno": trabajo["turno"],
            "categoria": trabajo["categoria"],
            "empresa": trabajo["empresa"],
            "fechas_disponibles": trabajo.get("fechas_disponibles", []),
            "empleador_id": str(trabajo.get("empleador_id", ""))
        })
    return jsonify(lista)

# ==========================================
# OBTENER TRABAJOS POR CATEGORIA
# ==========================================
@app.route("/trabajos/categoria/<categoria>", methods=["GET"])
def obtener_trabajos_por_categoria(categoria):
    lista = []
    resultados = trabajos.find({
        "categoria": {"$regex": f"^{categoria}$", "$options": "i"},
        "fechas_disponibles": {"$exists": True, "$ne": []}  # 👈 filtro agregado
    })
    for trabajo in resultados:
        lista.append({
            "id": str(trabajo["_id"]),
            "nombre_trabajo": trabajo["nombre_trabajo"],
            "descripcion": trabajo["descripcion"],
            "turno": trabajo["turno"],
            "categoria": trabajo["categoria"],
            "empresa": trabajo["empresa"],
            "fechas_disponibles": trabajo.get("fechas_disponibles", []),
            "empleador_id": str(trabajo.get("empleador_id", ""))
        })
    return jsonify(lista)

# ==========================================
# LIMPIAR TRABAJOS SIN FECHAS
# ==========================================
@app.route("/trabajos/limpiar", methods=["POST"])
def limpiar_trabajos_sin_fechas():
    resultado = trabajos.update_many(
        {"fechas_disponibles": []},   # condición: array vacío
        {"$unset": {"fechas_disponibles": ""}}  # acción: quitar el campo
    )
    return jsonify({
        "message": "Limpieza realizada",
        "modificados": resultado.modified_count
    }), 200


# ==========================================
# CREAR CITA
# ==========================================

# CREAR CITA
# El usuario manda: descripcion, correo, usuario_id, trabajo_id, fecha_disponible
# Se liga automáticamente: empleador_id desde el documento de trabajo

@app.route("/citas", methods=["POST"])
def crear_cita():
    data = request.get_json()

    # Campos que ingresa el usuario
    if not data or "descripcion" not in data or "correo" not in data or \
       "usuario_id" not in data or "trabajo_id" not in data or "fecha_disponible" not in data:
        return jsonify({"message": "Faltan campos requeridos"}), 400

    # Convertir IDs a ObjectId
    try:
        usuario_id = ObjectId(data["usuario_id"])
        trabajo_id = ObjectId(data["trabajo_id"])
    except InvalidId:
        return jsonify({"message": "ID inválido"}), 400

    descripcion     = data["descripcion"]
    correo          = data["correo"]
    fecha_disponible = data["fecha_disponible"]

    # Verificar que el trabajo exista
    trabajo = trabajos.find_one({"_id": trabajo_id})
    if not trabajo:
        return jsonify({"message": "Trabajo no encontrado"}), 404

    # Verificar que la fecha esté disponible en el trabajo
    if fecha_disponible not in trabajo.get("fechas_disponibles", []):
        return jsonify({"message": "Horario no disponible"}), 400

    # Ligar empleador_id automáticamente desde el documento de trabajo
    empleador_id = trabajo.get("empleador_id")

    # Crear documento de cita
    nueva_cita = {
        "descripcion":      descripcion,
        "correo":           correo,
        "usuario_id":       usuario_id,
        "trabajo_id":       trabajo_id,
        "fecha_disponible": fecha_disponible,
        "empleador_id":     empleador_id       # ligado automáticamente
    }

    resultado = citas.insert_one(nueva_cita)

    # Eliminar la fecha usada del array de fechas_disponibles en el trabajo
    trabajos.update_one(
        {"_id": trabajo_id},
        {"$pull": {"fechas_disponibles": fecha_disponible}}
    )

    return jsonify({
        "message": "Cita creada correctamente",
        "id_cita": str(resultado.inserted_id)
    }), 201

# ==========================================
# OBTENER CITAS POR USUARIO
# ==========================================
@app.route("/citas/usuario/<id_usuario>", methods=["GET"])
def obtener_citas_por_usuario(id_usuario):
    try:
        usuario_oid = ObjectId(id_usuario)
    except InvalidId:
        return jsonify({"message": "ID de usuario inválido"}), 400

    lista_citas = []
    for cita in citas.find({"usuario_id": usuario_oid}):
        lista_citas.append({
            "id": str(cita["_id"]),
            "descripcion": cita["descripcion"],
            "correo": cita["correo"],
            "usuario_id": str(cita["usuario_id"]),
            "trabajo_id": str(cita["trabajo_id"]),
            "fecha_disponible": cita["fecha_disponible"],
            "empleador_id": str(cita["empleador_id"])
        })
    return jsonify(lista_citas)

# ==========================================
# OBTENER CITAS POR EMPLEADOR
# ==========================================
@app.route("/citas/empleador/<id_empleador>", methods=["GET"])
def obtener_citas_por_empleador(id_empleador):
    try:
        empleador_oid = ObjectId(id_empleador)
    except InvalidId:
        return jsonify({"message": "ID de empleador inválido"}), 400

    lista_citas = []
    for cita in citas.find({"empleador_id": empleador_oid}):
        lista_citas.append({
            "id": str(cita["_id"]),
            "descripcion": cita["descripcion"],
            "correo": cita["correo"],
            "usuario_id": str(cita["usuario_id"]),
            "trabajo_id": str(cita["trabajo_id"]),
            "fecha_disponible": cita["fecha_disponible"],
            "empleador_id": str(cita["empleador_id"])
        })
    return jsonify(lista_citas)

# ==========================================
# MAIN
# ==========================================
if __name__ == "__main__":
    print(app.url_map)
    app.run(host="0.0.0.0", port=5000, debug=True, use_reloader=False)
