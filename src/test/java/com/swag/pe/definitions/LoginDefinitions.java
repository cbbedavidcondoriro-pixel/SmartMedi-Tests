package com.swag.pe.definitions;

import com.swag.pe.pages.SmartMediLoginPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.junit.Assert;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LoginDefinitions {

    SmartMediLoginPage loginPage;

    // Variables para pruebas de Caja Gris (Backend API REST Flask)
    private int ultimoCodigoHttp;
    private String ultimaRespuestaJson = "";
    private long tiempoRespuestaMs;

    @Dado("que el usuario abre el navegador en la página principal de SmartMedi")
    public void abrirPaginaHome() {
        loginPage.abrirHome();
    }

    @Dado("que el usuario abre el navegador en la página de inicio de sesión de SmartMedi")
    public void abrirPaginaLogin() {
        loginPage.abrirLogin();
    }

    @Cuando("desliza la pantalla de inicio para explorar la plataforma y hace clic en Ingresar")
    public void deslizarHomeYClicIngresar() {
        loginPage.explorarHomeYClicIngresar();
    }

    @Cuando("ingresa el usuario {string} y la contraseña {string}")
    public void ingresarCredenciales(String usuario, String password) {
        loginPage.escribirUsuario(usuario);
        loginPage.escribirPassword(password);
    }

    @Cuando("hace clic en el botón Ingresar al Sistema")
    public void hacerClicIngresar() {
        loginPage.clicIngresar();
    }

    @Entonces("el sistema debe redirigirlo al panel principal del médico")
    public void verificarPanelMedico() {
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("Se esperaba entrar a /dashboard pero la URL es: " + urlActual,
                urlActual.contains("/dashboard") && !urlActual.contains("farmaceutico"));
    }

    @Entonces("debe visualizarse el menú lateral con los módulos clínicos del médico")
    public void verificarMenuMedico() {
        int cantidadModulos = loginPage.contarOpcionesMenuLateral();
        Assert.assertTrue("Se esperaban al menos 5 módulos en el menú médico, encontrados: " + cantidadModulos,
                cantidadModulos >= 5);
        Assert.assertTrue("El botón de cerrar sesión debe estar visible en el panel",
                loginPage.estaBotonSalirVisible());
    }

    @Cuando("recorre los módulos médicos interactuando con vistas y verificando cada ruta")
    public void recorrerModulosMedico() {
        loginPage.recorrerModulosMedicoInteractivo();
    }

    @Entonces("cierra la sesión del médico correctamente")
    public void cerrarSesionMedico() {
        loginPage.cerrarSesion();
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("Se esperaba volver al inicio o login al cerrar sesión: " + urlActual,
                urlActual.endsWith("/") || urlActual.contains("/login"));
    }

    @Entonces("el sistema debe redirigirlo al panel principal del farmacéutico")
    public void verificarPanelFarmaceutico() {
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("Se esperaba entrar a /dashboard-farmaceutico pero la URL es: " + urlActual,
                urlActual.contains("/dashboard-farmaceutico"));
    }

    @Entonces("debe restringirse el acceso directo a rutas exclusivas del médico")
    public void verificarSeguridadRolFarmaceutico() {
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertFalse("El farmacéutico no debe estar en la ruta /patients del médico",
                urlActual.contains("/patients"));
    }

    @Cuando("recorre los módulos farmacéuticos interactuando con vistas y verificando cada ruta")
    public void recorrerModulosFarmaceutico() {
        loginPage.recorrerModulosFarmaceuticoInteractivo();
    }

    @Entonces("cierra la sesión del farmacéutico correctamente")
    public void cerrarSesionFarmaceutico() {
        loginPage.cerrarSesion();
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("Se esperaba volver al inicio o login al cerrar sesión del farmacéutico: " + urlActual,
                urlActual.endsWith("/") || urlActual.contains("/login"));
    }

    @Entonces("el sistema debe mantener al usuario en la pantalla de inicio de sesión")
    public void verificarPermanenciaEnLogin() {
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("El usuario no debería haber salido de /login: " + urlActual,
                urlActual.contains("/login"));
    }

    @Cuando("intenta ingresar dejando los campos de usuario y contraseña vacíos")
    public void intentarIngresoCamposVacios() {
        loginPage.escribirUsuario("");
        loginPage.escribirPassword("");
        loginPage.clicIngresar();
    }

    @Entonces("el formulario de inicio de sesión debe bloquear el acceso sin redirigir")
    public void verificarBloqueoCamposVacios() {
        String urlActual = loginPage.obtenerUrlActual();
        Assert.assertTrue("El formulario vacío no debe permitir ingresar al dashboard: " + urlActual,
                urlActual.contains("/login"));
    }

    // =========================================================================
    // MÉTODOS DE CAJA GRIS (PRUEBAS DIRECTAS CONTRA BACKEND API FLASK :5000)
    // =========================================================================

    @Dado("que el servidor Backend Flask de SmartMedi está activo en el puerto 5000")
    public void verificarServidorBackendActivo() {
        try {
            URL url = new URL("http://127.0.0.1:5000/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            int code = conn.getResponseCode();
            Assert.assertTrue("El Backend Flask (:5000) debe responder (código recibido: " + code + ")",
                    code >= 200 && code < 500);
        } catch (Exception e) {
            Assert.fail("No se pudo conectar al Backend Flask en http://127.0.0.1:5000: " + e.getMessage());
        }
    }

    @Cuando("envía una petición POST de login válido al Backend con usuario {string} y contraseña {string}")
    public void enviarPostLoginValido(String usuario, String password) {
        ejecutarPostLoginApi(usuario, password);
    }

    @Cuando("envía una petición POST de login inválido al Backend con usuario {string} y contraseña {string}")
    public void enviarPostLoginInvalido(String usuario, String password) {
        ejecutarPostLoginApi(usuario, password);
    }

    private void ejecutarPostLoginApi(String usuario, String password) {
        String[] posiblesEndpoints = {
                "http://127.0.0.1:5000/api/login",
                "http://127.0.0.1:5000/login"
        };

        for (String endpoint : posiblesEndpoints) {
            try {
                long inicio = System.currentTimeMillis();
                URL url = new URL(endpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(3000);

                String jsonInput = String.format("{\"usuario\":\"%s\",\"password\":\"%s\"}", usuario, password);
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                ultimoCodigoHttp = conn.getResponseCode();
                tiempoRespuestaMs = System.currentTimeMillis() - inicio;

                InputStream stream = (ultimoCodigoHttp >= 200 && ultimoCodigoHttp < 400)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                if (stream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            response.append(line.trim());
                        }
                        ultimaRespuestaJson = response.toString();
                    }
                }

                if (ultimoCodigoHttp != 404) {
                    break;
                }
            } catch (Exception e) {
                ultimoCodigoHttp = 500;
                ultimaRespuestaJson = e.getMessage();
            }
        }
    }

    @Entonces("el Backend debe responder con código HTTP exitoso y tiempo menor a {int} milisegundos")
    public void verificarRespuestaExitosaBackend(int maxMilisegundos) {
        Assert.assertTrue("Se esperaba HTTP 200 o 201 del Backend, pero respondió: " + ultimoCodigoHttp + " (" + ultimaRespuestaJson + ")",
                ultimoCodigoHttp == 200 || ultimoCodigoHttp == 201);
        Assert.assertFalse("La respuesta JSON del Backend no debe estar vacía",
                ultimaRespuestaJson == null || ultimaRespuestaJson.isEmpty());
        Assert.assertTrue("El tiempo de respuesta (" + tiempoRespuestaMs + " ms) superó el límite de " + maxMilisegundos + " ms",
                tiempoRespuestaMs < maxMilisegundos);
    }

    @Entonces("el Backend debe rechazar el acceso con código de error de autenticación")
    public void verificarRechazoBackend() {
        boolean rechazoPorCodigo = (ultimoCodigoHttp == 401 || ultimoCodigoHttp == 400 || ultimoCodigoHttp == 403);
        boolean rechazoPorJson = (ultimoCodigoHttp == 200 && ultimaRespuestaJson != null &&
                (ultimaRespuestaJson.toLowerCase().contains("\"success\":false") ||
                 ultimaRespuestaJson.toLowerCase().contains("\"success\": false") ||
                 ultimaRespuestaJson.toLowerCase().contains("incorrect") ||
                 ultimaRespuestaJson.toLowerCase().contains("inválid") ||
                 ultimaRespuestaJson.toLowerCase().contains("error")));

        Assert.assertTrue("El Backend debía rechazar el login inválido (401 o success:false), pero respondió HTTP "
                + ultimoCodigoHttp + ": " + ultimaRespuestaJson,
                rechazoPorCodigo || rechazoPorJson);
    }
}