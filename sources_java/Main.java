

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.lang.Math;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
// TODO supprimer quand plus de "Scanner sc = new Scanner(System.in);"
import java.util.Scanner;
// @TODO supprimer si plus de Path...
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
 
public class Main {
    // @TODO faire un truc pour regex (me semble un peu difficile pour le fichier de conf utilisateur, pour l'instant en dur)
    //private static final String regex4note = "\\(??\\|f[vxn].*?。";
    private static final String regex4note = "";
    private static Connexion connexion = null;
    
    public static void main1(String[] args, String langue) {
        System.out.println(args[0]);
        MdfReader.langue_locale = langue;
        String dictionary_complete_name = args[0] + "/dictionary.xml";
        String correspondance_complete_name = args[0] + "/ascii_correspondence.xml";
        String sort_order_complete_name = args[0] + "/sort_order.xml";
        String img_repertory = args[0] + "/img";
        String audio_repertory = args[0] + "/audio";
        String results_path = args[0] + "/results";
        String BDD = args[1];
        effacerRepertoire(results_path);
        File res_dir = new File(results_path);
        res_dir.mkdir();
 
        connexion = new Connexion(BDD);
        connexion.connect();
        connexion.dropDictTables(); 
        connexion.createDictTables();
 
        ArrayList<String> dictionary_information = new ArrayList<>();
        if (new File(dictionary_complete_name).exists())
        {
             System.err.println("le xml existe on utilise donc XmlReader..."); 
             initData4usersFromXml(dictionary_complete_name, correspondance_complete_name, sort_order_complete_name, dictionary_information, connexion);
        }
        else if (new File(args[0] + "/dictionary.txt").exists())
        {
             System.err.println("le xml n\'existe pas on utilise le mdf...");
             dictionary_complete_name = args[0] + "/dictionary.txt";
             initData4usersFromMdf(dictionary_complete_name, correspondance_complete_name, sort_order_complete_name, dictionary_information, connexion);
        } 
        else
        {
             System.err.println("no dictionary file!");
        } 
        checkFiles(connexion, img_repertory, audio_repertory, results_path); 
 
        connexion.close();
    }
 
