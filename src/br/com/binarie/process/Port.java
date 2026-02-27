package br.com.binarie.process;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import br.com.binarie.config.PropertiesWhatApp;

public class Port {

	public static boolean statusPort() {
		
		boolean status = false;
		
		try 
        {
			String port = propertie();
            Process p = Runtime.getRuntime().exec("cmd /c netstat -aon | findstr " + port); 
            p.waitFor(); 
            BufferedReader reader=new BufferedReader(new InputStreamReader(p.getInputStream())); 
            String line; 
            while((line = reader.readLine()) != null) 
            {
                status = true;
            }

        }
        catch(IOException e1) {e1.printStackTrace();} 
        catch(InterruptedException e2) {e2.printStackTrace();} 

		return status;
	}
	
	public static String propertie() {
		PropertiesWhatApp prop = new PropertiesWhatApp();
		return prop.loadPort();
	}
	
}
