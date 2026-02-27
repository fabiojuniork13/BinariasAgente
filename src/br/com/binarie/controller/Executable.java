package br.com.binarie.controller;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import br.com.binarie.navigator.Browser;
import br.com.binarie.process.CommandLine;
import br.com.binarie.util.CanvasClicker;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

public class Executable {

	public static void main(String[] args) throws InterruptedException {
		try {
			WebDriver webDriver = new Browser().InitBrowser();
			
			Thread.sleep(15000);
			
			CanvasClicker.clickOnCanvasViaCDP(webDriver, By.id("glcanvas"), 394, 33);
			Thread.sleep(1000);
			CanvasClicker.clickOnCanvasViaCDP(webDriver, By.id("glcanvas"), 430, 133);
			Thread.sleep(1000);
			CanvasClicker.clickOnCanvasViaCDP(webDriver, By.id("glcanvas"), 430, 300);
			Thread.sleep(1000);
			CanvasClicker.digitarViaCDP(webDriver, "EUR/USD(OTC)");
			Thread.sleep(1000);
			CanvasClicker.clickOnCanvasViaCDP(webDriver, By.id("glcanvas"), 750, 164);
			Thread.sleep(15000);
			CanvasClicker.clickOnCanvasViaCDP(webDriver, By.id("glcanvas"), 1460, 164);
			
			WebElement canvas = webDriver.findElement(By.id("glcanvas"));
            
            // Tira screenshot do Canvas para processamento
            File screenshot = ((TakesScreenshot) webDriver).getScreenshotAs(OutputType.FILE);
            BufferedImage fullImage = ImageIO.read(screenshot);
            
            File outputfile = new File("C:\\Users\\fabio.santos\\PycharmProjects\\ScreenReader\\canvas_screenshot1.png");
            ImageIO.write(fullImage, "png", outputfile);
            System.out.println("Imagem salva em: " + outputfile.getAbsolutePath());
            
            // Recorta apenas a área do Canvas
            BufferedImage canvasImage = fullImage.getSubimage(1580, 170, 180, 720);
            
            outputfile = new File("C:\\Users\\fabio.santos\\PycharmProjects\\ScreenReader\\canvas_screenshot2.png");
            ImageIO.write(canvasImage, "png", outputfile);
            System.out.println("Imagem salva em: " + outputfile.getAbsolutePath());

            
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			CommandLine.kill();
		}
	}
	
	public static void clickOnCanvas(WebDriver driver, int offsetX, int offsetY) {
	    WebElement canvas = driver.findElement(By.id("glcanvas"));

	    // highlight para visualizar onde clicou
	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    String script =
	        "var rect = arguments[0].getBoundingClientRect();" +
	        "var circle = document.createElement('div');" +
	        "circle.style.position = 'absolute';" +
	        "circle.style.left = (rect.left + arguments[1] - 10) + 'px';" +
	        "circle.style.top = (rect.top + arguments[2] - 10) + 'px';" +
	        "circle.style.width = '20px';" +
	        "circle.style.height = '20px';" +
	        "circle.style.border = '3px solid red';" +
	        "circle.style.borderRadius = '50%';" +
	        "circle.style.background = 'rgba(255,0,0,0.2)';" +
	        "circle.style.zIndex = 9999;" +
	        "circle.style.pointerEvents = 'none';" +
	        "document.body.appendChild(circle);" +
	        "setTimeout(function(){circle.remove();}, 1000);";
	    js.executeScript(script, canvas, offsetX, offsetY);

	    // clique real via Actions
	    new Actions(driver)
	        .moveToElement(canvas, offsetX, offsetY)
	        .click()
	        .perform();

	
    }

}