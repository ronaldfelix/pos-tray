# WebPOSprinter — Print Agent

Agente de impresión local para impresoras POS (punto de venta) que expone un servidor HTTP para recibir trabajos de impresión en formato raw desde aplicaciones web.

---

## Descripción

WebPOSprinter es una aplicación de escritorio Java que se ejecuta en segundo plano como icono en la bandeja del sistema (system tray) de Windows. Expone un endpoint HTTP local al que una aplicación web puede enviar datos raw (ESC/POS u otro protocolo) para imprimirlos directamente en una impresora POS conectada al equipo.

---

## Características

- ✅ Servidor HTTP local liviano (sin dependencias de servidor externo).
- ✅ Icono en la bandeja del sistema con menú de configuración.
- ✅ Autenticación mediante clave API (`X-Key` header).
- ✅ Control de origen (CORS) configurable por host.
- ✅ Soporte para envío de datos raw en **binario** o **Base64 + JSON**.
- ✅ Configuración persistente en archivo `config.json`.
- ✅ Compatible con impresoras que usen el protocolo ESC/POS (ej. Epson TM-T).

---

## Requisitos

| Requisito | Versión mínima |
|-----------|----------------|
| Java JDK  | 17             |
| Maven     | 3.6+           |
| SO        | Windows        |

---

## Instalación y compilación

```bash
# Clonar o descomprimir el proyecto
cd WebPOSprinter

# Compilar y empaquetar con Maven
mvn clean package
```

El JAR ejecutable se generará en:

```
target/print-agent-1.0-shaded.jar
```

### Generar la distribución portable (PrintAgent)

Una vez compilado, ejecuta el siguiente comando para generar la carpeta `PrintAgent/` con el runtime de Java embebido:

```bash
jpackage --input target --name PrintAgent --main-jar print-agent-1.0-shaded.jar --main-class org.spx.App --type app-image --app-version 1.0.0
```

> **Nota:** `jpackage` está incluido en el JDK 17+. Asegúrate de que el JDK esté en el `PATH` antes de ejecutarlo.

El resultado será una carpeta `PrintAgent/` lista para distribuir y ejecutar sin necesidad de tener Java instalado en el equipo destino.

---

## Uso

### Ejecutar directamente con Java

```bash
java -jar target/print-agent-1.0-shaded.jar
```

Al iniciarse, el agente:
1. Carga (o crea) el archivo `config.json`.
2. Levanta el servidor HTTP en el puerto configurado.
3. Muestra un icono en la bandeja del sistema.

### Uso del compilado (PrintAgent)

Al compilarlo con el comando de este README, se genera una carpeta `PrintAgent/` con un ejecutable listo para usar:
- Nota: Toda la carpeta es necesaria y es portable, puedes copiarla a cualquier equipo con Windows y ejecutarla sin necesidad de instalar Java.
```
PrintAgent\PrintAgent.exe --> Ejecuta este para correr el agent
```

---

## Configuración

La configuración se guarda en `config.json` en el directorio de trabajo:

```json
{
  "host": "localhost",
  "port": 18000,
  "apiKey": "1234"
}
```

| Campo    | Descripción                                           | Default     |
|----------|-------------------------------------------------------|-------------|
| `host`   | Host permitido para solicitudes CORS                  | `localhost` |
| `port`   | Puerto en el que escucha el servidor HTTP             | `18000`     |
| `apiKey` | Clave de autenticación requerida en el header `X-Key` | `1234`      |

También puedes cambiar estos valores en tiempo de ejecución desde el menú del icono en la bandeja del sistema:

- **Configurar Host** — cambia el host permitido.
- **Configurar Puerto** — cambia el puerto y reinicia el servidor.
- **Configurar Clave** — cambia la clave API.
- **Salir** — detiene el agente.

---

## API HTTP

### `POST /raw`

Envía datos de impresión raw a la impresora.

**Headers requeridos:**

| Header         | Descripción                              |
|----------------|------------------------------------------|
| `X-Key`        | Clave API configurada                    |
| `Origin`       | Debe coincidir con el host permitido     |
| `Content-Type` | `application/octet-stream` o `application/json` |

**Opción 1 — Datos binarios (octet-stream):**

```http
POST http://localhost:18000/raw
Content-Type: application/octet-stream
X-Key: 1234

<bytes raw ESC/POS>
```

**Opción 2 — Base64 en JSON:**

```http
POST http://localhost:18000/raw
Content-Type: application/json
X-Key: 1234

{"data": "<base64 de los bytes ESC/POS>"}
```

**Respuesta exitosa:**

```
HTTP 200 OK
Body: OK
```

**Códigos de error:**

| Código | Causa                                       |
|--------|---------------------------------------------|
| `401`  | Clave API incorrecta o ausente              |
| `403`  | El origen no coincide con el host permitido |
| `405`  | Método HTTP no permitido (solo POST)        |

---

## Estructura del proyecto
- Nota: Se pueden generar archivos extra como `config.json` o `dependency-reduced-pom.xml`, pero la estructura principal del proyecto es la siguiente:
```
WebPOSprinter/
├── src/
│   └── main/java/org/spx/
│       ├── App.java          # Punto de entrada principal
│       ├── Config.java       # Carga y guarda config.json
│       ├── PrintServer.java  # Servidor HTTP y manejo de solicitudes
│       ├── Printer.java      # Envío de datos raw a la impresora
│       └── TrayApp.java      # Icono y menú en la bandeja del sistema
├── config.json               # Configuración (se crea automáticamente)
├── pom.xml                   # Configuración Maven
└── PrintAgent/               # Distribución compilada lista para usar
    ├── PrintAgent.exe
    ├── config.json
    └── app/
        └── print-agent-1.0-shaded.jar
```

---

## Dependencias

| Librería           | Versión | Uso                             |
|--------------------|---------|----------------------------------|
| `jackson-databind` | 2.16.1  | Serialización de `config.json`  |

---

## Notas

- El nombre de la impresora está configurado como `"TM-T"` en `PrintServer.java`. Si la impresora tiene un nombre diferente, cambiala a uno exacto o sus iniciales, por ejemplo:
- Si la impresora se llama "TM-T20", puedes usar: `TM-T20` o simplemente `TM-T`, etc si no hay otras impresoras con ese prefijo. Ya que reconoce el nombre de la impresora y la envía directamente, no es necesario configurar nada más para que funcione. 
- Solo asegúrate de que el nombre coincida con el que Windows muestra en la lista de impresoras instaladas.
  ```java
  Printer.sendRawToPrinter("TM-T", raw);
  ```
- La aplicación requiere que Java 17 esté disponible en el sistema. La distribución en `PrintAgent/` incluye un runtime Java embebido.

---

## Licencia

Uso libre, tray liviano, disfrutalo.

By @Aref 2026