# language: es
Característica: Validación Integral (Caja Negra y Caja Gris) del Sistema SmartMedi
  Como equipo de Aseguramiento de Calidad (QA) de SmartMedi
  Quiero validar el flujo completo del Frontend Angular y la API REST Backend Flask
  Para garantizar el control de roles, navegación clínica, seguridad y tiempos de respuesta

  @CajaNegra @Frontend @Medico
  Escenario: Recorrido interactivo del Médico por todos los módulos clínicos
    Dado que el usuario abre el navegador en la página principal de SmartMedi
    Cuando desliza la pantalla de inicio para explorar la plataforma y hace clic en Ingresar
    Y ingresa el usuario "saul" y la contraseña "1234"
    Y hace clic en el botón Ingresar al Sistema
    Entonces el sistema debe redirigirlo al panel principal del médico
    Y debe visualizarse el menú lateral con los módulos clínicos del médico
    Cuando recorre los módulos médicos interactuando con vistas y verificando cada ruta
    Entonces cierra la sesión del médico correctamente

  @CajaNegra @Frontend @Farmaceutico
  Escenario: Recorrido interactivo del Farmacéutico por todos los módulos de SmartFarmacia
    Dado que el usuario abre el navegador en la página de inicio de sesión de SmartMedi
    Cuando ingresa el usuario "aracely" y la contraseña "1234"
    Y hace clic en el botón Ingresar al Sistema
    Entonces el sistema debe redirigirlo al panel principal del farmacéutico
    Y debe restringirse el acceso directo a rutas exclusivas del médico
    Cuando recorre los módulos farmacéuticos interactuando con vistas y verificando cada ruta
    Entonces cierra la sesión del farmacéutico correctamente

  @CajaNegra @Frontend @Seguridad
  Escenario: Intento de inicio de sesión con campos vacíos en el formulario
    Dado que el usuario abre el navegador en la página de inicio de sesión de SmartMedi
    Cuando intenta ingresar dejando los campos de usuario y contraseña vacíos
    Entonces el formulario de inicio de sesión debe bloquear el acceso sin redirigir

  @CajaNegra @Frontend @DataDriven
  Esquema del escenario: Validación parametrizada de rechazo ante credenciales inválidas
    Dado que el usuario abre el navegador en la página de inicio de sesión de SmartMedi
    Cuando ingresa el usuario "<usuario>" y la contraseña "<password>"
    Y hace clic en el botón Ingresar al Sistema
    Entonces el sistema debe mantener al usuario en la pantalla de inicio de sesión

    Ejemplos:
      | usuario        | password         |
      | saul           | clave_erronea    |
      | aracely        | 0000             |
      | usuario_falso  | 1234             |
      | admin_invalido | admin123         |
      | medico_test    | sin_permiso      |
      | farmacia_test  | clave_incorrecta |

  @CajaGris @Backend @API
  Escenario: Validación de API REST Backend Flask (Autenticación, Rendimiento y Seguridad)
    Dado que el servidor Backend Flask de SmartMedi está activo en el puerto 5000
    Cuando envía una petición POST de login válido al Backend con usuario "saul" y contraseña "1234"
    Entonces el Backend debe responder con código HTTP exitoso y tiempo menor a 2000 milisegundos
    Cuando envía una petición POST de login inválido al Backend con usuario "saul" y contraseña "incorrecta"
    Entonces el Backend debe rechazar el acceso con código de error de autenticación