package com.swag.pe.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;
import org.junit.Assert;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class SmartMediLoginPage extends PageObject {

    @FindBy(css = "button.btn-green")
    WebElementFacade botonIngresarHome;

    @FindBy(name = "usuario")
    WebElementFacade campoUsuario;

    @FindBy(name = "password")
    WebElementFacade campoPassword;

    @FindBy(css = "button.btn-submit")
    WebElementFacade botonIngresar;

    @FindBy(css = "div.logout-box")
    WebElementFacade botonCerrarSesion;

    public void abrirHome() {
        openUrl("http://localhost:4200/");
        getDriver().manage().window().maximize();
    }

    public void abrirLogin() {
        openUrl("http://localhost:4200/login");
        getDriver().manage().window().maximize();
    }

    public void explorarHomeYClicIngresar() {
        // Desliza suavemente la pantalla de inicio mostrando las tarjetas de SmartMedi-IoT
        deslizarPantallaSuave(5);
        List<WebElement> btnsHome = getDriver().findElements(By.cssSelector("button.btn-green"));
        if (!btnsHome.isEmpty()) {
            btnsHome.get(0).click();
        } else {
            // Fallback por si el botón del header usa enlace/botón Ingresar
            WebElement btnHeader = find(By.xpath("//button[contains(.,'Ingresar')] | //a[contains(.,'Ingresar')]")).waitUntilClickable();
            btnHeader.click();
        }
    }

    public void escribirUsuario(String usuario) {
        campoUsuario.waitUntilVisible().clear();
        if (!usuario.isEmpty()) {
            campoUsuario.type(usuario);
        }
    }

    public void escribirPassword(String password) {
        campoPassword.waitUntilVisible().clear();
        if (!password.isEmpty()) {
            campoPassword.type(password);
        }
    }

    public void clicIngresar() {
        botonIngresar.waitUntilClickable().click();
    }

    public void aceptarAlertaSiExiste() {
        try {
            waitABit(500);
            Alert alerta = getDriver().switchTo().alert();
            alerta.accept();
            waitABit(500);
        } catch (NoAlertPresentException ignored) {
        }
    }

    public String obtenerUrlActual() {
        aceptarAlertaSiExiste();
        waitABit(700);
        return getDriver().getCurrentUrl();
    }

    public int contarOpcionesMenuLateral() {
        List<WebElement> opciones = getDriver().findElements(By.cssSelector("ul.menu li"));
        return opciones.size();
    }

    public boolean estaBotonSalirVisible() {
        return !getDriver().findElements(By.cssSelector("div.logout-box")).isEmpty();
    }

    private void clicMenuSeguro(String ruta) {
        aceptarAlertaSiExiste();
        WebElement item = find(By.cssSelector("ul.menu li[routerLink='" + ruta + "']")).waitUntilPresent();
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        js.executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", item);
        waitABit(700);
    }

    private void deslizarPantallaSuave(int segundosTotales) {
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        long pausaPaso = (segundosTotales * 1000L) / 4;

        waitABit(pausaPaso);
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight / 2, behavior: 'smooth' });");
        waitABit(pausaPaso);
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });");
        waitABit(pausaPaso);
        js.executeScript("window.scrollTo({ top: 0, behavior: 'smooth' });");
        waitABit(pausaPaso);
    }

    public void recorrerModulosMedicoInteractivo() {
        // 1. Dashboard inicial
        deslizarPantallaSuave(4);

        // 2. Registrar Paciente
        clicMenuSeguro("/patients");
        Assert.assertTrue("La ruta debe cambiar a /patients", getDriver().getCurrentUrl().contains("/patients"));
        deslizarPantallaSuave(3);

        // 3. Historial Clínico 3D
        clicMenuSeguro("/historial-clinico");
        Assert.assertTrue("La ruta debe cambiar a /historial-clinico", getDriver().getCurrentUrl().contains("/historial-clinico"));
        waitABit(800);
        try {
            WebElement selectEl = getDriver().findElement(By.cssSelector("select[name='paciente_id']"));
            Select selectPac = new Select(selectEl);
            if (selectPac.getOptions().size() > 1) {
                selectPac.selectByIndex(selectPac.getOptions().size() - 1);
            }
            waitABit(800);
            List<WebElement> btnsCamara = getDriver().findElements(By.cssSelector("button.btn-camara"));
            if (!btnsCamara.isEmpty()) {
                btnsCamara.get(0).click();
            }
        } catch (Exception ignored) {
        }
        deslizarPantallaSuave(4);

        // 4. Tratamientos
        clicMenuSeguro("/treatments");
        Assert.assertTrue("La ruta debe cambiar a /treatments", getDriver().getCurrentUrl().contains("/treatments"));
        deslizarPantallaSuave(3);

        // 5. Reportes
        clicMenuSeguro("/reportes");
        Assert.assertTrue("La ruta debe cambiar a /reportes", getDriver().getCurrentUrl().contains("/reportes"));
        deslizarPantallaSuave(3);

        // 6. Consultas Clínicas
        clicMenuSeguro("/consultas");
        Assert.assertTrue("La ruta debe cambiar a /consultas", getDriver().getCurrentUrl().contains("/consultas"));
        waitABit(800);
        try {
            WebElement selectConsulta = getDriver().findElement(By.cssSelector(".selector-box select"));
            Select selectPacConsulta = new Select(selectConsulta);
            if (selectPacConsulta.getOptions().size() > 1) {
                selectPacConsulta.selectByIndex(selectPacConsulta.getOptions().size() - 1);
            }
            waitABit(500);
            getDriver().findElement(By.cssSelector(".selector-box button")).click();
            waitABit(1000);

            List<WebElement> tabs = getDriver().findElements(By.cssSelector(".tabs-navigation button"));
            for (WebElement tab : tabs) {
                tab.click();
                waitABit(800);
            }
        } catch (Exception ignored) {
        }
        deslizarPantallaSuave(3);

        // 7. Ver Pacientes
        clicMenuSeguro("/patients-list");
        deslizarPantallaSuave(3);

        // 8. Alertas IoT
        clicMenuSeguro("/alertas-iot");
        Assert.assertTrue("La ruta debe cambiar a /alertas-iot", getDriver().getCurrentUrl().contains("/alertas-iot"));
        deslizarPantallaSuave(3);

        // 9. Configuración
        clicMenuSeguro("/configuracion");
        deslizarPantallaSuave(3);
    }

    public void recorrerModulosFarmaceuticoInteractivo() {
        // 1. Dashboard Farmacéutico (Estación de Farmacia y Telemetría)
        try {
            List<WebElement> perfilCard = getDriver().findElements(By.cssSelector(".profile-card"));
            if (!perfilCard.isEmpty()) {
                perfilCard.get(0).click();
                waitABit(1200);
                List<WebElement> btnCerrarModal = getDriver().findElements(By.cssSelector(".close-btn-doctor"));
                if (!btnCerrarModal.isEmpty()) {
                    btnCerrarModal.get(0).click();
                }
            }
        } catch (Exception ignored) {
        }
        deslizarPantallaSuave(4);

        // 2. Buscar Pacientes (Buscador Centralizado por CI)
        clicMenuSeguro("/buscar-paciente");
        Assert.assertTrue("La ruta debe cambiar a /buscar-paciente", getDriver().getCurrentUrl().contains("/buscar-paciente"));
        try {
            List<WebElement> inputsCi = getDriver().findElements(By.cssSelector("input"));
            if (!inputsCi.isEmpty()) {
                inputsCi.get(0).sendKeys("9441033");
                waitABit(700);
            }
        } catch (Exception ignored) {
        }
        deslizarPantallaSuave(3);

        // 3. Registrar Paciente (Admisión de Pacientes)
        clicMenuSeguro("/registrar-paciente");
        Assert.assertTrue("La ruta debe cambiar a /registrar-paciente", getDriver().getCurrentUrl().contains("/registrar-paciente"));
        deslizarPantallaSuave(4);

        // 4. Asignar Receta (Dispensación e IoT)
        clicMenuSeguro("/registrar-tratamiento");
        Assert.assertTrue("La ruta debe cambiar a /registrar-tratamiento", getDriver().getCurrentUrl().contains("/registrar-tratamiento"));
        try {
            List<WebElement> inputsReceta = getDriver().findElements(By.cssSelector("input"));
            if (!inputsReceta.isEmpty()) {
                inputsReceta.get(0).sendKeys("9441033");
                waitABit(700);
            }
        } catch (Exception ignored) {
        }
        deslizarPantallaSuave(3);

        // 5. Configuración Farmacéutico (Mi Cuenta Profesional)
        clicMenuSeguro("/configuracion-farmaceutico");
        Assert.assertTrue("La ruta debe cambiar a /configuracion-farmaceutico", getDriver().getCurrentUrl().contains("/configuracion-farmaceutico"));
        deslizarPantallaSuave(4);
    }

    public void cerrarSesion() {
        aceptarAlertaSiExiste();
        WebElement btnSalir = botonCerrarSesion.waitUntilPresent();
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", btnSalir);
        aceptarAlertaSiExiste();
        waitABit(800);
    }
}