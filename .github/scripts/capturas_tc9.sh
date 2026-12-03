#!/usr/bin/env bash
# Ejecuta el TC9 en el emulador y toma las capturas reales de la lista y del error.
set -x
mkdir -p capturas-tc9
ADB=adb

toca_texto() {
  local texto="$1"
  for intento in 1 2 3 4 5; do
    $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml ui.xml >/dev/null 2>&1
    coords=$(python3 - "$texto" <<'PY'
import sys, re, xml.etree.ElementTree as ET
t = sys.argv[1]
try:
    r = ET.parse('ui.xml').getroot()
except Exception:
    sys.exit(0)
for n in r.iter('node'):
    if n.get('text') == t:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
PY
)
    if [ -n "$coords" ]; then $ADB shell input tap $coords; return 0; fi
    $ADB shell input swipe 540 1600 540 900 300
    sleep 2
  done
  echo "No se encontró el texto: $texto"; return 1
}

$ADB wait-for-device
$ADB install -r TC9/app/build/outputs/apk/debug/app-debug.apk
$ADB shell am start -n cr.ac.monkeystore.tc9/cr.ac.monkeystore.movil.ui.LoginActivity
sleep 10
$ADB shell input keyevent 111
toca_texto "Ver catálogo de franquicias"
sleep 4
toca_texto "Cargar catálogo"
sleep 8
$ADB exec-out screencap -p > capturas-tc9/2-lista-en-la-app.png

# Paso 7: se detiene la API y se vuelve a cargar
pkill -f "TheMonkeyStore.Movil.Api" || true
sleep 4
curl -s -o /dev/null -w "API detenida, codigo: %{http_code}\n" http://localhost:5080/api/franquicias || true
toca_texto "Cargar catálogo"
sleep 20
$ADB exec-out screencap -p > capturas-tc9/3-error-api-detenida.png
$ADB logcat -d -s MonkeyStore.Listado > capturas-tc9/bitacora-logcat.txt || true
ls -la capturas-tc9