    private static void checkFiles(Connexion connexion, String img_repertory, String audio_repertory, String results_path)
    {
        ArrayList<String> illustration_files;
        illustration_files = connexion.getUniqueIllustrationFilesNames();
 
        String ext;
 
        if(illustration_files.size() > 0)  
        {
            File illustration_dir = new File(results_path + "/illustrations");
            illustration_dir.mkdir();
        }
        for (String illustration_file : illustration_files) {
            System.out.println("Nom fichier = " + illustration_file);
            File illustration_f = new File(img_repertory + "/" + illustration_file);
            if (!illustration_f.exists())
            {
                System.err.println("Warning : " + illustration_file + " not found");
            }
        }
 
        Map<Integer, String> audio_files;
        audio_files = connexion.getUniqueAudioFilesNames();
        if(audio_files.size() > 0) 
        {
            File audio_dir = new File(results_path + "/audio_files");
            audio_dir.mkdir();
            for (Map.Entry<Integer, String> audio_file : audio_files.entrySet()) {
                System.out.println("Nom fichier audio = " + audio_file.getValue());
                File audio_f = new File(audio_repertory + "/" + audio_file.getValue());
                if (!audio_f.exists())
                { 
                System.err.println("Warning : " + audio_file.getValue() + " not found");
                }
                else
                { 
                    ext = audio_file.getValue().substring(audio_file.getValue().lastIndexOf("."));
                    copier(audio_repertory + "/" + audio_file.getValue(), results_path + "/audio_files" + "/a" + audio_file.getKey() + ext);
                } 
            }
        }
    }
 
 
    private static void initData4usersFromMdf(String dictionary_complete_name, String correspondance_complete_name, String sort_order_complete_name, ArrayList<String> dictionary_information, Connexion connexion) {
        long debut = System.currentTimeMillis();
 
        ArrayList<String[]> lex_id_cf_gloss;
        ArrayList<String> first_letters  = new ArrayList<>();
        ArrayList<Character> all_letters  = new ArrayList<>();
 
        lex_id_cf_gloss = MdfReader.initDataFromDictionary(dictionary_complete_name, connexion);
 
        for (String[] current_lex_id_cf_gloss : lex_id_cf_gloss) {
            System.out.println("16/11 >> 0 : " + current_lex_id_cf_gloss[0] + ", 1 : " + current_lex_id_cf_gloss[1] + ", 2 : " + current_lex_id_cf_gloss[2] + ", 3 : " + current_lex_id_cf_gloss[3]);
            connexion.addEntry(current_lex_id_cf_gloss[0], current_lex_id_cf_gloss[1], current_lex_id_cf_gloss[2], current_lex_id_cf_gloss[3], current_lex_id_cf_gloss[4]);
        } 
 
        ArrayList<String[]> id_target_type_list = connexion.getIdTargetTypeFromSenseLinks();
        for (String[] current_id_target_type : id_target_type_list) {
           // System.out.println("current_id_target_type = " + current_id_target_type[0] + ", " + current_id_target_type[1] + ", " + current_id_target_type[2] );
            ArrayList<String> target_id_list = connexion.getIdForLex(current_id_target_type[1]);
            if (target_id_list.size() == 0) {
                if (Character.isDigit(current_id_target_type[1].charAt(current_id_target_type[1].length()-1)))
                {
                    String actual_word;
                    int homonym_number;
                  //  System.out.println("%%%% %%%% %%%% %%%% %%%% %%%% %%%% %%%% " + current_id_target_type[1] + " %%%% %%%% %%%% %%%% %%%% %%%% %%%% %%%%");
                    // @TODO on pourrait mettre une boucle pour faire plus propre mais + de 100 homonymes c'est delirant
                    if (Character.isDigit(current_id_target_type[1].charAt(current_id_target_type[1].length()-2)))
                    {
                        actual_word = current_id_target_type[1].substring(0, current_id_target_type[1].length()-2).trim();
                        homonym_number = Integer.valueOf(current_id_target_type[1].substring(current_id_target_type[1].length()-2, current_id_target_type[1].length()));
                    }
                    else
                    {
                        actual_word = current_id_target_type[1].substring(0, current_id_target_type[1].length()-1).trim();
                        homonym_number = Character.getNumericValue(current_id_target_type[1].charAt(current_id_target_type[1].length()-1));
                    }
                  //  System.out.println(">>>> >>>> On a donc " + /*current_id_target_type[1].substring(0, current_id_target_type[1].length()-1).trim()*/ actual_word + " ayant pour hm : " + homonym_number /*Character.getNumericValue(current_id_target_type[1].charAt(current_id_target_type[1].length()-1)*)*/);
                    // on cherhe en tenant compte du num d'homonyme
                    target_id_list = connexion.getIdForLex(actual_word, homonym_number);
                }
                // @TODO verifier si ce test n'est pas trop specifique a une langue (japhug?)
                else
                    target_id_list = connexion.getIdForLex("_" + current_id_target_type[1]);
                if (target_id_list.size() == 0) System.err.println("Cible du lien non trouvee pour " + current_id_target_type[1]);
                if (target_id_list.size() > 1) System.err.println("Pour " + current_id_target_type[1] + " c\'est ambigu (et en plus on a du chercher avec \'_\'.");
                if (target_id_list.size() == 1) System.err.println("On a fini par trouve pour " + current_id_target_type[1]);
            } 
            if (target_id_list.size() > 1) System.err.println("Pour " + current_id_target_type[1] + " le resultat de la recherche de la cible du lien est ambigu.");
            if (target_id_list.size() == 1) {
                System.out.println("On a trouve pour " + current_id_target_type[1]);
                connexion.addTargetID4SenseLink(target_id_list.get(0), current_id_target_type[0], current_id_target_type[1], current_id_target_type[2]);
            }
        }
 
        String[] letter_list = null;  // du coup c'est de la merde pas de rang
        ArrayList<Letter> formatted_letter_list = null;
        Map<String,String> ascii_devanagari_correspondence;
        XmlReader.initXmlReader();
        ascii_devanagari_correspondence = XmlReader.initAsciiDevanagariCorrespondence(correspondance_complete_name);
        formatted_letter_list = XmlReader.getLettersAndRanks(sort_order_complete_name); // 241219
        letter_list = XmlReader.getLetters(sort_order_complete_name);
        
        /*if (ascii_devanagari_correspondence.size() == 0)
        {
           // System.err.println("remplissage de letter_list sans fichier de correspondance");
            letter_list = XmlReader.getLetters(sort_order_complete_name);
            formatted_letter_list = XmlReader.getLettersAndRanks(sort_order_complete_name);
 
            //String[] tempo_letter_list = getAllUsedLetters(lex_id_cf_gloss.get(0)); 
            ArrayList<String[]> tempo_letter_list = getAllUsedLetters(lex_id_cf_gloss);
           // System.out.println("lex_id_cf_gloss.size() = " + lex_id_cf_gloss.size());
           // System.out.println("tempo_letter_list.length = " + tempo_letter_list.size());
            for(int cpt_tempo_letter_list = 0; cpt_tempo_letter_list < tempo_letter_list.size(); cpt_tempo_letter_list++)
            {
            	String lettreT = tempo_letter_list.get(cpt_tempo_letter_list)[0];
            	if(!(lettreT.equals("(")||lettreT.equals("!")||lettreT.equals(".")||lettreT.equals(")")||lettreT.equals("/")||lettreT.equals("\"")||lettreT.equals(",")||lettreT.equals(" "))) {
            		boolean is_initial = tempo_letter_list.get(cpt_tempo_letter_list)[1].equals("true")?true:false;
            		connexion.addLetter(lettreT, cpt_tempo_letter_list, true, is_initial);
            		//System.out.println(">>>> lettre tempo (" + cpt_tempo_letter_list + ") : " + lettreT);
            	}
            }
        }
        else
        {
           // System.err.println("remplissage de letter_list avec fichier de correspondance");
            letter_list = getLettersFrom(lex_id_cf_gloss.get(0));
        }*/
       // System.out.println("initData4usersFromXml 8 : " + (System.currentTimeMillis() - debut));
       // System.err.println(">>>> on va ajouter letter_list dans la base");
        // ajout dans la base :
        if (formatted_letter_list != null)
        {
            for (Letter current_letter : formatted_letter_list) {
           //     System.out.println(">>>> formatted_letter = " + current_letter.str + ", rank = " + current_letter.rank + ", initial = " + current_letter.is_initial);
                connexion.addLetter(current_letter.str, current_letter.rank, current_letter.is_consonant, current_letter.is_initial);
            }
        }
        else
        {
            if (letter_list != null)
            {System.err.println(">>>> letter_list n\'est pas nul du coup c\'est plus simple");
                //System.err.println("letter_list.length = " + letter_list.length); // out
                for(int cpt_letter = 0; cpt_letter < letter_list.length; cpt_letter++)
                {
                   // System.err.println("letter_list[" + cpt_letter + "] = " + letter_list[cpt_letter]); // out
                    connexion.addLetter(letter_list[cpt_letter], cpt_letter, true, true);
                }
            }
            else
            {
                //System.err.println(">>>> letter_list est nul, du coup on a l\'air cons");
            }
        }
 
      //  System.out.println("initData4usersFromMdf 1 : " + (System.currentTimeMillis() - debut));
    }
 
 
    // 30/03/2018 putain ca c'est chaud
    /*
    public static String[] getAllUsedLetters(String[] word_array)
    {
        ArrayList<String> letter_list = new ArrayList<>();
        for(String word : word_array)
        {
            System.err.println("getAllUsedLetters >> word = " + word);
            for(int char_position = 0; char_position < word.length(); char_position++)
            {
                if (!letter_list.contains(word.charAt(char_position)+""))
                {
                    letter_list.add(word.charAt(char_position)+"");
                }
                else
                    System.err.println(word.charAt(char_position)+"" + " y est deja!!");
            }
        }
        String res_tab[] = new String[letter_list.size()];
        res_tab = letter_list.toArray(res_tab);
        return res_tab;
    }
    
    
    
    public static ArrayList<String[]> getAllUsedLetters(ArrayList<String[]> word_array)
    {
        ArrayList<String> letter_list = new ArrayList<>();
        ArrayList<String> is_initial = new ArrayList<>();
        ArrayList<String[]> returnResult = new ArrayList<String[]>();
       // for(String[] word : word_array)
        for(String[] word : word_array)
        {
            System.out.println("getAllUsedLetters >> word[0] = " + word[0]);
            for(int char_position = 0; char_position < word[0].length(); char_position++)
            {
                if (!letter_list.contains(word[0].charAt(char_position)+""))
                {
                	String[] add = new String[2];
                	if(char_position==0) {
                		 //is_initial.add("true");
                		 add[1]="true";
                	}
                	else {
                		//is_initial.add("false");
                		add[1]="false";
                	}
                	add[0] = word[0].charAt(char_position)+"";
                    letter_list.add(word[0].charAt(char_position)+"");
                	returnResult.add(add);
                }
                //else
                    //System.err.println(word[0].charAt(char_position)+"" + " y est deja!!");
            }
        }
        
        //String res_tab[] = new String[letter_list.size()];
        //res_tab = letter_list.toArray(res_tab);
        //return res_tab;
        return returnResult;
    }
    */
    
