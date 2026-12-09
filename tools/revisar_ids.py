# Busca ids repetidos entre un layout y los layouts que incluye: ViewBinding tomaría el primero y fallaría sin avisar.
# Uso: py revisar_ids.py <carpeta res/layout>
import glob
import os
import re
import sys

carpeta = sys.argv[1]
ids, incluidos = {}, {}
for ruta in glob.glob(os.path.join(carpeta, "*.xml")):
    nombre = os.path.basename(ruta)[:-4]
    texto = open(ruta, encoding="utf-8").read()
    ids[nombre] = set(re.findall(r'android:id="@\+id/(\w+)"', texto))
    incluidos[nombre] = re.findall(r'layout="@layout/(\w+)"', texto)


def todos(nombre, vistos=()):
    resultado = set(ids.get(nombre, ()))
    for hijo in incluidos.get(nombre, ()):
        if hijo not in vistos:
            resultado |= todos(hijo, vistos + (nombre,))
    return resultado


choques = 0
for nombre in sorted(ids):
    for hijo in incluidos[nombre]:
        comunes = ids[nombre] & todos(hijo)
        if comunes:
            choques += 1
            print(f"{nombre} <- {hijo}: {sorted(comunes)}")
print("Sin choques" if choques == 0 else f"{choques} choques")
