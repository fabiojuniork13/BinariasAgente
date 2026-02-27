package br.com.binarie.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.util.Arrays;

import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import br.com.binarie.log.Log;
import io.github.bonigarcia.wdm.WebDriverManager;

public class Config {
	public WebDriver abrirNavegador (String url,WebDriver driver, String Navegador){
		try{
			if(Navegador.equals("chrome")){
				
				System.setProperty("wdm.cachePath", "./drivers");
				WebDriverManager.chromedriver().setup();
				Thread.sleep(10000);
				String driverPath = verifyDownloadChromeDriver();
				
				PropertiesWhatApp prop = new PropertiesWhatApp();
				File file = new File (driverPath);
				System.setProperty("webdriver.chrome.driver", file.getAbsolutePath());
				ChromeOptions options = new ChromeOptions();
				String dir = prop.loadDirChrome();
				if(dir != null && !dir.isEmpty()) {
					options.addArguments("--user-data-dir=" + dir);
				}
				
				// Configurações anti-detecção
	            options.setExperimentalOption("excludeSwitches", Arrays.asList("enable-automation"));
	            options.setExperimentalOption("useAutomationExtension", false);
	            options.addArguments("--disable-blink-features=AutomationControlled");
				
				//options.addArguments("--headless"); // Roda no Console
				options.addArguments("--start-maximized"); // maximixa a pagina
				options.addArguments("disable-infobars");
				driver = new ChromeDriver(options);
			
				Log.logger.info("Version: " + options.getBrowserVersion());
				
				if(prop.loadFullScreen()) driver.manage().window().setPosition(new Point(-2000, 0));
				driver.get(url);
				
				// Script para desativar navigator.webdriver
				((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
				    "Object.defineProperty(navigator, 'webdriver', {get: () => undefined})"
				);
				
				driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
				
				return driver;
			}
		}catch(Exception erro){
			Log.logger.error("An error occurred", erro);
		}
		return null;
	}
	
	private String verifyDownloadChromeDriver() {
		String path = System.getProperty("user.dir");
		
		path += "\\drivers\\";
		
		final Path[] latestFile = {null};
        final long[] latestModifiedTime = {Long.MIN_VALUE};

        try {
        	Files.walkFileTree(Paths.get(path), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    // Verifica se o nome do arquivo contém o termo desejado
                    if (file.toString().contains("chromedriver.exe")) {
                    	Log.logger.info("Erro ao obter data de modificação: " + file.toAbsolutePath());
                        try {
                            long modifiedTime = Files.getLastModifiedTime(file).toMillis();
                            if (modifiedTime > latestModifiedTime[0]) {
                                latestModifiedTime[0] = modifiedTime;
                                latestFile[0] = file;
                            }
                        } catch (IOException e) {
                        	Log.logger.error("Erro ao obter data de modificação: " + file.toAbsolutePath());
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
                
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    Log.logger.info("Visitando diretório: " + dir.toAbsolutePath());
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        return latestFile[0].toString();
		
	}
}
