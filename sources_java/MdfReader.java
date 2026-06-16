
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;

class MdfReader {
		public static String langue_locale = "Nengee";//par défaut, mais changée pour la saisie de l'utilisateur
      @SuppressWarnings("fallthrough")
      public static ArrayList<String[]> initDataFromDictionary(String file_name, Connexion connexion) {
        ArrayList<String[]> example_list = new ArrayList<>();
        ArrayList<String[]> def_list = new ArrayList<>();
        // @TODO supprimer ces tableaux utilises dans une premiere version de la classe ou les donnes etaient d'abord stockees et non pas entrees a la volee dans la base 
        String[] id_lgg_example;
        String[] id_lgg_def;
        String[] id_lgg_usage;
        String[] id_lgg_scientific_name;
        String[] id_lgg_illustration;        

        BufferedReader br;

        int cpt_entry = 0, cpt_sense = 0, cpt_context = -1, cpt_expression = -1, id = 0, main_entry_id = 0;
        String sense_id = "";
        String lex, cf, glossFR, glossEN,  grammar_string, default_gloss,partofspeech, writtenForm, pdl, general_partofspeech;  // writtenForm c'est pour l'alphabet
        lex = cf = glossFR = glossEN = grammar_string = partofspeech =default_gloss = writtenForm = pdl = general_partofspeech = "";

        boolean is_component = false, last_ps_is_component = false;

        ArrayList<String[]> lex_id_cf_gloss = new ArrayList<>();

        Map<String,String> gloss_tag_lgg = new HashMap<>();
        Map<String,String> glossFR_tag_lgg = new HashMap<>();
        Map<String,String> glossEN_tag_lgg = new HashMap<>();
        Map<String,String> definition_tag_lgg = new HashMap<>();
        Map<String,String> context_tag_lgg = new LinkedHashMap<>();
        Map<String,String[]> expression_tag_lgg = new LinkedHashMap<>();
        Map<String,String[]> category_tag_type_lgg = new LinkedHashMap<>();
        Map<String,String[]> lexnote_tag_type_lgg = new LinkedHashMap<>();
        Map<String,String> usage_tag_lgg = new HashMap<>();
        Map<String,String> scientific_name_tag_lgg = new HashMap<>();
        Map<String,String> illustration_tag_lgg = new HashMap<>();		// CC

        try {
            br = new BufferedReader(new FileReader(file_name + ".settings"));
            String line;
            while ((line = br.readLine()) != null) {
                // on ignore les commentaires
                if (line.charAt(0) == '#') continue;
                System.out.println("settings file line : " + line);
                int separation = line.indexOf(':');
                if(separation == -1) continue;
                int type_lgg_separation = line.substring(separation + 1).trim().indexOf('-');
                if(type_lgg_separation == -1) continue;

                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("definition"))
                {
                    System.out.println(">> definition_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    definition_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("gloss"))
                {
                    System.out.println("gloss_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    gloss_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim()); 
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("glossFR"))
                {
                    System.out.println("glossFR_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    glossFR_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim()); 
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("glossEN"))
                {
                    System.out.println("glossEN_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    glossEN_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim()); 
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("usage"))
                {
                    System.out.println("usage_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    usage_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("context"))
                {
                    System.out.println("context_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + "," + line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim() + ");");
                    context_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("expression"))
                {
                    String type_and_lgg = line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim();
                    int expressiontype_lgg_separation = type_and_lgg.indexOf('-');
                    if(expressiontype_lgg_separation == -1) continue;
                    System.out.println("expression_tag_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + " ~ " + type_and_lgg.substring(0, expressiontype_lgg_separation).trim() + " ~ " + type_and_lgg.substring(expressiontype_lgg_separation+1).trim() + ")");
                    expression_tag_lgg.put(line.substring(0, separation).trim(), new String[] {type_and_lgg.substring(0, expressiontype_lgg_separation).trim() , type_and_lgg.substring(expressiontype_lgg_separation+1).trim()});
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("category"))
                {
                    String type_and_lgg = line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim(); 
                    int category_type_lgg_separation = type_and_lgg.indexOf('-');
                    if(category_type_lgg_separation == -1) continue;
                    System.out.println("category_tag_type_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + " ~ " + type_and_lgg.substring(0, category_type_lgg_separation).trim() + " ~ " + type_and_lgg.substring(category_type_lgg_separation+1).trim() + ")");
                    category_tag_type_lgg.put(line.substring(0, separation).trim(), new String[] {type_and_lgg.substring(0, category_type_lgg_separation).trim() , type_and_lgg.substring(category_type_lgg_separation+1).trim()});
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("lex_note"))
                {
                    String type_and_lgg = line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim();
                    int lexnote_type_lgg_separation = type_and_lgg.indexOf('-');
                    if(lexnote_type_lgg_separation == -1) continue;
                    System.out.println("lexnote_tag_type_lgg.put(" + line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim()  + " ~ " + type_and_lgg.substring(0, lexnote_type_lgg_separation).trim() + " ~ " + type_and_lgg.substring(lexnote_type_lgg_separation+1).trim() + ")");
                    lexnote_tag_type_lgg.put(line.substring(0, separation).trim(), new String[] {type_and_lgg.substring(0, lexnote_type_lgg_separation).trim() , type_and_lgg.substring(lexnote_type_lgg_separation+1).trim()});
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("scientific_name"))
                {
                    scientific_name_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("image_url"))  // CC
                {
                    illustration_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
                if(line.substring(separation + 1).trim().substring(0, type_lgg_separation).trim().equals("image"))  // CC
                {
                    illustration_tag_lgg.put(line.substring(0, separation).trim(), line.substring(separation + 1).trim().substring(type_lgg_separation+1).trim());
                }
            }
            br.close();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
            e.printStackTrace();
            }

            // @TODO si on veut ajouter une verification visuelle des valeurs presentes dans les tableaux en les balayant l'un apres l'autre
            /* 
            for ( Map.Entry<String, String> entry : definition_tag_lgg.entrySet()) {
                System.err.println("definition_tag_lgg entry = {" + entry.getKey() + ", " + entry.getValue() + "}");
            }
            */

        try {
            // br = new BufferedReader(new FileReader(file_name));
        	br = new BufferedReader(new InputStreamReader(new FileInputStream(file_name), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);

                int space_index = line.indexOf(" ");
                if(space_index == -1) continue;
                String tag = line.substring(0, space_index);
                String value = line.substring(space_index + 1);

                System.out.println("Tag = " + tag);
                System.out.println("Value = " + value);

                String source_language = ((Map.Entry<String, String>)context_tag_lgg.entrySet().toArray()[0]).getValue();
                System.err.println("source_language : "+source_language);
               
                switch (tag) {
                    case "\\lx":
                        main_entry_id = id;
                        /* FALLTHROUGH */
                    case "\\se":
                        System.out.println(">> nouveau lexeme (sous-entree) : " + value);
                        if(lex != null && !lex.equals("")) {

                            // ajout temporaire (ou non pour affichage par lettre) - Attention present deux fois 
                            //gloss += " â¸« " + national_gloss;

                            record_entry(lex_id_cf_gloss, id, lex, cf, glossFR, glossEN, connexion);
                            // @TODO a priori cette table n'est plus utilisee supprimer apres verification
                            connexion.addLemmaHTML(""+id, cpt_entry, "<br/>");
                            // @TODO cette table est utile par contre il faudra sans doute mieux sÃ©parer donnees et presentation
                            connexion.addGrammar(""+id, grammar_string);

                            if (main_entry_id != id) connexion.addLink(""+(id+1), ""+(main_entry_id+1), "mainEntry");
                            } 
                            is_component = false;
                            last_ps_is_component = false;
                            lex = value;
                            cf = glossFR = glossEN =grammar_string = partofspeech = writtenForm = pdl =default_gloss= general_partofspeech = "";
                            cpt_sense = cpt_entry = 0;
                            cpt_context = -1;
                            cpt_expression = -1;
                            id++;
                            sense_id = ""+id + '_' + cpt_entry + '_' + cpt_sense;
                            connexion.addSense(""+id, cpt_entry, sense_id);
                            break;
                    // la balise "ts" n'est pas Casher c'est moi qui l'ai ajoutee
                    case "\\ts":
                          if (general_partofspeech.equals("")) general_partofspeech = partofspeech;
                          value = general_partofspeech + " " + value;
                    // fallthrough
                    case "\\ps":
                        if (is_component)
                        {
                            if(last_ps_is_component)
                            {
                                //fairelaconcatenation
                                partofspeech += ", " + value;
                                connexion.updateEntryPartOfSpeech(""+id, cpt_entry, partofspeech);
                                break;
                            }
                            last_ps_is_component = true;
                            is_component = false;
                        }
                        if(!partofspeech.equals("")) {
                            cpt_entry++;
                            sense_id = ""+id + '_' + cpt_entry + '_' + cpt_sense;
                            connexion.addSense(""+id, cpt_entry, sense_id);
                        }
                        sense_id = ""+id + '_' + cpt_entry + '_' + cpt_sense;
                        partofspeech = value;
                        connexion.addEntry(""+id, cpt_entry, partofspeech);
                        break;
                    case "\\lf":
                        is_component = true;
                        break;
                    case "\\sn":
                        cpt_sense++;
                        sense_id = ""+id + '_' + cpt_entry + '_' + cpt_sense;
                        connexion.addSense(""+id, cpt_entry, sense_id);
 		       // #TODO verifier si c'est pas mieux d'avoir un 0 des fois : cpt_sense++;
                       break;
                    case "\\sy":
                        connexion.addSenseLink(sense_id, value, "synonym"); 
                        break;
                    case "\\cf":
                        connexion.addSenseLink(sense_id, value, "cf");
                        break;
                    case "\\an":
                        connexion.addSenseLink(sense_id, value, "antonym");
                        break;
                    case "\\va":
                        connexion.addVariant(""+id, value);
                        break;
                    case "\\ns":
                        // @TODO faire quelque chose pour les "Notes (sociolinguistics)"
                        break;
                    case "\\1s":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;first person&nbsp;singular<br/>"; 
                        break;
                    case "\\2s":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;singular<br/>"; 
                        break;
                    case "\\3s":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;singular<br/>"; 
                        break;
                    case "\\1d":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;first person&nbsp;dual<br/>"; 
                        break;
                    case "\\2d":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;dual<br/>"; 
                        break;
                    case "\\3d":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;dual<br/>";
                        break;
                    case "\\1p":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;first person&nbsp;plural<br/>"; 
                        break;
                    case "\\2p":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;plural<br/>"; 
                        break;
                    case "\\3p":
                        grammar_string += "<b><font color=\"#3BB9FF\">" + value + "</font></b>&nbsp;second person&nbsp;plural<br/>";
                        break;
                    // Attention balises "wav(s)" specifiques a Guillaume
                    case "\\wav":
                    case "\\wav8":
                        connexion.addAudioRepresentation(""+id, cpt_entry, value, "wav", "audio", "very good", "T00:00:00");
                        break;
                    // a priori remplace par category_tag_type_lgg
                    //case "\\th":
                        //connexion.addThesaurus(sense_id, "vernacular", value);
                        //break;
                    case "\\pdl":
                        pdl = value;
                        break;
                    case "\\pdv":
                        if(!pdl.equals(""))
                            connexion.addPdlPdv(sense_id, pdl, value);
                        break;

                    // ajout homonym number
                    case "\\hm":
                        try {
                            int val = Integer.valueOf(value);
                            connexion.addHomonymNumber(lex, ""+id, val);
                        } catch (NumberFormatException e){
                            System.err.println("Erreur avec le numero d\'homonyme " + value);
                            connexion.addHomonymNumber(lex, ""+id, 0);
                        }
                        break;                       
                        
                 /*   case "\\xe":
                    	connexion.addExample(""+id, value, "fra");
                        break;
                        
                    case "\\xn":
                    	connexion.addExample(""+id, value, "eng");
                        break;
                        
                    case "\\xv":
                        connexion.addExample(""+id, value, langue_locale);
                        break;*/
                        
                    default :
                        if(tag.length() == 0) {System.err.println("tag.length = 0"); continue;}
                        String mkr = tag.substring(1);
                        System.out.println("~~~~ ~~~~ !! !! default avec " + tag + ", rmq : mkr = " + mkr); 
                       /* if(gloss_tag_lgg.containsKey(mkr)) {
                            id_lgg_def = new String[3];
                            id_lgg_def[0] = "" + id;
                            id_lgg_def[1] = gloss_tag_lgg.get(mkr);
                            id_lgg_def[2] = value;
                            // @TODO deja regarder si c'est bien utile
                            def_list.add(id_lgg_def);
                            connexion.addDefinition(sense_id, value, gloss_tag_lgg.get(mkr));
                            //System.err.println("################## DEF AJOUTEE");
                            System.out.println("################## DEF AJOUTEE");
                            //national_gloss = national_gloss.equals("")?value:national_gloss + " - " + value;
                            national_gloss = national_gloss.equals("")?value:national_gloss + " • " + value;
                        }*/
                        if(glossFR_tag_lgg.containsKey(mkr)) {
                            id_lgg_def = new String[3];
                            id_lgg_def[0] = "" + id;
                            id_lgg_def[1] = glossFR_tag_lgg.get(mkr);
                            id_lgg_def[2] = value;
                            def_list.add(id_lgg_def);
                            connexion.addDefinition(sense_id, value,"fra"); //? pour ajouter comme def FR ça marche ?
                            // @TODO deja regarder si c'est bien utile
                            //System.err.println("################## DEF AJOUTEE");
                          //  System.out.println("################## DEF GLOSSFR AJOUTEE : "+id);
                            //national_gloss = national_gloss.equals("")?value:national_gloss + " - " + value;
                            glossFR = value;
                        }
                        if(glossEN_tag_lgg.containsKey(mkr)) {
                            id_lgg_def = new String[3];
                            id_lgg_def[0] = "" + id;
                            id_lgg_def[1] = glossEN_tag_lgg.get(mkr);
                            id_lgg_def[2] = value;
                            def_list.add(id_lgg_def);
                            connexion.addDefinition(sense_id, value, "eng"); //?
                            // @TODO deja regarder si c'est bien utile
                            //System.err.println("################## DEF AJOUTEE");
                           // System.out.println("################## DEF GLOSSEN  AJOUTEE : "+id);
                            //national_gloss = national_gloss.equals("")?value:national_gloss + " - " + value;
                            glossEN = value;
                        }
                        if(definition_tag_lgg.containsKey(mkr)) {
                            id_lgg_def = new String[3];
                            id_lgg_def[0] = "" + id;
                            id_lgg_def[1] = definition_tag_lgg.get(mkr);
                            id_lgg_def[2] = value;
                            // @TODO deja regarder si c'est bien utile
                            def_list.add(id_lgg_def);
                            connexion.addDefinition(sense_id, value, definition_tag_lgg.get(mkr));
                           // System.err.println("################## DEF AJOUTEE");
                          //  System.out.println("################## DEF GENERAL AJOUTEE : "+id);
                            //national_gloss = national_gloss.equals("")?value:national_gloss + " - " + value;
                            // ATTENTION >> national_gloss = national_gloss.equals("")?value:national_gloss + " â—� " + value;
                            default_gloss = default_gloss.equals("")?value:default_gloss + " • " + value;
                        }
                        if(context_tag_lgg.containsKey(mkr)) {
                            if(context_tag_lgg.get(mkr).equals(source_language)) cpt_context++;
                            id_lgg_example = new String[3];
                            id_lgg_example[0] = "" + id;
                            id_lgg_example[1] = context_tag_lgg.get(mkr);
                            id_lgg_example[2] = value;
                            // @TODO deja regarder si c'est bien utile
                            example_list.add(id_lgg_example);
                            connexion.addSenseContext(sense_id, cpt_context, value, writtenForm, context_tag_lgg.get(mkr));
                        }
                        if(expression_tag_lgg.containsKey(mkr)) {
                            if(expression_tag_lgg.get(mkr)[1].equals(source_language) && !expression_tag_lgg.get(mkr)[0].equals("exemple")) cpt_expression++;
                            // @TODO si c'est utile ajouter une expression_list
                            connexion.addSenseExpression(sense_id, cpt_expression, /*type*/expression_tag_lgg.get(mkr)[0], value, /*lgg*/expression_tag_lgg.get(mkr)[1]);
                        }
                        if(category_tag_type_lgg.containsKey(mkr)) {
                            connexion.addThesaurus(sense_id, category_tag_type_lgg.get(mkr)[0], value /* @TODO mettre la lgg il me semble >> , expression_tag_lgg.get(mkr)[1] */);
                        }
                        if(lexnote_tag_type_lgg.containsKey(mkr)) {
                            //System.err.println("addLexNote avec sense_id = " + sense_id + ", lexnote_tag_type_lgg.get(mkr)[0] = " + lexnote_tag_type_lgg.get(mkr)[0] + ", value = " + value);
                            connexion.addLexNote(""+id, cpt_entry, lexnote_tag_type_lgg.get(mkr)[0], value, lexnote_tag_type_lgg.get(mkr)[1]);
                        }
                        if(usage_tag_lgg.containsKey(mkr)) {
                            id_lgg_usage = new String[3];
                            id_lgg_usage[0] = "" + id;
                            id_lgg_usage[1] = usage_tag_lgg.get(mkr);
                            id_lgg_usage[2] = value;
                            // @TODO deja regarder si c'est bien utile >> et si c'est c'est vraiment utile le faire 
                            // usage_list.add(id_lgg_usage);
                            // @TODO a priori supprimer la ligne suivante (supprimer la table usage!!)
                            connexion.addUsage(sense_id, value, usage_tag_lgg.get(mkr));
                            connexion.addSenseStatment(sense_id, value, "usage", usage_tag_lgg.get(mkr));
                        }
                        if(scientific_name_tag_lgg.containsKey(mkr)) {
                            id_lgg_scientific_name = new String[3];
                            id_lgg_scientific_name[0] = "" + id;
                            id_lgg_scientific_name[1] = scientific_name_tag_lgg.get(mkr);
                            id_lgg_scientific_name[2] = value;
                            // @TODO deja regarder si c'est bien utile >> et si c'est c'est vraiment utile le faire
                            // usage_list.add(id_lgg_scientific_name);
                            connexion.addScientificName(sense_id, value, scientific_name_tag_lgg.get(mkr));
                            // a effacer :
                          //  System.out.println("gggrrr addScientificName avec " + sense_id + ", " + value + ", " + scientific_name_tag_lgg.get(mkr));
                        }
                        if(illustration_tag_lgg.containsKey(mkr)) {		// CC
                            String format = value.substring(value.lastIndexOf('.') + 1);
                            connexion.addIllustration(""+id, cpt_entry, value,format, "picture");
                        }
                        break;
                }
            }
            //gloss += national_gloss;
            record_entry(lex_id_cf_gloss, id, lex, cf, glossFR, glossEN, connexion);
            br.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
     
          e.printStackTrace();
        }
        
      //  System.err.println("On enregistre les definitions");
        connexion.addDefinitions(def_list);
      //  System.err.println("On enregistre les exemples");
        connexion.addExamples(example_list);

        ArrayList<String> languages_list;
        languages_list = new ArrayList<>();
        languages_list.add(langue_locale);//on met la langue locale
        for ( Map.Entry<String, String> entry : definition_tag_lgg.entrySet()) {
        	if(!languages_list.contains(entry.getValue())) {
        		languages_list.add(entry.getValue());
        	}
        }

        file_name = file_name.replaceAll("//","/");
       // String language_name = file_name.substring(0, file_name.lastIndexOf("/dictionary.txt") /*- 1*/);
        //language_name = language_name.substring(language_name.lastIndexOf('/')+1);
        //connexion.addLanguage(langue_locale);
        for (int i = 0; i < languages_list.size(); i++) {
            connexion.addLanguage(languages_list.get(i));
        }

        for (int i = 0; i < lex_id_cf_gloss.size(); i++) {
           // System.out.println(">> â–ºâ–º lex_id_cf_gloss.get("+i+")[1] = " + lex_id_cf_gloss.get(i)[1]);
            // @TODO supprimer l'uilisation de formatDescription_a_supprimer et l'appel a addDescription (ainsi que la table word_description_TABLE_NAME
            String[] pour_tester = Main.formatDescription_a_supprimer(lex_id_cf_gloss.get(i)[1], connexion, file_name, languages_list);
            connexion.addDescription(lex_id_cf_gloss.get(i)[1], pour_tester);
        }
        return lex_id_cf_gloss;
    }

    private static void record_entry(ArrayList<String[]> lex_id_cf_gloss, int id, String lex, String cf, String glossFR, String glossEN, Connexion connexion){
       //  System.out.println("on doit enregistrer : " + lex + ", " + id + ", " + cf + ", " + glossFR + ", "+ glossEN);

         // @TODO faire mieux (remarque supprimer le parametre connexion de la fct si on ne le fait pas ici >> petit ajout pour letters 06/12/2017
         /*
         System.err.println("la putain de sa mere");
         connexion.addLetter(""+lex.charAt(0), 0.0f, false, true);
         System.err.println("sans deconner");
         */

         String[] current_lex_id_cf_gloss = new String[5];
         current_lex_id_cf_gloss[0] = lex; current_lex_id_cf_gloss[1] = "" + id; current_lex_id_cf_gloss[2] = cf; current_lex_id_cf_gloss[3] = glossFR;  current_lex_id_cf_gloss[4] = glossEN;

         //System.out.println("on va enregistrer : " + current_lex_id_cf_gloss[0] + ", " + current_lex_id_cf_gloss[1] + ", " + current_lex_id_cf_gloss[2] + ", " + current_lex_id_cf_gloss[3]+", " + current_lex_id_cf_gloss[4]);
         lex_id_cf_gloss.add(current_lex_id_cf_gloss);
    }
}
