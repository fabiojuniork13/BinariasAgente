package br.com.binarie.navigator;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import br.com.binarie.config.Config;
import br.com.binarie.log.Log;
import br.com.binarie.process.CommandLine;

public class Browser {

	Config eventos = new Config();
	
	public WebDriver InitBrowser() {
		WebDriver webDriver = null;
		webDriver = eventos.abrirNavegador("https://trade.polariumbroker.com/traderoom",webDriver, "chrome");
        return webDriver;
	}
	
	public WebDriver atualizaPagina(WebDriver webDriver) {
		try {
			webDriver.navigate().refresh();
			paginaCarregada(webDriver);
		} catch (Exception e) {
			Log.logger.error("An error occurred", e);
			if(e.getMessage().toString().contains("no such window: target window already closed")) {
				webDriver.quit();
				CommandLine.kill();
				return new Browser().InitBrowser();
			}
		}
		return webDriver;
	}
	
	public WebDriver restart(WebDriver webDriver) {
		try {
			webDriver.quit();
			CommandLine.kill();
			webDriver = new Browser().InitBrowser();
			paginaCarregada(webDriver);
		} catch (Exception e) {
			Log.logger.error("An error occurred", e);
		}
		return webDriver;
	}
	
	//*[@id="side"]/div[1]/div/div[2]/div[2]/div/div[1]
	private void paginaCarregada(WebDriver webDriver) {
//    	var xPathCaixaTexto = "//*[@id=\"app\"]/div/div[3]/div/div[3]/header/header/div/span/div/div[1]/button";
    	var xPathCaixaTexto = "//*[@id='side']//div[@contenteditable='true' and @aria-placeholder='Pesquisar ou começar uma nova conversa']";
    	//*[@id="side"]/div[1]/div/div[2]/div/div/div[1]/p
    	//*[@id="side"]/div[1]//*[role='textbox']
    	//"";
    	
    	
    	WebElement w = null;
    	System.out.println("carregando");
        
    	repeat: while(w == null) {
    		try {
    			w = webDriver.findElement(By.xpath(xPathCaixaTexto));
             	if(w != null) {
             		w.click();
             		Log.logger.info("Página carregada");
             	}
    		 } catch (Exception e) {
    			continue repeat;
    		 }
        }
    }

}
