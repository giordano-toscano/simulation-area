package data;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.Scanner;

public class DatasetInfo {
	private String name;
	private int exampleCount;
	private int positiveExampleCount;
	private int negativeExampleCount;
	
	public DatasetInfo(String filePath) throws FileNotFoundException {
		loadFile(filePath, ",");
	}
	
    public void loadFile(String filePath, String delimiter) throws FileNotFoundException{
	    //Lendo arquivo no formato padrão
	    Scanner scanner = new Scanner(new FileReader(filePath))
	                   .useDelimiter("\\n");  
	          
	    String[] palavras = filePath.split("\\\\");
	    if(palavras.length == 1){
	        palavras = filePath.split("/");//Caso separador de pastas seja / e  não \\
	    }
	    
	    this.name = palavras[palavras.length-1].replace(".CSV", "");//Nome do arquivo é a última palavra (caso .CSV)
	    this.name = this.name.replace(".csv", "");//(caso .csv)
	            
	    scanner.next(); //1º linha: nome das variáveis
	    
	    while (scanner.hasNext()) {
	    		String[] row = scanner.next().split(delimiter);
	    		String label = row[row.length-1].replaceAll("[\"\r\']", "");
	        if(label.trim().equals("p")){
	        		this.positiveExampleCount++;
	  
	        }else{
	        		this.negativeExampleCount++;
	        }
	    		this.exampleCount++;
	    		
	    }
	   
	    scanner.close(); 
    }

	public String getName() {
		return name;
	}

	public int getExampleCount() {
		return exampleCount;
	}

	public int getPositiveExampleCount() {
		return positiveExampleCount;
	}

	public int getNegativeExampleCount() {
		return negativeExampleCount;
	}
     
}