    public static ArrayList<String[]> getAllUsedLetters(/*Arraylist<String>*/ArrayList<String[]> word_array)
    {
    	ArrayList<String[]> returnResult = new ArrayList<String[]>();
    	ArrayList<String> Lettres = new ArrayList<String>();
    	ArrayList<String> is_initial = new ArrayList<String>();
    	
    	for(int i = 0; i < word_array.size(); i++) {
    		String[] word = word_array.get(i);
    		String mot = word[0].toLowerCase();
    		 for(int char_position = 0; char_position < mot.length(); char_position++) {
    			 if(Lettres.contains(mot.charAt(char_position)+"")) {//si la lettre est d�j� dans la liste
    				 for(int k = 0; k < Lettres.size(); k++) {//on recherche l'indice de la lettre pour pouvoir trouver son Boolean is_initial associ�
    					 if(Lettres.get(k).equals(mot.charAt(char_position)+"")) {
    						 if(!is_initial.get(k).equals("true")) {//si la lettre n'est pas initiale dans notre liste
    							 //alors si l� elle est initiale pour ce mot, on la consid�re comme initiale en g�n�ral
    							 if(char_position == 0) {
    								 is_initial.set(k, "true");
    							 }
    						 }
    					 }
    				 }
    			 }
    			 else {//si elle n'est pas d�j� dans la liste
    				 Lettres.add(mot.charAt(char_position)+"");
    				 if(char_position == 0) {//si on est � l'initiale
    					 is_initial.add("true");
    				 }
    				 else {//si on n'est pas � l'initiale
    					 is_initial.add("false");
    				 }
    			 }
    			 
    		 }
    	}
    	
    	//transcription des donn�es pour le return (� l'ancienne mais au moins c'est clair) :
    	for(int indice_lettre = 0; indice_lettre < Lettres.size(); indice_lettre++) {
    		String[] lettre_et_isInitial = new String[2];//on range nos paires de donn�es dans un tableaux de 2 string (pour associer simplement la lettre et le 'is_initial')
    		lettre_et_isInitial[0]=Lettres.get(indice_lettre);
    		lettre_et_isInitial[1]=is_initial.get(indice_lettre);
    		returnResult.add(lettre_et_isInitial);//et on l'ajout � la liste qu'on va retourner
    	}
    	
        return returnResult;
    }
 
 
    public static String[] getLettersFrom(String[] word_array)
    {
        ArrayList<String> letter_list = new ArrayList<>();
        for(String word : letter_list)
        {
            if (letter_list.contains(word.charAt(0)))
            {
                letter_list.add(word.charAt(0)+"");
            }
        }
        String res_tab[] = new String[letter_list.size()];
        res_tab = letter_list.toArray(res_tab);
        return res_tab;
    }
 
 
    private static void initData4usersFromXml(String dictionary_complete_name, String correspondance_complete_name, String sort_order_complete_name, ArrayList<String> dictionary_information, Connexion connexion) {
        long debut = System.currentTimeMillis();
 
        // Ajout pour sortie apk
        String[][] lex_id_cf_gloss;
        Map<String,String> ascii_devanagari_correspondence;
        ArrayList<String> alphabets_list;
        ArrayList<String> languages_list;
 
        String[] letter_list = null;
 
        ArrayList<String> first_letters;
        ArrayList<Character> all_letters;
 
        boolean default_letter_list = false;
 
        XmlReader.initXmlReader();
        System.out.println("initData4usersFromXml 1 : " + (System.currentTimeMillis() - debut));
 
        ascii_devanagari_correspondence = XmlReader.initAsciiDevanagariCorrespondence(correspondance_complete_name);
        System.out.println("initData4usersFromXml 2 : " + (System.currentTimeMillis() - debut));
 
        alphabets_list = new ArrayList<>();
        languages_list = new ArrayList<>();
        System.out.println("languages_list.size() = " + languages_list.size() + " and alphabets_list.size() = " + alphabets_list.size());
        System.out.println("initData4usersFromXml 3 : " + (System.currentTimeMillis() - debut));
 
        lex_id_cf_gloss = XmlReader.initDataFromDictionary(dictionary_complete_name, languages_list, alphabets_list, dictionary_information);
        System.out.println("Apres XmlReader.initDataFromDictionary : lex_id_cf_gloss.size() = " + lex_id_cf_gloss[0].length + " languages_list.size() = " + languages_list.size() + " and alphabets_list.size() = " + alphabets_list.size());
        System.out.println("initData4usersFromXml 4 : " + (System.currentTimeMillis() - debut));
        System.out.println("initData4usersFromXml 5 : " + (System.currentTimeMillis() - debut));
        System.out.println(">>>> ascii_devanagari_correspondence.size() =" + ascii_devanagari_correspondence.size());
        System.out.println("initData4usersFromXml 6 : " + (System.currentTimeMillis() - debut));
        System.out.println("++++ ++++ dictionary_information.size() = " + dictionary_information.size());
        System.out.println("initData4usersFromXml 7 : " + (System.currentTimeMillis() - debut));
        if (ascii_devanagari_correspondence.size() == 0)
        {
            letter_list = XmlReader.getLetters(sort_order_complete_name);
        }
        System.out.println("initData4usersFromXml 8 : " + (System.currentTimeMillis() - debut));
 
        // ajout dans la base :
        if (letter_list != null)
        {
            System.out.println("letter_list.length = " + letter_list.length);
            for(int cpt_letter = 0; cpt_letter < letter_list.length; cpt_letter++)
            {
                System.out.println("letter_list[" + cpt_letter + "] = " + letter_list[cpt_letter]);
                connexion.addLetter(letter_list[cpt_letter], cpt_letter, true, true);
            }
        }
        else
            default_letter_list = true;
 
        System.out.println("default_letter_list = " +default_letter_list);
 
        ArrayList<ArrayList<AudioRepresentation>> ar_tab_list;
        ArrayList<ArrayList<Illustration>> illustration_tab_list;
        StringBuilder gramText_st;
 
        System.out.println("Avant tout : lex_id_cf_gloss[0].length = " + lex_id_cf_gloss[0].length);
        System.out.println("Pour info : " + lex_id_cf_gloss[0].length / 10);
 
        int puiss_de_dix;
        for(puiss_de_dix = 1; lex_id_cf_gloss[0].length / Math.pow(10, puiss_de_dix) >= 1; puiss_de_dix++);
        NumberFormat formatter = new DecimalFormat(String.format("%0" + puiss_de_dix + "d", 0));
 
        System.out.println("Pour info : puiss_de_dix = " + puiss_de_dix);
        System.out.println("Pour info : " + String.format("%0" + puiss_de_dix + "d", 0));
        //NumberFormat formatter = new DecimalFormat("0000");
        System.out.print(formatter.format(0) + " / " + lex_id_cf_gloss[0].length);
 
        // @TODO faire les trucs pour pas remplir first_letters pour rien
        first_letters = new ArrayList<String>();
        all_letters = new ArrayList<>();
        for (int i = 0; i < lex_id_cf_gloss[0].length; i++) {
 
	        if(first_letters.indexOf(""+lex_id_cf_gloss[0][i].charAt(0)) == -1) {
	            System.err.println("on prend la premiere lettre de : lex_id_cf_gloss[1][i] (" + lex_id_cf_gloss[0][i] + " - " + lex_id_cf_gloss[1][i] + " - " + lex_id_cf_gloss[2][i] + ")");
	            System.err.println("i.e. : " + lex_id_cf_gloss[0][i].charAt(0));
	 
	            String first_letter_list = "";
	            for (int i_tmp = 0; i_tmp < first_letters.size(); i_tmp++) first_letter_list += first_letters.get(i_tmp);
	            System.err.println(" first_letters = " + first_letter_list);
	            //Scanner sc = new Scanner(System.in);
	            //String str = sc.nextLine();
	 
	            //first_letters.add(lex_id_cf_gloss[0][i].substring(0, 1));}
	            // @TODO remettre le truc de dessus
	            first_letters.add(""+lex_id_cf_gloss[0][i].charAt(0));}
	 
	            for (int char_i = 0 ; char_i < lex_id_cf_gloss[0][i].length() ;char_i++)
	            if (all_letters.indexOf(lex_id_cf_gloss[0][i].charAt(char_i)) == -1) {all_letters.add(lex_id_cf_gloss[0][i].charAt(char_i)); System.err.println("Attention nvl lettre : " + lex_id_cf_gloss[0][i].charAt(char_i));}
	 
	            System.err.print("\r" + formatter.format(i+1));
	 
	            connexion.addEntry(lex_id_cf_gloss[0][i], lex_id_cf_gloss[1][i], lex_id_cf_gloss[2][i], lex_id_cf_gloss[3][i], lex_id_cf_gloss[4][i]);
	            ar_tab_list = new ArrayList<>();
	            illustration_tab_list = new ArrayList<>();
	            gramText_st = new StringBuilder();
	            ArrayList<String[]> def_list = new ArrayList<>();
	            ArrayList<String[]> example_list = new ArrayList<>();
	            final String[] str = getDescriptionForSQL(lex_id_cf_gloss[1][i], dictionary_complete_name, ar_tab_list, illustration_tab_list, def_list, example_list, gramText_st, languages_list);
	 
	            tutututu(lex_id_cf_gloss[1][i], connexion, dictionary_complete_name);
	  
	            connexion.addDescription(lex_id_cf_gloss[1][i], str);
	            connexion.addGrammar(lex_id_cf_gloss[1][i], gramText_st.toString());
	            connexion.addDefinitions(def_list);
	            connexion.addExamples(example_list);
	            for (int cpt_ar = 0; cpt_ar < ar_tab_list.size(); cpt_ar++) {
	                for (int j = 0; j < ar_tab_list.get(cpt_ar).size(); j++) {
	                    connexion.addAudioRepresentation(lex_id_cf_gloss[1][i], cpt_ar, ar_tab_list.get(cpt_ar).get(j).fileName, ar_tab_list.get(cpt_ar).get(j).audioFileFormat, ar_tab_list.get(cpt_ar).get(j).mediaType, ar_tab_list.get(cpt_ar).get(j).quality, ar_tab_list.get(cpt_ar).get(j).startPosition);
	                }
	            }
	            for (int cpt_i = 0; cpt_i < illustration_tab_list.size(); cpt_i++) {
	                for (int j = 0; j < illustration_tab_list.get(cpt_i).size(); j++) {
	                    connexion.addIllustration(lex_id_cf_gloss[1][i], cpt_i, illustration_tab_list.get(cpt_i).get(j).fileName, illustration_tab_list.get(cpt_i).get(j).format,  illustration_tab_list.get(cpt_i).get(j).mediaType);
	                 }
	            }
	 
	            // a supprimer
	            /*
	            String[] pour_tester = formatDescription_a_supprimer(lex_id_cf_gloss[1][i], connexion, dictionary_complete_name, languages_list);
	            if(!str[0].equals(pour_tester[0])) {
	               System.err.println(">>>> >>>> ATTENTION : " + str[0] + " pas egal_a " + pour_tester[0]); 
	               //for(int cpt_test = 0; cpt_test < str.length; cpt_test++) System.err.println("str["+cpt_test+"] = "+str[cpt_test]);
	               //Scanner sc = new Scanner(System.in);
	               //String useless = sc.nextLine();
	            }
	            */
        }
        // @TODO bloc a supprimer
        for (int i_let = 0; i_let < all_letters.size(); i_let++)
           //System.err.println("rrrrrrrr " + all_letters.get(i_let));
 
        System.err.print("\n");
        for (int i = 0; i < languages_list.size(); i++) {
            //System.out.println("~~~~~~~~ ~~~~~~~~ language = " + languages_list.get(i));
            connexion.addLanguage(languages_list.get(i));
        }
        for (int i = 0; i < alphabets_list.size(); i++) {
            //System.out.println("~~~~~~~~ ~~~~~~~~ alphabet = " + alphabets_list.get(i));
            connexion.addAlphabet(alphabets_list.get(i));
        }
     //   System.err.println("++++ ++++ dictionary_information.size() = " + dictionary_information.size());
        connexion.addDictionaryInformation(dictionary_information);
        Iterator<String> adc_it = ascii_devanagari_correspondence.keySet().iterator();
        String adc_key;
        while (adc_it.hasNext()) {
           adc_key = /*(String)*/ adc_it.next();
           connexion.addCorrespondence(adc_key, ascii_devanagari_correspondence.get(adc_key));
        }
 
        // @TODO supprimer ce bloc si il n'est pas necessaire (qd on prend automatiquement les lettres dans le dico)
        for (char upper = 'A'; upper <= 'Z'; upper++)
        {
            //System.err.println("lettre trouvee > " + upper);
            if (first_letters.contains(""+upper))
            {
                // System.err.println("suuper" + upper);
                 if (!first_letters.contains(""+(char)(upper+32)))
                 {
                     //String letter_to_add = ((char)((int)upper+32));
                     first_letters.add(""+(char)(upper+32));
                 }
                 first_letters.remove(""+(Character)upper);
            }
        }
 
        if (default_letter_list || letter_list.length == 0)
        {
           // System.err.println("first_letters.size() = " + first_letters.size());
            for(int cpt_letter = 0; cpt_letter < first_letters.size(); cpt_letter++)
            {
              //  System.err.println("letter : " + first_letters.get(cpt_letter));
                connexion.addLetter(first_letters.get(cpt_letter), cpt_letter, true, true);
            }
 
 
            // @TODO supprimer ce bloc si il n'est pas necessaire (qd on prend automatiquement les lettres dans le dico)
            for (char upper = 'A'; upper <= 'Z'; upper++)
            {
               // System.err.println("lettre trouvee : " + upper);
                if (all_letters.contains(upper))
                {
                    // System.err.println("suuper" + upper);
                     if (!all_letters.contains((char)(upper+32)))
                     {
                         //String letter_to_add = ((char)((int)upper+32));
                         all_letters.add((char)(upper+32));
                     }
                     all_letters.remove((Character)upper);
                }
            }
            
 
            for(int cpt_letter = 0; cpt_letter < all_letters.size(); cpt_letter++)
            {
                connexion.addLetter("" + all_letters.get(cpt_letter), cpt_letter, true, false);
            }
        }
        else
           System.err.println("default_letter_list est faux");
 
    }
 
 
    private static void tutututu(String word, Connexion connexion, String dictionary_complete_name)
    {
        LMFWord found_word = XmlReader.searchDefinition(word, dictionary_complete_name);
        String sense_id;
 
        Map<Integer, String> foundEntry = connexion.getEntry(word);
 
        if (foundEntry.size() > 0) return;
 
        for (int cpt_entry = 0; cpt_entry < found_word.entry_list.size(); cpt_entry++)
        {
            connexion.addEntry(word, cpt_entry, found_word.entry_list.get(cpt_entry).partofspeech);
 
            String lemma_res_def = "";
            for (int cpt_lemma = 0; cpt_lemma < found_word.entry_list.get(cpt_entry).lemma_list.size(); cpt_lemma++)
            {
                lemma_res_def += "<br/>";
 
                // rmq : found_word.entry_list.get(cpt_entry).audio_representation.fileName
                for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
                {
                    // ajout condition pour plus avoir de "[null]" :
                    if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                        lemma_res_def += "<b>["+found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm+"]</b>"+(cpt_fr==found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size()-1?"":"&nbsp;&nbsp;");
                }
            }
            connexion.addLemmaHTML(word, cpt_entry, lemma_res_def);
 
 
            // @TODO en faire quelque chose : le bloc qui suit pour le moment ca sert a rien du tout 
            for (int cpt_lemma = 0; cpt_lemma < found_word.entry_list.get(cpt_entry).lemma_list.size(); cpt_lemma++)
            {
                for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
                {
                    // ajout condition pour plus avoir de "[null]" :
                    //if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                        connexion.addLemma(word, cpt_entry, found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm, found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).scriptName, found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).spellingVariant);
                    //else
                    //    connexion.addLemma("null");
                }
            }
 
            /* a supprimer si on ne fait plus ce test
            if(cpt_entry>0) {
            System.err.println(">>>> >>>> word = " + word + ", cpt_entry = " + cpt_entry + ", partofspeech = " + found_word.entry_list.get(cpt_entry).partofspeech);
            Scanner sc = new Scanner(System.in);
            String str = sc.nextLine();}
            */
 
            for (int cpt_sense = 0; cpt_sense < found_word.entry_list.get(cpt_entry).sense_list.size(); cpt_sense++)
            {
                sense_id = word + '_' + cpt_entry + '_' + cpt_sense;
                connexion.addSense(word, cpt_entry, sense_id);
 
                for (Map.Entry<String, String> entry : found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).definition_list.entrySet())
                {
                    /*
                    id_lgg_def[0] = word;
                    id_lgg_def[1] = entry.getKey();
                    id_lgg_def[2] = entry.getValue();
                    if(id_lgg_def[1] == null || id_lgg_def[2] == null)
                    {
                        System.err.println("pb avec " + id_lgg_def[0] + " : sens (ou langue) du sens nul");
                        continue;
                    }
                    def_list.add(id_lgg_def);
                    */
                    connexion.addDefinition(sense_id, entry.getValue(), entry.getKey()); 
 
                    //sense_string += (sense_elmt == 0?(found_word.entry_list.get(cpt_entry).sense_list.size() == 1?"":"("+(cpt_dispayed_sense++)+") "):" ◊ ") + entry.getValue();
                    //sense_elmt++;
                }
                //res_def += "<br/><h3>" + format_sense(sense_string) + "</h3>";
 
                for (int cpt_context = 0; cpt_context < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.size(); cpt_context++)
                {
                    for (int cpt_tr = 0; cpt_tr < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).size(); cpt_tr++)
                    {
                        connexion.addSenseContext(sense_id, cpt_context, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language);
                    }
                }
 
                for (int cpt_relation = 0; cpt_relation < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.size(); cpt_relation++)
                {
                    connexion.addSenseRelation(sense_id, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).target, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).href, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).link, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).type);
                    connexion.addSenseLink(sense_id, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).target, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).sense_relation_list.get(cpt_relation).type);
                }
            }
         }
    }
 
 
    private static String[] getDescriptionForSQL_old(String word, String dictionary_complete_name, ArrayList<ArrayList<AudioRepresentation>> ar_tab_list, ArrayList<ArrayList<Illustration>> illustration_tab_list, ArrayList<String[]> def_list, ArrayList<String[]> example_list,  StringBuilder gramText, ArrayList<String> languages_list)
    {
System.out.println("getDescriptionForSQL pour " + word);
        LMFWord found_word;
        found_word = XmlReader.searchDefinition(word, dictionary_complete_name);
System.out.println("found_word.entry_list.size() = " +found_word.entry_list.size());
 
        String font_color = "555555";
        String res_def;
        String[] def_tab = new String[found_word.entry_list.size()];
        String line_head;
 
        String[] id_lgg_def;
        String[] id_lgg_example;
 
        for (int cpt_entry = 0; cpt_entry < found_word.entry_list.size(); cpt_entry++)
        {
 
            for (int cpt_gram_feat = 0; cpt_gram_feat < found_word.entry_list.get(cpt_entry).gramfeat_list.size(); cpt_gram_feat++)
            {
 
                for (int cpt_rad = 0; cpt_rad < found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.size(); cpt_rad++) {
                   // System.out.println("€€€€€€€€ rad : " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.get(cpt_rad));
                    line_head = "<b><font color=\"#" + (cpt_rad % 2 != 0 ? "3BB9FF" : "000000") + "\">";
                    gramText.append(line_head).append(found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.get(cpt_rad)).append("</font></b>&nbsp;");
                }
 
              //  System.out.println("€€€€€€€€ person = " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person +
              //          " & €€€€€€€€ nb = " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb);
               // System.out.println("€€€€€€€€ >> " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person.equals("null"));
                gramText.append((found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person.equals("null"))?"":found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person).append("&nbsp;").append((found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb.equals("null"))?"":found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb);
              //  System.out.println("€€€€€€€€ gramText = " + gramText);
                gramText.append("<br/>");
            }
 
            res_def = found_word.entry_list.get(cpt_entry).partofspeech;
 
            for (int cpt_lemma = 0; cpt_lemma < found_word.entry_list.get(cpt_entry).lemma_list.size(); cpt_lemma++)
            {
                res_def += "<br/>";
 
                // rmq : found_word.entry_list.get(cpt_entry).audio_representation.fileName
                for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
                {
                    // ajout condition pour plus avoir de "[null]" :
                    if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                        res_def += "<b>["+found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm+"]</b>"+(cpt_fr==found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size()-1?"":"&nbsp;&nbsp;");
                }
            }
 
            for (int cpt_sense = 0; cpt_sense < found_word.entry_list.get(cpt_entry).sense_list.size(); cpt_sense++)
            {
                res_def += "<br/>";
                for (Map.Entry<String, String> entry : found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).definition_list.entrySet())
                {
                    id_lgg_def = new String[3];
                    id_lgg_def[0] = word;
                    id_lgg_def[1] = entry.getKey();
                    id_lgg_def[2] = entry.getValue();
 
                    if(id_lgg_def[1] == null || id_lgg_def[2] == null)
                    {
                        System.err.println("pb avec " + id_lgg_def[0] + " : sens (ou langue) du sens nul");
                        continue;
                    }
 
                    def_list.add(id_lgg_def);
 
                    res_def += "<br/><h3>" + /*entry.getKey() + "/" +*/ entry.getValue() + "</h3>";
                }
 
                /*
                for (int i = 0; i < languages_list.size(); i++)
                {
                    System.err.println(i + ". language = " + languages_list.get(i));
                }
                */
 
                //display contexts...
                for (int cpt_context = 0; cpt_context < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.size(); cpt_context++)
                {
                    res_def += "<br/>";
                    for (int cpt_tr = 0; cpt_tr < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).size(); cpt_tr++)
                    {
                        //connexion.addSenseContext("0", found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName, found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language);
 
                        // @TODO : faire autrement
                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language != null)
                        {
                            if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(0)))
                            {
                                if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName != null) {
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("ipa"))
                                        font_color = "999966";
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("devanagari"))
                                        font_color = "993366";
                                } else
                                    font_color = "999966";  // @TODO chose between this and e.g. font_color = "555555";
                            }
                            else if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(1)))
                            {
                                font_color = "000044";
                            }
                            else if (languages_list.size() > 2 && found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(2)))
                            {
                                font_color = "320000";
                            }
                            else
                            {
                                font_color = "555555";
                            }
 
                            /*
                            switch (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language)
                            {
                                case languages_list.get(0):
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName != null) {
                                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("ipa"))
                                            font_color = "999966";
                                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("devanagari"))
                                            font_color = "993366";
                                    } else
                                        font_color = "555555";
                                    break;
                                case "eng":
                                    font_color = "999966";
                                    break;
                                default:
                                    font_color = "555555";
                            }
                            */
                        }
                        // delete >> System.err.println(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm + " with color : " + font_color);
                        // added for FromSQL
                        id_lgg_example = new String[3];
                        id_lgg_example[0] = word;
                        id_lgg_example[1] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language;
 
                        if (regex4note.length() == 0) {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm + "</font>";
                            id_lgg_example[2] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm;
                        }
                        else {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + deletePhoneticNotes(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm) + "</font>";
                            id_lgg_example[2] = deletePhoneticNotes(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm);
/*
                            res_def += "<br/><font color=\"#" + font_color + "\">" + found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm + "</font>";
                            id_lgg_example[2] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm;
*/
                        }
 
                        // added for FromSQL
 
                        System.err.println("++++ ++++ ++++ ++++ lgg = " + id_lgg_example[1] + " / example = " + id_lgg_example[2] + " / id = " + word);
                        if(id_lgg_example[1] == null || id_lgg_example[2] == null)
                        {
                            System.err.println("pb avec " + id_lgg_example[0] + " : texte (ou langue) du sens nul");
                            continue;
                        }
                        //System.err.println("++++ ++++ ++++ ++++ lgg = " + id_lgg_example[1] + " / example = " + id_lgg_example[2] + " / id = " + word);
                        example_list.add(id_lgg_example);
                    }
                }
            }
 
            def_tab[cpt_entry] = res_def + (cpt_entry == found_word.entry_list.size() - 1?"":"<br/><br/>");
            ar_tab_list.add(cpt_entry, found_word.entry_list.get(cpt_entry).audio_representation_list);
            illustration_tab_list.add(cpt_entry, found_word.entry_list.get(cpt_entry).illustration_list);
        }
 
        return def_tab;
    }
 
 
 
 
    private static String[] getDescriptionForSQL(String word, String dictionary_complete_name, ArrayList<ArrayList<AudioRepresentation>> ar_tab_list, ArrayList<ArrayList<Illustration>> illustration_tab_list, ArrayList<String[]> def_list, ArrayList<String[]> example_list,  StringBuilder gramText, ArrayList<String> languages_list)
    {
System.out.println("getDescriptionForSQL pour " + word);
        LMFWord found_word;
        found_word = XmlReader.searchDefinition(word, dictionary_complete_name);
System.out.println("found_word.entry_list.size() = " +found_word.entry_list.size());
 
        String font_color = "555555";
        String res_def;
        String[] def_tab = new String[found_word.entry_list.size()];
        String line_head;
 
        String[] id_lgg_def;
        String[] id_lgg_example;
 
        // ATTENTION 16/03/2017 bidouille pour eviter d'avoir des num fantome lorsque des sens n'ont pas de definition
        int cpt_dispayed_sense = 1;
 
        for (int cpt_entry = 0; cpt_entry < found_word.entry_list.size(); cpt_entry++)
        {
 
            for (int cpt_gram_feat = 0; cpt_gram_feat < found_word.entry_list.get(cpt_entry).gramfeat_list.size(); cpt_gram_feat++)
            {
 
                for (int cpt_rad = 0; cpt_rad < found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.size(); cpt_rad++) {
                 //   System.out.println("€€€€€€€€ rad : " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.get(cpt_rad));
                    line_head = "<b><font color=\"#" + (cpt_rad % 2 != 0 ? "3BB9FF" : "000000") + "\">";
                    gramText.append(line_head).append(found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).radical_list.get(cpt_rad)).append("</font></b>&nbsp;");
                }
 
               // System.out.println("€€€€€€€€ person = " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person +
                //        " & €€€€€€€€ nb = " + found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb);
                //gramText.append(found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person).append("&nbsp;").append(found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb);
 
                gramText.append((found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person == null)?"":found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).person).append("&nbsp;").append((found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb == null)?"":found_word.entry_list.get(cpt_entry).gramfeat_list.get(cpt_gram_feat).nb);
 
                gramText.append("<br/>");
            }
             
            res_def = (!(found_word.entry_list.get(cpt_entry).partofspeech == null || found_word.entry_list.get(cpt_entry).partofspeech.equals(null))?found_word.entry_list.get(cpt_entry).partofspeech:"");
 
            for (int cpt_lemma = 0; cpt_lemma < found_word.entry_list.get(cpt_entry).lemma_list.size(); cpt_lemma++)
            {
                res_def += "<br/>";
 
                // rmq : found_word.entry_list.get(cpt_entry).audio_representation.fileName
                for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
                {
                    // ajout condition pour plus avoir de "[null]" :
                    if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                        res_def += "<b>["+found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm+"]</b>"+(cpt_fr==found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size()-1?"":"&nbsp;&nbsp;");
                }
            }
 
            for (int cpt_sense = 0; cpt_sense < found_word.entry_list.get(cpt_entry).sense_list.size(); cpt_sense++)
            {
                res_def += "<br/>";
                String sense_string = "";
                int sense_elmt = 0;
                for (Map.Entry<String, String> entry : found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).definition_list.entrySet())
                {
                    id_lgg_def = new String[3];
                    id_lgg_def[0] = word;
                    id_lgg_def[1] = entry.getKey();
                    id_lgg_def[2] = entry.getValue();
 
                    if(id_lgg_def[1] == null || id_lgg_def[2] == null)
                    {
                        System.err.println("pb avec " + id_lgg_def[0] + " : sens (ou langue) du sens nul");
                        continue;
                    }
 
                    def_list.add(id_lgg_def);
 
                    sense_string += (sense_elmt == 0?(found_word.entry_list.get(cpt_entry).sense_list.size() == 1?"":"("+(cpt_dispayed_sense++)+") "):" ◊ ") + entry.getValue();
                    sense_elmt++;
                }
                res_def += "<br/><h3>" + format_sense(sense_string) + "</h3>";
 
                /*
                for (int i = 0; i < languages_list.size(); i++)
                {
                    System.err.println("++++ ++++ " + languages_list.get(i));
                }
                */
 
                //display contexts...
                for (int cpt_context = 0; cpt_context < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.size(); cpt_context++)
                {
                    /*
                    if (cpt_context != 0)
                        res_def += "<br/>";
                    */
                    //res_def += "<br/>";
                    for (int cpt_tr = 0; cpt_tr < found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).size(); cpt_tr++)
                    {
                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm == null) continue;
 
                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language != null)
                        {
                            if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(0)))
                            {
                                if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName != null) {
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("ipa"))
                                        font_color = "999966";
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("devanagari"))
                                        font_color = "993366";
                                } else
                                    font_color = "999966";  // @TODO chose between this and e.g. font_color = "555555";
                            }
                            else if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(1)))
                            {
                                font_color = "000044";
                            }
                            else if (languages_list.size() > 2 && found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language.equals(languages_list.get(2)))
                            {
                                font_color = "320000";
                            }
                            else
                            {
                                font_color = "555555";
                            }
 
                            /*
                            switch (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language)
                            {
                                case languages_list.get(0):
                                    if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName != null) {
                                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("ipa"))
                                            font_color = "999966";
                                        if (found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).scriptName.equals("devanagari"))
                                            font_color = "993366";
                                    } else
                                        font_color = "555555";
                                    break;
                                case "eng":
                                    font_color = "999966";
                                    break;
                                default:
                                    font_color = "555555";
                            }
                            */
                        }
                        id_lgg_example = new String[3];
                        id_lgg_example[0] = word;
                        id_lgg_example[1] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).Language;
 
                        if (regex4note.length() == 0) {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm) + "</font>";
                            id_lgg_example[2] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm;
                        }
                        else {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(deletePhoneticNotes(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm)) + "</font>";
                            id_lgg_example[2] = deletePhoneticNotes(found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm);
                            /*
                            res_def += "<br/><font color=\"#" + font_color + "\">" + found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm + "</font>";
                            id_lgg_example[2] = found_word.entry_list.get(cpt_entry).sense_list.get(cpt_sense).context_list.get(cpt_context).get(cpt_tr).writtenForm;
                            */
                        }
 
                        // added for FromSQL
 
                       // System.err.println("++++ ++++ ++++ ++++ lgg = " + id_lgg_example[1] + " / example = " + id_lgg_example[2] + " / id = " + word);
                        if(id_lgg_example[1] == null || id_lgg_example[2] == null)
                        {
                          // System.err.println("pb avec " + id_lgg_example[0] + " : texte (ou langue) du sens nul");
                            continue;
                        }
                        //System.err.println("++++ ++++ ++++ ++++ lgg = " + id_lgg_example[1] + " / example = " + id_lgg_example[2] + " / id = " + word);
                        example_list.add(id_lgg_example);
                       // connexion.addExample(id_lgg_example);
                    }
                    res_def += "<br/>";
                }
            }
 
            def_tab[cpt_entry] = res_def + (cpt_entry == found_word.entry_list.size() - 1?"":"<br/><br/>");
            ar_tab_list.add(cpt_entry, found_word.entry_list.get(cpt_entry).audio_representation_list);
            illustration_tab_list.add(cpt_entry, found_word.entry_list.get(cpt_entry).illustration_list);
        }
 
        return def_tab;
    }
 
 
    // @TODO cette fonction est vouee a disparaitre
    public static String[] formatDescription_a_supprimer(String word, Connexion connexion, String dictionary_complete_name, ArrayList<String> languages_list)
    {
        String font_color = "555555";
        String res_def = "";
 
        // @TODO essayer de supprimer cpt_entry
        int cpt_entry = 0;
        String[] def_tab;
 
        int cpt_dispayed_sense = 1; // ici? utile?...
 
        Map<Integer, String> numentry_pos = connexion.getEntry(word);
 
        def_tab = new String[numentry_pos.size()];
 
        //System.out.println("formatDescription_a_supprimer >> numentry_pos.size() = " + numentry_pos.size());
         
        if (numentry_pos.size() == 0) {System.err.println("Attention : aucun resultat pour " + word ); return new String[0];}
 
        for (Map.Entry<Integer, String> current_entry : numentry_pos.entrySet())
        {System.out.println("formatDescription_a_supprimer >> on rentre dans for (Map.Entry<Integer, String> current_entry : numentry_pos.entrySet()) pour " + word);
            res_def = current_entry.getValue();
 
            res_def += connexion.getLemma_html_block(word, current_entry.getKey());
            /*
            ArrayList<String[]> cf_sn_sv = getLemma_cf_sn_sv(String id, int cpt_entry);
            for (int cpt_lemma = 0; cpt_lemma < cf_sn_sv.size(); cpt_lemma++)
            {
                res_def += "<br/>";
 
                if(!cf_sn_sv.get(cpt_entry)[0].equals("null"))
                    res_def += "<b>["+cf_sn_sv.get(cpt_entry)[0]n
 
                // rmq : found_word.entry_list.get(cpt_entry).audio_representation.fileName
                for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
                {
                    if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                        res_def += "<b>["+found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm+"]</b>"+(cpt_fr==found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size()-1?"":"&nbsp;&nbsp;");
                }
 
            }
            */
 
            ArrayList<String> senseid_list = connexion.getSenseId(word, current_entry.getKey());
         //   System.out.println("formatDescription_a_supprimer >> senseid_list.size() = " + senseid_list.size() + " avec " + word + " et " + current_entry.getKey());
            for (int cpt_senseid = 0; cpt_senseid < senseid_list.size(); cpt_senseid++)
            {
                res_def += "<br/>";
 
                String sense_string = "";
                int sense_elmt = 0;
                Map<String, String> def_lgg = connexion.getDefinition(senseid_list.get(cpt_senseid));
                for (Map.Entry<String, String> entry : def_lgg.entrySet())
                {
                    if(entry.getKey() == null || entry.getValue() == null)
                    {
                       // System.err.println("formatDescription_a_supprimer >> pb avec " + word + " : sens (ou langue) du sens nul");
                        continue;
                    }
                   // System.out.println("formatDescription_a_supprimer >> sens :  " + entry.getValue());
                    sense_string += (sense_elmt == 0?(senseid_list.size() == 1?"":"("+(cpt_dispayed_sense++)+") "):" ◊ ") + entry.getValue();
                    sense_elmt++;
                }
                res_def += "<br/><h3>" + format_sense(sense_string) + "</h3>";
 
                //display contexts...
                Map<Integer, ArrayList<String[]>> cpt__sn_wf_l = connexion.getContext_cpt__sn_wf_l(senseid_list.get(cpt_senseid));
                for (Map.Entry<Integer, ArrayList<String[]>> context_entry : cpt__sn_wf_l.entrySet())
                {
                    for (int cpt_tr = 0; cpt_tr < context_entry.getValue().size(); cpt_tr++)
                    {
                      //  System.out.println("cpt = " + context_entry.getKey() + " lgg = " + context_entry.getValue().get(cpt_tr)[2] + " ~ " + context_entry.getValue().get(cpt_tr)[1] + " ~ " + context_entry.getValue().get(cpt_tr)[0]);
                        if (context_entry.getValue().get(cpt_tr)[0] == null) continue;
 
                        // @TODO : faire autrement
                        if (context_entry.getValue().get(cpt_tr)[2] != null)
                        {
                            if (context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(0)))
                            {
                                if (!context_entry.getValue().get(cpt_tr)[1].equals("null")) {
                                    if (context_entry.getValue().get(cpt_tr)[1].equals("ipa"))
                                        font_color = "999966";
                                    if (context_entry.getValue().get(cpt_tr)[1].equals("devanagari"))
                                        font_color = "993366";
                                } else
                                    font_color = "999966";  // @TODO chose between this and e.g. font_color = "555555";
                            }
                            else if (languages_list.size() > 1 && context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(1)))
                            {
                                font_color = "000044";
                            }
                            else if (languages_list.size() > 2 && context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(2)))
                            {
                                font_color = "320000";
                            }
                            else
                            {
                                font_color = "555555";
                            }
 
                        }
 
                        if (regex4note.length() == 0) {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(context_entry.getValue().get(cpt_tr)[0]) + "</font>";
                        }
                        else {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(deletePhoneticNotes(context_entry.getValue().get(cpt_tr)[0])) + "</font>";                 
                        }
                     
                        if(context_entry.getValue().get(cpt_tr)[1] == null || context_entry.getValue().get(cpt_tr)[2] == null)
                        {
                            System.err.println("pb avec " + word + " : texte (ou langue) du sens nul");
                            continue;
                        }
                    }
                    res_def += "<br/>";
                }
            }
 
            def_tab[cpt_entry] = res_def + (cpt_entry == numentry_pos.size() - 1?"":"<br/><br/>");
            cpt_entry++;
        }
 
        /*
        for (int cpt_lemma = 0; cpt_lemma < found_word.entry_list.get(cpt_entry).lemma_list.size(); cpt_lemma++)
        {
            res_def += "<br/>";
 
            for (int cpt_fr = 0; cpt_fr < found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size(); cpt_fr++)
            {
                // ajout condition pour plus avoir de "[null]" :
                if(found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm != null)
                    res_def += "<b>["+found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).get(cpt_fr).citationForm+"]</b>"+(cpt_fr==found_word.entry_list.get(cpt_entry).lemma_list.get(cpt_lemma).size()-1?"":"&nbsp;&nbsp;");
            }
        }
        */
 
        System.out.println("formatDescription_a_supprimer resultat >> " + res_def);
 
        return def_tab;
    }
 
 
    public static String format_sense(String sense)
    {
        if(sense.equals("null")) return "";
        System.out.println("format_sense avec sense = " + sense);
        if(sense.indexOf("fl") > -1)
            System.out.println("sense.indexOf(\"fl\") > -1 -> \'|fl\' trouve");
 
        Pattern p=Pattern.compile("fl\\{(.*?)\\}");
        Matcher m=p.matcher(sense);
        while(m.find())
        {
            String d = m.group(1);
            if(d != null) {
                System.out.println(d);
            }
            else
                System.err.println("format_sense : c\'est quand meme bizarre la"); 
        }
 
        System.out.println("SenseString remplace = " + sense.replaceAll("\\|fl\\{(.*?)\\}", "<RT>$1<TR>"));
 
        if(sense.indexOf("|fv") > -1)
            System.out.println("\'|fv\' trouve");
        //int font_color = 999966;
        sense.replaceAll("\\|vl\\{(.*?)\\}", "<font color=\"\\#999966\">$1<\\/font>");
      //  System.out.println("SenseString remplace vl = " + sense.replaceAll("\\|fv\\{(.*?)\\}", "<font color=\"\\#999966\">$1<\\/font>"));
     //   System.out.println("SenseString apres remplace vl = " + sense);
 
         sense = sense.replaceAll("\\|fl\\{(.*?)\\}", "<i>$1<\\/i>");
         // ax est sense etre comme fl j'ai donc mis..
         sense = sense.replaceAll("\\|ax\\{(.*?)\\}", "<i>$1<\\/i>");
         sense = sense.replaceAll("\\|fs\\{(.*?)\\}", "<i>$1<\\/i>");
         sense = sense.replaceAll("\\|fv\\{(.*?)\\}", "<font color=\"\\#999966\">$1<\\/font>");
         // vl est sense etre comme fv j'ai donc mis..
         sense = sense.replaceAll("\\|vl\\{(.*?)\\}", "<font color=\"\\#999966\">$1<\\/font>");
 
         sense = sense.replaceAll(" fl:(.*?)([ \\).$])", " <i>$1<\\/i>$2");
         sense = sense.replaceAll(" ax:(.*?)([ \\).$])", " <i>$1<\\/i>$2");
         sense = sense.replaceAll("([ \\(])fv:(.*?)([ \\).$])", "$1<font color=\"\\#999966\">$2<\\/font>$3");
         sense = sense.replaceAll(" vl:(.*?)([ \\).$])", " <font color=\"\\#999966\">$1<\\/font>$2");
 
         /*
         if (sense.indexOf("udding") > -1 && sense.indexOf("mama") > -1){
             System.err.println("SenseString apres vrai remplace vl = " + sense);
             Scanner sc = new Scanner(System.in);
             String str = sc.nextLine();
         }
         */
         return sense;
    }
 
 
    private static String deletePhoneticNotes(String in)
    {
        Pattern p=Pattern.compile(regex4note);
        Matcher m=p.matcher(in);
        return m.replaceAll(" ");
    }
 
 
    public static String[] format_defintion(String word, Connexion connexion, String dictionary_complete_name, ArrayList<String> languages_list)
    {
        String font_color = "555555";
        String res_def = "";
 
        // @TODO essayer de supprimer cpt_entry
        int cpt_entry = 0;
        String[] def_tab;
 
        int cpt_dispayed_sense = 1; // ici? utile?...
 
        Map<Integer, String> numentry_pos = connexion.getEntry(word);
 
        def_tab = new String[numentry_pos.size()];
 
         
        if (numentry_pos.size() == 0) {System.err.println("Attention : aucun resultat pour " + word ); return new String[0];}
 
        for (Map.Entry<Integer, String> current_entry : numentry_pos.entrySet())
        {
            res_def = current_entry.getValue();
 
            res_def += connexion.getLemma_html_block(word, current_entry.getKey());
 
            ArrayList<String> senseid_list = connexion.getSenseId(word, current_entry.getKey());
 
            for (int cpt_senseid = 0; cpt_senseid < senseid_list.size(); cpt_senseid++)
            {
                res_def += "<br/>";
 
                String sense_string = "";
                int sense_elmt = 0;
 
                Map<String, String> def_lgg = connexion.getDefinition(senseid_list.get(cpt_senseid));
                for (Map.Entry<String, String> entry : def_lgg.entrySet())
                {
 
                    if(entry.getKey() == null || entry.getValue() == null)
                    {
                        System.err.println("pb avec " + word + " : sens (ou langue) du sens nul");
                        continue;
                    }
 
                    sense_string += (sense_elmt == 0?(senseid_list.size() == 1?"":"("+(cpt_dispayed_sense++)+") "):" ◊ ") + entry.getValue();
                    sense_elmt++;
                }
                res_def += "<br/><h3>" + format_sense(sense_string) + "</h3>";
 
 
                //display contexts...
                Map<Integer, ArrayList<String[]>> cpt__sn_wf_l = connexion.getContext_cpt__sn_wf_l(senseid_list.get(cpt_senseid));
                for (Map.Entry<Integer, ArrayList<String[]>> context_entry : cpt__sn_wf_l.entrySet())
                {
                    for (int cpt_tr = 0; cpt_tr < context_entry.getValue().size(); cpt_tr++)
                    {
                        if (context_entry.getValue().get(cpt_tr)[0] == null) continue;
 
                        if (context_entry.getValue().get(cpt_tr)[2] != null)
                        {
                            if (context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(0)))
                            {
                                if (!context_entry.getValue().get(cpt_tr)[1].equals("null")) {
                                    if (context_entry.getValue().get(cpt_tr)[1].equals("ipa"))
                                        font_color = "999966";
                                    if (context_entry.getValue().get(cpt_tr)[1].equals("devanagari"))
                                        font_color = "993366";
                                } else
                                    font_color = "999966";  // @TODO chose between this and e.g. font_color = "555555";
                            }
                            else if (context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(1)))
                            {
                                font_color = "000044";
                            }
                            else if (languages_list.size() > 2 && context_entry.getValue().get(cpt_tr)[2].equals(languages_list.get(2)))
                            {
                                font_color = "320000";
                            }
                            else
                            {
                                font_color = "555555";
                            }
                        }
 
                        if (regex4note.length() == 0) {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(context_entry.getValue().get(cpt_tr)[0]) + "</font>";
                        }
                        else {
                            res_def += "<br/><font color=\"#" + font_color + "\">" + format_sense(deletePhoneticNotes(context_entry.getValue().get(cpt_tr)[0])) + "</font>";                 
                        }
                     
                        if(context_entry.getValue().get(cpt_tr)[1] == null || context_entry.getValue().get(cpt_tr)[2] == null)
                        {
                            System.err.println("pb avec " + word + " : texte (ou langue) du sens nul");
                            continue;
                        }
                    }
                    res_def += "<br/>";
                }
            }
 
            def_tab[cpt_entry] = res_def + (cpt_entry == numentry_pos.size() - 1?"":"<br/><br/>");
            cpt_entry++;
        }
 
        return def_tab;
    }
 
 
    public static boolean effacerRepertoire(String res_dir) { 
        Path repertoire = Paths.get(res_dir); 
        if (Files.exists(repertoire) && Files.isDirectory(repertoire)) { 
            try { 
                Files.walkFileTree(repertoire, new SimpleFileVisitor<Path>() { 
                    // On efface les fichiers dans chaque répertoire au cours de la visite. 
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException { 
                        Files.delete(file); 
                        return FileVisitResult.CONTINUE; 
                    }
   
                     // On efface le répertoire et les sous-répertoires en fin de visite. 
                     @Override
                     public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException { 
                        Files.delete(dir); 
                        return FileVisitResult.CONTINUE; 
                    } 
                }); 
                return true; 
            } catch (IOException e) { 
                e.printStackTrace(); 
            } 
        } 
        return false; 
    /*
    try { 
        if (Files.exists(repertoire) && Files.isDirectory(repertoire)) { 
            boolean resultat = Files.list(repertoire) 
                    .map(Main::effacerRepertoire) 
                    .reduce(true, (a, b) -> a & b); 
            Files.delete(repertoire); 
            return resultat; 
        } 
    } catch (IOException e) { 
        e.printStackTrace(); 
    } 
    return false;
    */
    }
 
 
    public static boolean copier(String source_name, String destination_name) { 
        Path source = Paths.get(source_name);
        Path destination = Paths.get(destination_name);
 
        try { 
            Files.copy(source, destination); 
            // @TODO voir si on veut spécifier des options de copie. 
            // Ici : écrase le fichier destination s'il existe et copie les attributs de la source sur la destination.  
            //Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES); 
        } catch (IOException e) { 
            e.printStackTrace(); 
            return false; 
        }
        return true; 
    }
 
 
    public static void copyFullRecursive(File src, File dest) throws IOException
    {   
        if (src.isDirectory())
        {
            File dir = new File(dest, src.getName());
            dir.mkdir();
 
            File[] list = src.listFiles();
            if (list != null)
                for (File fic : list)
                    copyFullRecursive(fic, dir);
        }
        else
        {
            Files.copy(src.toPath(), new File(dest, src.getName()).toPath());
        }
    }
 
}
