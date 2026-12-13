#!/usr/bin/env python3
"""Prueba dinámica de las reglas de Firestore publicadas, usando la API REST.

Crea dos usuarios anónimos temporales, intenta operaciones permitidas y prohibidas,
y al final borra el documento y los usuarios de prueba.
Uso: python3 scripts/prueba_reglas.py
"""
import json
import pathlib
import sys
import urllib.error
import urllib.request

config = json.loads((pathlib.Path(__file__).parent.parent / "app" / "google-services.json").read_text())
PROYECTO = config["project_info"]["project_id"]
LLAVE = config["client"][0]["api_key"][0]["current_key"]
BASE = f"https://firestore.googleapis.com/v1/projects/{PROYECTO}/databases/(default)/documents"
AUTH = "https://identitytoolkit.googleapis.com/v1/accounts"


def pedir(metodo, url, cuerpo=None, token=None):
    peticion = urllib.request.Request(url, method=metodo, headers={"Content-Type": "application/json"})
    if token:
        peticion.add_header("Authorization", f"Bearer {token}")
    datos = None if cuerpo is None else json.dumps(cuerpo).encode()
    try:
        with urllib.request.urlopen(peticion, datos, timeout=20) as respuesta:
            return respuesta.status, json.loads(respuesta.read() or b"{}")
    except urllib.error.HTTPError as error:
        return error.code, json.loads(error.read() or b"{}")


def documento(uid, nombre="Prueba de reglas", tipo="Construir", racha=0):
    return {"fields": {
        "uid": {"stringValue": uid},
        "nombre": {"stringValue": nombre},
        "tipo": {"stringValue": tipo},
        "categoria": {"stringValue": "Salud"},
        "icono": {"stringValue": "💧"},
        "completadoHoy": {"booleanValue": False},
        "racha": {"integerValue": str(racha)},
    }}


fallos = []


def esperar(descripcion, esperado, obtenido):
    correcto = esperado == obtenido
    if not correcto:
        fallos.append(descripcion)
    print(f"{'OK ' if correcto else 'MAL'}  HTTP {obtenido} (esperado {esperado})  {descripcion}")


def usuario_anonimo():
    estado, datos = pedir("POST", f"{AUTH}:signUp?key={LLAVE}", {"returnSecureToken": True})
    if estado != 200:
        sys.exit(f"No se pudo iniciar sesión anónima: {datos.get('error', {}).get('message')}")
    return datos["localId"], datos["idToken"]


esperar("Leer la colección sin sesión", 403, pedir("GET", f"{BASE}/habitos")[0])

usuarios = []
creado = None
try:
    usuarios.append(usuario_anonimo())
    usuarios.append(usuario_anonimo())
    (uid_a, token_a), (uid_b, token_b) = usuarios

    estado, datos = pedir("POST", f"{BASE}/habitos", documento(uid_a), token_a)
    esperar("Crear un hábito válido propio", 200, estado)
    if estado == 200:
        creado = "https://firestore.googleapis.com/v1/" + datos["name"]

    casos = [
        ("Crear con nombre de 41 caracteres", documento(uid_a, nombre="a" * 41)),
        ("Crear con nombre vacío", documento(uid_a, nombre="")),
        ("Crear con tipo inválido", documento(uid_a, tipo="Otro")),
        ("Crear con racha negativa", documento(uid_a, racha=-1)),
        ("Crear a nombre de otro usuario", documento(uid_b)),
    ]
    for descripcion, cuerpo in casos:
        esperar(descripcion, 403, pedir("POST", f"{BASE}/habitos", cuerpo, token_a)[0])

    if creado:
        esperar("El dueño consulta su hábito", 200, pedir("GET", creado, token=token_a)[0])
        esperar("Otro usuario intenta leerlo", 403, pedir("GET", creado, token=token_b)[0])
        esperar("Otro usuario intenta modificarlo", 403, pedir("PATCH", creado, documento(uid_b), token_b)[0])
        esperar("Otro usuario intenta borrarlo", 403, pedir("DELETE", creado, token=token_b)[0])
        esperar("El dueño lo actualiza", 200, pedir("PATCH", creado, documento(uid_a, racha=1), token_a)[0])
        estado = pedir("DELETE", creado, token=token_a)[0]
        esperar("El dueño lo borra", 200, estado)
        if estado == 200:
            creado = None
finally:
    if creado and usuarios:
        pedir("DELETE", creado, token=usuarios[0][1])
    for _, token in usuarios:
        pedir("POST", f"{AUTH}:delete?key={LLAVE}", {"idToken": token})

print("\nRESULTADO:", "todas las reglas se cumplen" if not fallos else f"{len(fallos)} caso(s) no coinciden")
sys.exit(1 if fallos else 0)
