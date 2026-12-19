# DSS SHOP – Aplicación de compras Android

## 1. Descripción del proyecto

DSS SHOP es una aplicación móvil de compras desarrollada para Android utilizando Java. Permite consultar un catálogo de productos, añadir productos a un carrito, realizar pedidos y consultar la ubicación de una tienda mediante un mapa.

La aplicación se comunica con un backend desarrollado con Spring Boot mediante una API REST. Además, incorpora un apartado de administración que permite gestionar los productos del catálogo mediante autenticación.

### Funcionalidades principales

- Consulta del catálogo de productos.
- Añadir y eliminar productos del carrito.
- Cálculo automático del importe total del carrito.
- Realización y confirmación de pedidos.
- Visualización de la ubicación de la tienda en un mapa.
- Consulta de la ubicación del usuario, previa concesión de permisos.
- Inicio de sesión para administradores.
- Creación, modificación y eliminación de productos.
- Control de acceso a las operaciones de administración.

## 2. Tecnologías y dependencias utilizadas

### Tecnologías principales

- **Java:** lenguaje de programación utilizado para desarrollar la aplicación Android.
- **Android Studio:** entorno de desarrollo.
- **Spring Boot:** framework utilizado para desarrollar el backend.
- **REST API:** comunicación entre la aplicación Android y el servidor.
- **Retrofit:** biblioteca utilizada para realizar peticiones HTTP desde Android.
- **Gson:** biblioteca utilizada para convertir objetos Java a JSON y viceversa.
- **MapLibre:** biblioteca utilizada para integrar el mapa en la aplicación.
- **OpenFreeMap:** proveedor del estilo cartográfico utilizado por el mapa.

### Dependencias Android

Las principales dependencias utilizadas en el módulo `app` son:

| Dependencia | Descripción |
|---|---|
| AndroidX AppCompat | Compatibilidad con componentes de Android. |
| AndroidX Activity KTX | Funcionalidades adicionales para actividades. |
| ConstraintLayout | Organización de elementos de las interfaces. |
| Material Components | Componentes visuales de Material Design. |
| RecyclerView | Visualización de listas de productos. |
| Retrofit 2.11.0 | Comunicación HTTP con el backend. |
| Gson Converter 2.11.0 | Conversión de respuestas JSON a objetos Java. |
| MapLibre Android SDK 13.6.1 | Integración de mapas. |
| JUnit | Desarrollo de pruebas unitarias. |
| Espresso | Soporte para pruebas instrumentadas de interfaz. |

## 3. Instalación y ejecución

### Requisitos previos

Para ejecutar el proyecto se necesita:

- Android Studio.
- JDK compatible con la configuración del proyecto (Java 11).
- Un emulador Android o un dispositivo físico.
- El backend Spring Boot.
- Gradle, incluido mediante el Gradle Wrapper del proyecto.

### 3.1. Obtener el proyecto

Clonar el repositorio:

```bash
git clone URL_DEL_REPOSITORIO
```

Abrir Android Studio y seleccionar la carpeta `DSS_Pract3`.

Esperar a que Gradle sincronice las dependencias del proyecto.

### 3.2. Iniciar el backend

La aplicación necesita que el backend Spring Boot esté ejecutándose para consultar los productos y realizar las operaciones disponibles.

Iniciar el backend desde el entorno de desarrollo o mediante el mecanismo de ejecución configurado en su proyecto.

El servidor debe estar disponible en el puerto `8081`.

### 3.3. Configurar la dirección del servidor

En la clase `ApiClient.java` se establece la dirección base de la API:

```java
private static final String BASE_URL =
        "http://10.0.2.2:8081/";
```

La dirección `10.0.2.2` permite que el emulador Android acceda al servidor que se está ejecutando en el ordenador.

Si se utiliza un dispositivo físico, será necesario sustituir esta dirección por la dirección IP local del ordenador, siempre que ambos dispositivos estén conectados a la misma red.

### 3.4. Ejecutar la aplicación

1. Abrir el proyecto en Android Studio.
2. Esperar a que finalice la sincronización de Gradle.
3. Iniciar el backend Spring Boot.
4. Seleccionar un emulador o dispositivo Android.
5. Pulsar el botón **Run** de Android Studio.

También se puede generar el APK de depuración desde Android Studio o ejecutando:

```bash
gradlew assembleDebug
```

El APK generado se encuentra en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 4. Estructura de carpetas y organización del código

El código fuente de la aplicación se encuentra organizado dentro del paquete:

`es.ugr.dss.dssshop`

La estructura principal del módulo Android es la siguiente:

