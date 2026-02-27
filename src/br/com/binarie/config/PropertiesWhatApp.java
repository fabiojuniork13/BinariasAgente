package br.com.binarie.config;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

public class PropertiesWhatApp {
	
	private Properties getProperties() {
		Properties props = new Properties();
		FileInputStream file = null;
		try {
			file = new FileInputStream("properties/bin.properties");
			props.load(file);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return props;
	}
	
	public boolean loadFullScreen() {
		Properties props = getProperties();
		String fullScreen = props.getProperty("fullscreen");
		return Boolean.valueOf(fullScreen); 
	}
	
	public String loadDirChrome() {
		Properties props = getProperties();
		String dir = props.getProperty("dirChrome");
		return dir; 
	}
	
	public String loadPort() {
		Properties props = getProperties();
		String dir = props.getProperty("port");
		return dir; 
	}
	
	public String loadContact() {
		Properties props = getProperties();
		String dir = props.getProperty("contact");
		return dir; 
	}

}
