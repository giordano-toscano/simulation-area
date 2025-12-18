package simulation;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import data.DatasetInfo;
import data.PatternInfo;
import dp.*;
import evolucionario.SSDPplus;
import sd.SD;
import smhdd.main.SMHDD;
import smhdd.evolutionary.*;

public class Simulation {

	private static final Path OUTPUT_PATH = Paths.get("results", "simulation_results.csv");

	public static void main(String[] args) throws IOException {
		
		// Simulation parameters
		byte k = 10;
		String delimiter = ",";
		byte repetitionNumber = 10;
		String evaluationMetric = Constants.METRIC_WRACC_NORMALIZED;
		String[] algorithms = { "SD", "SSDP+", "SMHDD"};
		
		// Static attributes from SSDP+ and SD patterns
        dp.Pattern.ITENS_OPERATOR = Const.PATTERN_AND;
        dp.Pattern.maxSimulares = 2;
        dp.Pattern.medidaSimilaridade = Const.SIMILARIDADE_JACCARD;
        
        // Static attributes from SMHDD patterns
        smhdd.data.Pattern.setMaxSimilarQuantity((byte) 2); 

		Simulation.run(k, repetitionNumber, algorithms, evaluationMetric);
	}

	public static void run(byte k, byte repetitionNumber, String[] algorithms, String evaluationMetric) throws IOException {
		File directory = new File("datasets/");
		File files[] = directory.listFiles();

		// Make sure "results" directory exists
		if (OUTPUT_PATH.getParent() != null)
			Files.createDirectories(OUTPUT_PATH.getParent());
		boolean newFile = Files.notExists(OUTPUT_PATH);

		try (BufferedWriter writer = Files.newBufferedWriter(OUTPUT_PATH, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
			
			if (newFile) {
				writer.write("algorithm,dataset,repetition,quality,supp+,time");
				writer.newLine();
			}
			
			for (File file : files){

				String datasetPath = file.getAbsolutePath();
				System.out.println("Dataset: " + file.getName());
				
				for (String algorithm : algorithms) {
					
					smhdd.data.D dataset = null;
					System.out.println("Algorithm: " + algorithm);
					
					boolean newClasses = false;
					for (int rep = 1; rep <= repetitionNumber; rep++) {
						
						dp.Pattern[] topkOldPattern = null;
						smhdd.data.Pattern[] topkNewPattern = null;
						
						dp.Const.random = new Random(Const.SEEDS[rep]);
						smhdd.data.Const.random = new Random(Const.SEEDS[rep]); 
						
						long initialTime;
						switch (algorithm) {
							case "SSDP+":
								loadDatasetToD(datasetPath);
								initialTime = System.currentTimeMillis();
								topkOldPattern = SSDPplus.run(k, evaluationMetric, 0.5, -1);
								break;
							case "SD":
								loadDatasetToD(datasetPath);
								initialTime = System.currentTimeMillis();
	                            	double min_suport = Math.sqrt((double)dp.D.numeroExemplosPositivo) / (double) dp.D.numeroExemplos;
	                            	topkOldPattern = SD.run(min_suport, 2*k, evaluationMetric, k, -1);
								break;
							case "SMHDD":
								newClasses = true;
								dataset = new smhdd.data.D(datasetPath, ",");
								initialTime = System.currentTimeMillis();
								topkNewPattern = SMHDD.run(dataset, k, evaluationMetric);
								break;
							default:
								throw new AssertionError();
						}
						double executionTime = (System.currentTimeMillis() - initialTime) / 1000.0;
	
						DatasetInfo datasetInfo = new DatasetInfo(datasetPath);
						PatternInfo[] topk = newClasses ? extractInfoFromTopK(topkNewPattern, dataset) : extractInfoFromTopK(topkOldPattern);
						
						resetD(); // resets all fields from old D class
							
						double averageQuality = calculateAverageMetric(topk, evaluationMetric);
						double averageSuppPlus = calculateAverageMetric(topk, Constants.METRIC_SUPP_POSITIVE);
					
						writeRow(writer, algorithm, datasetInfo.getName(), rep, averageQuality, averageSuppPlus, executionTime);
						writer.flush();
					} // end of repetition
				} // end of algorithm
			} // end of dataset
		}
		System.out.println("Simulação concluída");
	}
	
	private static PatternInfo[] extractInfoFromTopK(smhdd.data.Pattern[] topk, smhdd.data.D dataset) {
		PatternInfo[] topkInfo = new PatternInfo[topk.length];
		for(int i = 0; i < topk.length; i++) 
			topkInfo[i] = new PatternInfo(topk[i].getQuality(), smhdd.evolutionary.Evaluation.globalPositiveSupport(topk, topk.length, dataset));
		return topkInfo;
	}
	private static PatternInfo[] extractInfoFromTopK(dp.Pattern[] topk) {
		PatternInfo[] topkInfo = new PatternInfo[topk.length];
		for(int i = 0; i < topk.length; i++) 
			topkInfo[i] = new PatternInfo(topk[i].getQualidade(), dp.Avaliador.coberturaPositivo(topk, topk.length));
		return topkInfo;
	}

	private static double calculateAverageMetric(PatternInfo[] topk, String metric) {
		int i = 0;
		double total = 0.0;
		
		if(metric.equals(Constants.METRIC_SUPP_POSITIVE)) {
			for (; i < topk.length; i++)
				total += topk[i].getSuppPlus();
		}else {
			for (; i < topk.length; i++)
				total += topk[i].getQuality();
		}

		double media = total / (double) i;
		return media;
	}

	private static void loadDatasetToD(String datasetPath) throws FileNotFoundException {
		dp.D.CarregarArquivo(datasetPath, dp.D.TIPO_CSV);
		dp.D.GerarDpDn("p");
	}
	
    public static void resetD() {
        // Strings
        dp.D.nomeBase = null;
        dp.D.caminho = null;
        dp.D.tipoDiscretizacao = null;

        // Números
        dp.D.numeroExemplos = 0;
        dp.D.numeroExemplosPositivo = 0;
        dp.D.numeroExemplosNegativo = 0;
        dp.D.numeroAtributos = 0;
        dp.D.numeroItens = 0;
        dp.D.numeroItensUtilizados = 0;

        // Arrays 1D
        dp.D.nomeVariaveis = null;
        dp.D.itemAtributo = null;
        dp.D.itemValor = null;
        dp.D.itemAtributoStr = null;
        dp.D.itemValorStr = null;
        dp.D.itensUtilizados = null;
        dp.D.valoresAlvo = null;

        // Arrays 2D
        dp.D.Dp = null;
        dp.D.Dn = null;
        dp.D.dadosStr = null;

        // Alvo
        dp.D.valorAlvo = null;   // ou null, se você preferir
    }

	private static void writeRow(BufferedWriter writer, String algorithmName, String databaseName, int repetition,
			double qualityMeasure, double suppPlus, double executionTime) throws IOException {

		// Use Locale.US to fix the decimal separator as '.' for CSV
		String wraccStr = Double.toString(qualityMeasure);
		String suppPlusStr = Double.toString(suppPlus);

		String line = new StringBuilder().append(algorithmName).append(',').append(databaseName).append(',')
				.append(repetition).append(',').append(wraccStr).append(',').append(suppPlusStr).append(',')
				.append(executionTime).toString();

		writer.write(line);
		writer.newLine();
	}

}
