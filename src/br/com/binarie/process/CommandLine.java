package br.com.binarie.process;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import br.com.binarie.log.Log;

public class CommandLine {
	
	public static void kill() {
		try {
			Process p = Runtime.getRuntime().exec("taskkill /F /IM chromedriver.exe"); 
	        p.waitFor();
	        BufferedReader reader=new BufferedReader(new InputStreamReader(p.getInputStream()));
	        String line;
	        
	        while((line = reader.readLine()) != null)
	        {
	        	Log.logger.info(line);
	        }

	    }
		catch(IOException e1) {Log.logger.error("An error occurred", e1);}
	    catch(InterruptedException e2) {Log.logger.error("An error occurred", e2);}

	}

}
