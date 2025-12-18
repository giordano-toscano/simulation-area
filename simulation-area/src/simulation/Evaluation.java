package simulation;

import java.util.Map;

import dp.Pattern;

public class Evaluation {
	
//    public static double metricaMedia(Pattern[] P, String tipoMetrica, Map<String, Integer> databaseInfo){
//        int i = 0;
//        double total = 0.0;
//        
//        switch(tipoMetrica){
//            case Constants.METRIC_QG:
//                for(; i < P.length; i++)
//                    total += Qg(P[i]);
//                break;
//            case Constants.METRIC_WRACC:
//                for(; i < P.length; i++)
//                    total += WRAcc(P[i], b);
//                break;
//            case Constants.METRIC_WRACC_NORMALIZED:
//                for(; i < P.length; i++)
//                    total += WRAccNormalized(P[i], b);
//                break;
//            case Constants.METRIC_SUPP_POSITIVE:
//                for(; i < P.length; i++)
//                    total += suppPositivo(P[i], b);
//                break;
//        }          
//        double media = total/(double)i;
//        
//        return media;
//    }
//    
//    public static double suppPositivo(Pattern p, Map<String, Integer> databaseInfo){
//        double TP = p.getTP();
//        double numeroExemplosPositivo = b.getNumeroExemplosPositivo();
//        
//        double valor = TP / numeroExemplosPositivo;
//        return valor;
//    }
//    public static double calculateWRAcc(Pattern p, Map<String, Integer> databaseInfo){
//        double TP = p.getTP();
//        double FP = p.getFP();
//        double numeroExemplosPositivo = b.getNumeroExemplosPositivo();
//        double numeroExemplos = b.getNumeroExemplos();
//        
//        if(TP == 0.0 && FP == 0.0){
//            return 0.0;
//        }
//        
//        double sup = (TP+FP) / numeroExemplos;
//        double conf = TP / (TP+FP);
//        double confD = numeroExemplosPositivo / numeroExemplos;
//        double wracc = sup * ( conf  - confD);
//         
//        return wracc;
//    }
//    
//    public static double calculateRAccNormalized(Pattern p, Map<String, Integer> databaseInfo){
//        return 4 * WRAcc(p, databaseInfo);
//    }
//    
//    public static double calculateQg(Pattern p){
//        double TP = p.getTP();
//        double FP = p.getFP();
//        double valor = TP/(FP + 1.0);
//        return valor;
//    }

}