```text
DSS_Pract3/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── es/ugr/dss/dssshop/
│   │   │   │       ├── api/
│   │   │   │       │   ├── ApiClient.java
│   │   │   │       │   ├── ProductApi.java
│   │   │   │       │   ├── OrderApi.java     
│   │   │   │       │   └── AdminProductApi.java
│   │   │   │       │
│   │   │   │       ├── model/
│   │   │   │       │   ├── Order.java
│   │   │   │       │   ├── ShoppingCart.java
│   │   │   │       │   └── Product.java
│   │   │   │       │
│   │   │   │       ├── MainActivity.java
│   │   │   │       ├── CartActivity.java
│   │   │   │       ├── MapsActivity.java
│   │   │   │       ├── AdminActivity.java
│   │   │   │       └── AdminSession.java
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │        ├── activity_admin.xml
│   │   │   │        ├── activity_cart.xml
│   │   │   │        ├── activity_main.xml   
│   │   │   │        ├── activity_maps.xml
│   │   │   │        ├── dialog_store_info.xml 
│   │   │   │        ├── item_admin_product.xml 
│   │   │   │        ├── item_cart.xml 
│   │   │   │        └── item_product.xml
│   │   │   │   ├── drawable/
│   │   │   │   ├── mipmap/
│   │   │   │   └── values/
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   │   └── java/es/ugr/dss/dssshop/
│   │   │       ├── ProductTest.java
│   │   │       └── AdminSessionTest.java
│   │   │
│   │   └── androidTest/
│   │
│   ├── build.gradle.kts
│   └── ...
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

*Nota: la estructura muestra los principales archivos y directorios del proyecto; se han omitido algunos archivos auxiliares para facilitar su lectura.*

### Organización del código

- **api:** contiene las interfaces de Retrofit encargadas de realizar las peticiones HTTP al backend y la configuración del cliente API.
- **model:** contiene las clases que representan los datos utilizados por la aplicación, como los productos.
- **Activities:** contienen la lógica de las diferentes pantallas de la aplicación, como el catálogo, el carrito, el mapa y la administración.
- **res/layout:** contiene los archivos XML que definen las interfaces gráficas.
- **res/drawable:** contiene recursos gráficos e imágenes utilizados por la aplicación.
- **test:** contiene las pruebas unitarias desarrolladas con JUnit.
- **androidTest:** directorio destinado a las pruebas instrumentadas de Android.

## 5. Endpoints de la API

La aplicación utiliza una API REST desarrollada con Spring Boot para acceder a los productos y realizar operaciones sobre ellos.

La dirección base utilizada desde el emulador es:

```text
http://10.0.2.2:8081/
```

### 5.1. Endpoints públicos de productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/products` | Obtiene el catálogo completo de productos. |

Este endpoint permite que cualquier usuario consulte los productos disponibles en la tienda.

### 5.2. Endpoints de administración

Las operaciones de administración requieren autenticación mediante HTTP Basic Authentication y permisos de administrador.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/admin/products` | Obtiene los productos para su gestión desde el panel de administración. |
| POST | `/api/admin/products` | Añade un nuevo producto al catálogo. |
| PUT | `/api/admin/products/{id}` | Modifica los datos de un producto existente. |
| DELETE | `/api/admin/products/{id}` | Elimina un producto del catálogo. |

Las operaciones de creación y modificación reciben los datos del producto en formato JSON.

Ejemplo de objeto JSON:

```json
{
    "name": "Laptop",
    "price": 899.99
}
```

### 5.3. Endpoints de pedidos

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/orders` | Permite enviar un pedido para su procesamiento y confirmación. |

La operación de checkout comprueba que el carrito no esté vacío y devuelve la información correspondiente al pedido cuando se procesa correctamente.

### 5.4. Autenticación

El backend utiliza Spring Security para controlar el acceso a las operaciones protegidas.

La aplicación utiliza autenticación HTTP Basic para acceder a las operaciones de administración, enviando las credenciales mediante la cabecera `Authorization`.

El acceso a las operaciones administrativas está restringido a usuarios con el rol de administrador.

## 6. Pruebas

Se han desarrollado dos clases de pruebas unitarias:

- **ProductTest:** comprueba la creación de objetos producto, la obtención de sus atributos y la modificación de sus datos.
- **AdminSessionTest:** comprueba el inicio, la consulta y el cierre de la sesión de administración.

Además, se han realizado pruebas funcionales de las principales funcionalidades de la aplicación, incluyendo el catálogo, el carrito, los pedidos, el mapa y la administración de productos.

## 7. Consideraciones adicionales

- El carrito de compra se mantiene en memoria durante la sesión de la aplicación. Al cerrar y volver a abrir la aplicación, comienza vacío.
- La ubicación de la tienda está definida mediante coordenadas configuradas en la aplicación.
- El mapa utiliza MapLibre y el estilo cartográfico de OpenFreeMap.
- Para consultar la ubicación del usuario es necesario conceder los permisos de localización correspondientes.
- El backend debe estar activo para utilizar las funcionalidades que requieren comunicación con el servidor.
