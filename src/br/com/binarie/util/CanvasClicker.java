package br.com.binarie.util;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.util.HashMap;
import java.util.Map;

public class CanvasClicker {

    /**
     * Clica dentro de um <canvas> usando Chrome DevTools Protocol (CDP),
     * sem mover o mouse físico. Também desenha um círculo no ponto clicado.
     *
     * @param driver   ChromeDriver/RemoteWebDriver com Chrome
     * @param canvasBy seletor do canvas (ex.: By.id("glcanvas"))
     * @param offsetX  deslocamento X a partir do canto superior esquerdo do canvas (em CSS pixels)
     * @param offsetY  deslocamento Y a partir do canto superior esquerdo do canvas (em CSS pixels)
     */
    public static void clickOnCanvasViaCDP(WebDriver driver, By canvasBy, int offsetX, int offsetY) {
        WebElement canvas = driver.findElement(canvasBy);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", canvas);

        // 1) Obter posição absoluta do canvas (viewport) e calcular a coordenada alvo
        @SuppressWarnings("unchecked")
        Map<String, Number> rect = (Map<String, Number>) ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();" +
                "return {left:r.left, top:r.top, width:r.width, height:r.height};",
                canvas
        );

        int absX = (int) Math.round(rect.get("left").doubleValue() + offsetX);
        int absY = (int) Math.round(rect.get("top").doubleValue() + offsetY);

        // 2) Highlight visual no ponto (círculo por 1s)
        ((JavascriptExecutor) driver).executeScript(
                "var x=arguments[0], y=arguments[1];" +
                "var d=document.createElement('div');" +
                "d.style.position='absolute';" +
                "d.style.left=(x-10)+'px'; d.style.top=(y-10)+'px';" +
                "d.style.width='20px'; d.style.height='20px';" +
                "d.style.border='3px solid red'; d.style.borderRadius='50%';" +
                "d.style.background='rgba(255,0,0,0.2)';" +
                "d.style.pointerEvents='none'; d.style.zIndex=999999;" +
                "document.body.appendChild(d); setTimeout(()=>d.remove(),1000);",
                absX, absY
        );

        // 3) Clique via CDP (Input.dispatchMouseEvent)
        Map<String, Object> params = new HashMap<>();
        // mouseMoved
        params.put("type", "mouseMoved");
        params.put("x", absX);
        params.put("y", absY);
        params.put("buttons", 1);
        execCdp(driver, "Input.dispatchMouseEvent", params);

        // mousePressed
        params.clear();
        params.put("type", "mousePressed");
        params.put("x", absX);
        params.put("y", absY);
        params.put("button", "left");
        params.put("buttons", 1);
        params.put("clickCount", 1);
        execCdp(driver, "Input.dispatchMouseEvent", params);

        // mouseReleased
        params.clear();
        params.put("type", "mouseReleased");
        params.put("x", absX);
        params.put("y", absY);
        params.put("button", "left");
        params.put("buttons", 0);
        params.put("clickCount", 1);
        execCdp(driver, "Input.dispatchMouseEvent", params);
    }

    // Helper que chama o CDP tanto em ChromeDriver quanto em RemoteWebDriver
    private static void execCdp(WebDriver driver, String method, Map<String, Object> params) {
        if (driver instanceof ChromeDriver) {
            ((ChromeDriver) driver).executeCdpCommand(method, params);
        } else if (driver instanceof JavascriptExecutor) {
            // Para RemoteWebDriver com Chrome: cast para RemoteWebDriver se precisar.
            // Se o seu Browser().InitBrowser() devolver RemoteWebDriver, troque o cast abaixo.
            ((ChromeDriver) driver).executeCdpCommand(method, params);
        } else {
            throw new IllegalStateException("Driver não suporta CDP. Use ChromeDriver/RemoteWebDriver (Chrome).");
        }
    }
    
    public static void digitarViaCDP(WebDriver driver, String texto) {
        for (char c : texto.toCharArray()) {
            Map<String, Object> params = new HashMap<>();
            params.put("type", "keyDown");
            params.put("text", String.valueOf(c));
            execCdp(driver, "Input.dispatchKeyEvent", params);

            params.clear();
            params.put("type", "keyUp");
            params.put("text", String.valueOf(c));
            execCdp(driver, "Input.dispatchKeyEvent", params);
        }
    }
}
