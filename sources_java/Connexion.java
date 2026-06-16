

import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Map;

import org.sqlite.SQLiteConfig;

import java.util.HashMap;
 
public class Connexion {
    private String DBPath; // = "/Users/bonnet/javatest/test1.db";
    private Connection connection = null;
    private Statement statement = null;
    private final static String lex_id_cf_gloss_TABLE_NAME = "lex_id_cf_gloss";
    private final static String correspondence_TABLE_NAME = "letter_correspondence";
    private final static String languages_TABLE_NAME = "languages";
    private final static String alphabets_TABLE_NAME = "alphabets";
    private final static String word_description_TABLE_NAME = "word_description";
    private final static String word_grammar_TABLE_NAME = "word_grammar";
    private final static String audio_description_TABLE_NAME = "audio_description";
    private final static String illustration_TABLE_NAME = "illustration";
    private final static String word_definition_TABLE_NAME = "word_definition";
    private final static String word_example_TABLE_NAME = "word_example";
    private final static String dictionary_information_TABLE_NAME = "dictionary_informations";
    private final static String letters_TABLE_NAME = "letters";
    private final static String entry_TABLE_NAME = "entry";
    private final static String sense_TABLE_NAME = "sense";
    private final static String sense_relation_TABLE_NAME = "sense_relation";
    private final static String context_TABLE_NAME = "context";
    private final static String lemma_TABLE_NAME = "lemma";
    private final static String definition_TABLE_NAME = "definition";
    // @TODO supprimer lemma_html_block_TABLE_NAME
    private final static String lemma_html_block_TABLE_NAME = "lemma_html_block";
    private final static String link_TABLE_NAME = "link";
    private final static String sense_link_TABLE_NAME = "sense_link";
    // @TODO voir si on ne peut pas fusionner des tables (e.g. "usage" est peut-etre une forme de "statement")
    private final static String thesaurus_TABLE_NAME = "thesaurus";
    private final static String usage_TABLE_NAME = "usage";
    private final static String statement_TABLE_NAME = "statement";
    private final static String variant_TABLE_NAME = "variant";
    private final static String pdl_pdv_TABLE_NAME = "pdl_pdv";
    private final static String scientific_name_TABLE_NAME = "scientific_name";
    private final static String lex_note_TABLE_NAME = "lex_note";
    private final static String expression_TABLE_NAME = "expression";

    private final static String homonym_number_TABLE_NAME = "homonym_number";

    public Connexion(String dBPath) {
        DBPath = dBPath;
    }
 
    public void connect() {
    	SQLiteConfig config = new SQLiteConfig();
    	config.setEncoding(SQLiteConfig.Encoding.UTF8);
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("jdbc:sqlite:" + DBPath);
            connection = DriverManager.getConnection("jdbc:sqlite:" + DBPath , config.toProperties());
            statement = connection.createStatement();
            System.out.println("Connexion a " + DBPath + " avec succÃ¨s");
        } catch (ClassNotFoundException notFoundException) {
            notFoundException.printStackTrace();
            System.out.println("Erreur de connection1");
        } catch (SQLException sqlException) {
            sqlException.printStackTrace();
            System.out.println("Erreur de connection2");
        }
    }

    public ResultSet query(String request) {
       ResultSet resultat = null;
       try {
           resultat = statement.executeQuery(request);
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("Erreur dans la requette : " + request);
       }
       return resultat;
    }
 

    public void dropDictTables()
    {
        try {
            statement.executeUpdate("drop table if exists " + lex_id_cf_gloss_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + languages_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + alphabets_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + correspondence_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + word_description_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + word_grammar_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + illustration_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + audio_description_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + word_definition_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + word_example_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + dictionary_information_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + letters_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + entry_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + sense_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + sense_relation_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + context_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + lemma_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + definition_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + lemma_html_block_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + link_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + sense_link_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + thesaurus_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + usage_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + statement_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + variant_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + pdl_pdv_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + scientific_name_TABLE_NAME + ";"); 
            statement.executeUpdate("drop table if exists " + lex_note_TABLE_NAME + ";");
            statement.executeUpdate("drop table if exists " + expression_TABLE_NAME + ";");

            statement.executeUpdate("drop table if exists " + homonym_number_TABLE_NAME + ";");

        } catch (SQLException e) {
            e.printStackTrace();
        }
     }

    public void createDictTables()
    {
    	String conditionCharSet = " ";
        //db.execSQL("create table " + lex_id_cf_gloss_TABLE_NAME + "(lex text, id text, cf text, gloss text);");
        try {
            statement.executeUpdate("create table " + lex_id_cf_gloss_TABLE_NAME + "(lex text, id text, cf text, glossFR text, glossEN text, partofspeech text) "+conditionCharSet+" ;");
            statement.executeUpdate("create table " + languages_TABLE_NAME + "(language text) "+conditionCharSet+" ;");
            // @TODO verifier si c'est toujours utile
            statement.executeUpdate("create table " + alphabets_TABLE_NAME + "(alphabet text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + correspondence_TABLE_NAME + "(local_letter text, ascii_correspondence text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + word_description_TABLE_NAME + "(id text, definition text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + word_grammar_TABLE_NAME + "(id text, grammar text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + audio_description_TABLE_NAME + "(id text, cpt_entry int, startPosition text, audioFileFormat text, mediaType text, fileName text, quality text) "+conditionCharSet+";");
            //statement.executeUpdate("create table " + audio_description_TABLE_NAME + "(num_id INT NOT NULL IDENTITY(1, 1), id text, cpt_entry int, startPosition text, audioFileFormat text, mediaType text, fileName text, quality text);");
            //System.out.println("create table " + entry_TABLE_NAME + "(id text, cpt_entry int, partofspeech text);");
            //System.out.println("create table " + illustration_TABLE_NAME + "(id text, cpt_entry int, format text, mediaType text, fileName text);");
            statement.executeUpdate("create table " + entry_TABLE_NAME + "(id text, cpt_entry int, partofspeech text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + illustration_TABLE_NAME + "(id text, cpt_entry int, format text, mediaType text, fileName text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + word_definition_TABLE_NAME + "(id text, lang text, definition text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + word_example_TABLE_NAME + "(id text, lang text, example text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + dictionary_information_TABLE_NAME + "(line text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + letters_TABLE_NAME + "(str text PRIMARY KEY, rank float, is_consonant boolean, is_initial boolean) "+conditionCharSet+";");
            statement.executeUpdate("create table " + sense_TABLE_NAME + "(id text, cpt_entry int, sense_id text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + sense_relation_TABLE_NAME + "(sense_id text, targets text, href text, link text, semanticRelation text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + context_TABLE_NAME + "(sense_id text, num_context int, scriptName text, writtenForm text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + lemma_TABLE_NAME + "(id text, cpt_entry int, citationForm text, scriptName text, spellingVariant text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + definition_TABLE_NAME + "(sense_id text, definition text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + lemma_html_block_TABLE_NAME + "(id text, cpt_entry int, lemma_html_block text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + link_TABLE_NAME + "(id text, target text, type text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + sense_link_TABLE_NAME + "(id text, target text, type text, target_id text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + thesaurus_TABLE_NAME + "(sense_id text, type text, semantic_domain text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + usage_TABLE_NAME + "(sense_id text, usage text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + statement_TABLE_NAME + "(sense_id text, note text, noteType text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + variant_TABLE_NAME + "(id text, variant_form text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + pdl_pdv_TABLE_NAME + "(sense_id text, pdl text, pdv text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + scientific_name_TABLE_NAME + "(sense_id text, scientific_name text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + lex_note_TABLE_NAME + "(id text, cpt_entry int, type text, note text, language text) "+conditionCharSet+";");
            statement.executeUpdate("create table " + expression_TABLE_NAME + "(sense_id text, num_expression int, type text, text text, language text) "+conditionCharSet+";");

            statement.executeUpdate("create table " + homonym_number_TABLE_NAME + "(lex text, id text, num_homonym int);");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void addSense(String id, int cpt_entry, String sense_id)
    {
       try {            statement.executeUpdate("insert OR IGNORE into " + sense_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + sense_id + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
              System.out.println("addSense  >>  Erreur dans la requette : insert OR IGNORE into " + sense_TABLE_NAME + " values(\"" + id + "\", \"" + sense_id + "\");"); 
       }
    }

    public void addSenseRelation(String sense_id, String targets, String href, String link, String semanticRelation)
    {
       try {            statement.executeUpdate("insert OR IGNORE into " + sense_relation_TABLE_NAME + " values(\"" + sense_id + "\", \"" + targets + "\", \"" + href + "\", \"" + link + "\", \"" + semanticRelation + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
              System.out.println("addSenseRelation  >>  Erreur dans la requette : insert OR IGNORE into " + sense_relation_TABLE_NAME + " values(\"" + sense_id + "\", \"" + targets + "\", \"" + href + "\", \"" + link + "\", \"" + semanticRelation + "\");");
       }
    }


    public void addLemma(String id, int cpt_entry, String citationForm, String scriptName, String spellingVariant)
    {
       try {
            statement.executeUpdate("insert OR IGNORE into " + lemma_TABLE_NAME + " values(\"" + id + "\", \"" + cpt_entry + "\", \"" + citationForm + "\", \"" + scriptName + "\", \"" +  spellingVariant + "\");");
       } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addLemma >> Erreur dans la requette insert OR IGNORE into " + lemma_TABLE_NAME + " values(\"" + id + "\", \"" + cpt_entry + "\", \"" + citationForm + "\", \"" + scriptName + "\", \"" +  spellingVariant + "\");"); 
       }
    }


    public ArrayList<String[]> getLemma_cf_sn_sv(String id, int cpt_entry) {
        ArrayList<String[]> result;
        result = new ArrayList<>();

        ResultSet resultSet = this.query("SELECT * FROM " + lemma_TABLE_NAME + " WHERE id = \"" + id + "\" AND cpt_entry = " + cpt_entry);
        try {
            while (resultSet.next()) {
                String tableau_tempo[] = new String[3];
                tableau_tempo[0] = resultSet.getString("citationForm");
                tableau_tempo[1] = resultSet.getString("scriptName");
                tableau_tempo[2] = resultSet.getString("spellingVariant");
                result.add(tableau_tempo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }


    public void addSenseContext(String sense_id, int cpt_context, String scriptName, String writtenForm, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + context_TABLE_NAME + " values(\"" + sense_id + "\", " + cpt_context + ", \"" + (scriptName == null?"null":scriptName.replaceAll("\"","\"\"")) + "\", \"" + (writtenForm == null?"null":writtenForm.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addSenseContext  >>  Erreur dans la requette : insert OR IGNORE into " + context_TABLE_NAME +  " values(\"" + sense_id + "\", " + cpt_context + ", \"" + (scriptName == null?"null":scriptName.replaceAll("\"","\"\"")) + "\", \"" + (writtenForm == null?"null":writtenForm.replaceAll("\"","\"\"")) + "\", \"" + language + "\");"); 
       }
    }


    public void addSenseExpression(String sense_id, int cpt_expression, String type, String text, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + expression_TABLE_NAME + " values(\"" + sense_id + "\", " + cpt_expression + ", \"" + type + "\", \"" + (text == null?"null":text.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addSenseContext  >>  Erreur dans la requette : insert OR IGNORE into " + expression_TABLE_NAME + " values(\"" + sense_id + "\", " + cpt_expression + ", \"" + type + "\", \"" + (text == null?"null":text.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       }
    }

    public void addHomonymNumber(String lex, String id, int homonym_number)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + homonym_number_TABLE_NAME  + " values(\"" + lex.replaceAll("\"","\"\"") + "\", \"" + id + "\", " + homonym_number + ");");
       } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addHomonymNumber  >>  Erreur dans la requette");
       }
    }

//num_context int, scriptName text, writtenForm text, language
    public Map<Integer, ArrayList<String[]>> getContext_cpt__sn_wf_l(String sense_id) {
        Map<Integer, ArrayList<String[]>> result;
        result = new HashMap<>();

        ResultSet resultSet = this.query("SELECT * FROM " + context_TABLE_NAME + " WHERE sense_id = \"" + sense_id + "\"");
        try {
            while (resultSet.next()) {
		String tableau_tempo[] = new String[3];
                tableau_tempo[0] = resultSet.getString("scriptName");
                tableau_tempo[1] = resultSet.getString("writtenForm");
                tableau_tempo[2] = resultSet.getString("language");
               
                if(result.containsKey(resultSet.getInt("num_context")))
                {
                    //result.getEntry(resultSet.getInt("num_context")).getValue().add(tableau_tempo);
                    result.get(resultSet.getInt("num_context")).add(tableau_tempo);
                } 
                else
                {
                    ArrayList<String[]> val_tab = new ArrayList<>();
                    val_tab.add(tableau_tempo);
                    result.put(resultSet.getInt("num_context"), val_tab /*tableau_tempo*/);
                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }


    public void addDefinition(String sense_id, String definition, String language)
    {
    	System.err.println("################## DEF sens id : "+sense_id+" language : "+ definition);
       try {//OR IGNORE supprimé pour test
           statement.executeUpdate("insert into " + definition_TABLE_NAME + " values(\"" + sense_id + "\", \"" + (definition == null?"null":definition.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addDefinition  >>  Erreur dans la requette : insert OR IGNORE into " + definition_TABLE_NAME + " values(\"" + sense_id + "\", \"" + definition.replaceAll("\"","\"\"") + "\", \"" + language + "\");");
       }
    }



/*
    public Map<String, ArrayList<String[]>> getDefinition(String sense_id) {
        Map<String, ArrayList<String[]>> result;
        result = new HashMap<>();

        ResultSet resultSet = this.query("SELECT * FROM " + definition_TABLE_NAME + " WHERE sense_id = \"" + sense_id + "\"");
        try {
            while (resultSet.next()) {
                result.put(resultSet.getString("language"), resultSet.getString("definition"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }
*/

/*
    public ArrayList<Map<String, String>> getDefinition_list(String sense_id) {
        ArrayList<Map<String, String>> result;
        result = new ArrayList();

        ResultSet resultSet = this.query("SELECT * FROM " + definition_TABLE_NAME + " WHERE sense_id = \"" + sense_id + "\"");
        try {
            while (resultSet.next()) {
                result.put(resultSet.getString("language"), resultSet.getString("definition"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }
*/

    public Map<String, String> getDefinition(String sense_id) {
        Map<String, String> result;
        result = new HashMap<>();

        ResultSet resultSet = this.query("SELECT * FROM " + definition_TABLE_NAME + " WHERE sense_id = \"" + sense_id + "\" AND definition not like \"null\"");
        try {
            while (resultSet.next()) {
                result.put(resultSet.getString("language"), resultSet.getString("definition"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }


    public ArrayList<String[]> getIdTargetTypeFromSenseLinks() {
        ArrayList<String[]> result;
        result = new ArrayList<>();
        // j'ai mis type vraiment au cas ou..
        //String[] id_target_type = new String[3];

        ResultSet resultSet = this.query("SELECT * FROM " + sense_link_TABLE_NAME);
        try {
            while (resultSet.next()) {
                String[] id_target_type = new String[3];
                id_target_type[0] = resultSet.getString("id");
                id_target_type[1] = resultSet.getString("target");
                id_target_type[2] = resultSet.getString("type");
                System.out.println("â‰¥â‰¥â‰¥â‰¥ â‰¥â‰¥â‰¥â‰¥ id_target_type " + id_target_type[0] + ", " + id_target_type[1] + ", " + id_target_type[2]);
                result.add(id_target_type);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }


    public ArrayList<String> getIdForLex(String lex) {
        ArrayList<String> result;
        result = new ArrayList<>();

        ResultSet resultSet = this.query("SELECT id FROM " + lex_id_cf_gloss_TABLE_NAME + " WHERE lex = \"" + lex + "\"");
        try {
            while (resultSet.next()) {
            result.add(resultSet.getString("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }


    // pas forcement une bonne idee de renvoyer une liste...
    public ArrayList<String> getIdForLex(String lex, int homonym_number) {
        ArrayList<String> result;
        result = new ArrayList<>();

        ResultSet resultSet = this.query("SELECT id FROM " + homonym_number_TABLE_NAME + " WHERE lex = \"" + lex + "\" AND num_homonym = " + homonym_number);
        try {
            while (resultSet.next()) {
            result.add(resultSet.getString("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }


    public void addLanguage(String language)
    {
       try {
            statement.executeUpdate("insert into " + languages_TABLE_NAME + " values(\"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addLanguage  >>  Erreur dans la requette");
       }
    }

    public void addAlphabet(String alphabet)
    {
       try {
            statement.executeUpdate("insert into " + alphabets_TABLE_NAME + " values(\"" + alphabet + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addAlphabet  >>  Erreur dans la requette");
       }
    }

    public void addLetter(String letter, float rank, boolean isConsonant, boolean isInitial)
    {
       try {
            statement.executeUpdate("insert OR IGNORE into " + letters_TABLE_NAME + " values(\"" + letter + "\", " + rank + ", \"" + isConsonant +  "\", \"" + isInitial + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addAlphabet  >>  Erreur dans la requette : insert OR IGNORE into " + letters_TABLE_NAME + " values(\"" + letter + "\", " + rank + ", \"" + isConsonant + "\", \"" + isInitial + "\");");
       }
    }

    public void addCorrespondence(String local_letter, String ascii_correspondence)
    {
        try {
            statement.executeUpdate("insert into " + correspondence_TABLE_NAME + " values(\"" + local_letter + "\", \"" + ascii_correspondence + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addCorrespondence  >>  Erreur dans la requette");
        }
        //ContentValues values = new ContentValues();
        //values.put("local_letter", local_letter);
        //values.put("ascii_correspondence", ascii_correspondence);
        //db.insert(correspondence_TABLE_NAME, null, values);
    }

    public void addEntry(String lex, String id, String cf, String glossFR, String glossEN/*SQLiteDatabase sqLiteDatabase*/)
    {
        try {
           // statement.executeUpdate("insert into " + lex_id_cf_gloss_TABLE_NAME + " values(\"" + lex.replaceAll("\"","\"\"") + "\", \"" + id + "\", \"" + cf.replaceAll("\"","\"\"") + "\", \"" + gloss.replaceAll("\"","\"\"") + "\" , null);");
        	if(statement.executeUpdate("update " + lex_id_cf_gloss_TABLE_NAME + " set lex = \"" + lex.replaceAll("\"","\"\"") + "\", cf =\"" + cf.replaceAll("\"","\"\"") + "\", glossFR= \"" + glossFR.replaceAll("\"","\"\"") + "\", glossEN= \"" + glossEN.replaceAll("\"","\"\"") + "\" WHERE id =\""+id+"\";")==0) {
        		statement.executeUpdate("insert into " + lex_id_cf_gloss_TABLE_NAME + " values(\"" + lex.replaceAll("\"","\"\"") + "\", \"" + id + "\", \"" + cf.replaceAll("\"","\"\"") + "\", \"" + glossFR.replaceAll("\"","\"\"") + "\", \"" + glossEN.replaceAll("\"","\"\"") + "\" , null);");
        	}
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addEntry  >>  Erreur dans la requète");
        }
    }


    public void addAudioRepresentation(String id, int cpt_ar, String fileName, String audioFileFormat, String mediaType, String quality, String startPosition)
    {
        try {
            statement.executeUpdate("insert into " + audio_description_TABLE_NAME + " values(\"" + id + "\", " + cpt_ar + ", \"" + startPosition + "\", \"" + audioFileFormat + "\", \"" + mediaType + "\", \"" + fileName + "\", \"" + quality + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addAudioRepresentation  >>  Erreur dans la requète");
        }
    }


    public void addEntry(String id, int cpt_entry, String partofspeech)
    {
        try {
            statement.executeUpdate("insert into " + entry_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + partofspeech + "\");");
            //on créé les lex_id_cf_gloss ici pour y mettre le partofspeech, car il n'est récupérable qu'ici !
            statement.executeUpdate("insert into " + lex_id_cf_gloss_TABLE_NAME + " values(null, \"" + id + "\", null, null , null, \""+ partofspeech +"\");");
           // statement.executeUpdate("update " + lex_id_cf_gloss_TABLE_NAME + " set partofspeech = \""+ partofspeech + "\" WHERE id = "+ id + "");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addEntry  >>  Erreur dans la requette : insert into " + entry_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + partofspeech + "\");");
        }
    }


    public void addLemmaHTML(String id, int cpt_entry, String lemmahtmlblock)
    {
        try {
            statement.executeUpdate("insert into " + lemma_html_block_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + lemmahtmlblock + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addEntry  >>  Erreur dans la requette : insert into " + lemma_html_block_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + lemmahtmlblock + "\");");
        }
    }



    // added for picture
    public void addIllustration(String id, int cpt_entry, String fileName, String format, String mediaType)
    {
        try {
            statement.executeUpdate("insert into " + illustration_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + format + "\", \"" + mediaType + "\", \"" + fileName.replaceAll("\"","\"\"") + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addIllustration  >>  Erreur dans la requette : insert into " + illustration_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + format + "\", \"" + mediaType + "\", \"" + fileName + "\");");
        }
    }

    public void addDescription(String id, String[] definitions)
    {
        try 
        {
            for (String definition : definitions)
            {
                statement.executeUpdate("insert into " + word_description_TABLE_NAME + " values(\"" + id + "\", \"" + definition.replaceAll("\"","\"\"") + "\");");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addDescription  >>  Erreur dans la requette : insert into " + word_description_TABLE_NAME + " values(\"" + id + "\", \"" + "current_definition" + "\");");
        }
    }

    public void addDefinitions(ArrayList<String[]> def_list)
    {
        try {
            for(int cpt_def = 0; cpt_def < def_list.size(); cpt_def++)
            {
                System.out.println("insert into " + word_definition_TABLE_NAME + " values(\"" + def_list.get(cpt_def)[0] + "\", \"" + def_list.get(cpt_def)[1] + "\", \"" + def_list.get(cpt_def)[2] + "\");");
                statement.executeUpdate("insert into " + word_definition_TABLE_NAME + " values(\"" + def_list.get(cpt_def)[0] + "\", \"" + def_list.get(cpt_def)[1] + "\", \"" + def_list.get(cpt_def)[2].replaceAll("\"","\"\"") + "\");");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addDefinitions  >>  Erreur dans la requette");
        }
    }


    // @TODO verifier que cette fonction sert a qqchose (par rapport a addDefinitions)
    public void addExamples(ArrayList<String[]> ex_list) 
    {
        try {
            for(int cpt_def = 0; cpt_def < ex_list.size(); cpt_def++)
            {
                statement.executeUpdate("insert into " + word_example_TABLE_NAME + " values(\"" + ex_list.get(cpt_def)[0] + "\", \"" + ex_list.get(cpt_def)[1] + "\", \"" + ex_list.get(cpt_def)[2].replaceAll("\"","\"\"") + "\");");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addExamples  >>  Erreur dans la requète");
        }
    }

    public void addExample(String id, String value, String lang) 
    {
        try {
               statement.executeUpdate("insert into " + word_example_TABLE_NAME + " values(\"" + id + "\", \"" + lang + "\", \"" + value.replaceAll("\"","\"\"") + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("addExample  >>  Erreur dans la requète");
        }
    }


    public void addGrammar(String id, String grammar)
    {
        try {
            statement.executeUpdate("insert into " + word_grammar_TABLE_NAME + " values(\"" + id + "\", \"" + grammar.replaceAll("\"","\"\"") + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addGrammar  >>  Erreur dans la requette : insert into " + word_grammar_TABLE_NAME + " values(\"" + id + "\", \"" + grammar + "\");");
        }
    }


    public void addDictionaryInformation(ArrayList<String> info_list)
    {
        //ContentValues values = new ContentValues();
        try {
            for(int cpt_info = 0; cpt_info < info_list.size(); cpt_info++)
            {
                statement.executeUpdate("insert into " + dictionary_information_TABLE_NAME + " values(\"" + info_list.get(cpt_info) + "\");");
                //values.put("line", info_list.get(cpt_info));
                //db.insert(dictionary_information_TABLE_NAME, null, values);
            }
        } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addDictionaryInformation >> Erreur dans la requette");
        }
    }
    // Fin ajout pour sortie apk



    public void addLink(String id, String target_id, String type)
    {
        try {
            statement.executeUpdate("insert into " + link_TABLE_NAME + " values(\"" + id + "\", \"" + target_id + "\", \"" + type + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addLink  >>  Erreur dans la requette : insert into " + link_TABLE_NAME + " values(\"" + id + "\", \"" + target_id + "\", \"" + type + "\");");
        }
    }


    public void addSenseLink(String id, String target, String type)
    {
        try {
            statement.executeUpdate("insert into " + sense_link_TABLE_NAME + " values(\"" + id + "\", \"" + target + "\", \"" + type + "\", \"\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addSenseLink  >>  Erreur dans la requette : insert into " + sense_link_TABLE_NAME + " values(\"" + id + "\", \"" + target + "\", \"" + type + "\", \"\");");
        }
    }


    public void addTargetID4SenseLink(String target_id, String id, String target, String type)
    {
        try {
            statement.executeUpdate("update " + sense_link_TABLE_NAME + " set target_id = \"" + target_id + "\" where id = \"" + id + "\" AND target = \"" + target + "\" AND type = \"" + type + "\";");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addSenseLink  >>  Erreur dans la requette :update " + sense_link_TABLE_NAME + " set target_id = \"" + target_id + "\" where id = \"" + id + "\" AND target = \"" + target + "\" AND type = \"" + type + "\";"); 
        }
    }

    // ajout 16/11/2017
    public void addThesaurus(String sense_id, String type, String semantic_domain)
    {
        try {
            statement.executeUpdate("insert into " + thesaurus_TABLE_NAME + " values(\"" + sense_id + "\", \"" + type + "\", \"" + semantic_domain + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addThesaurus >> Erreur dans la requette : insert into " + thesaurus_TABLE_NAME + " values(\"" + sense_id + "\", \"" + type + "\", \"" + semantic_domain + "\");");
        }
    }

    // ajout 14/12/2017
    public void addPdlPdv(String sense_id, String pdl, String pdv)
    {
        try {
            statement.executeUpdate("insert into " + pdl_pdv_TABLE_NAME + " values(\"" + sense_id + "\", \"" + pdl + "\", \"" + pdv + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addPdlPdv >> Erreur dans la requette : insert into " + pdl_pdv_TABLE_NAME + " values(\"" + sense_id + "\", \"" + pdl + "\", \"" + pdv + "\");");
        }
    }

    public void addScientificName(String sense_id, String scientific_name, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + scientific_name_TABLE_NAME + " values(\"" + sense_id + "\", \"" + (scientific_name == null?"null":scientific_name.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addScientificName  >>  Erreur dans la requette : insert OR IGNORE into " + scientific_name_TABLE_NAME + " values(\"" + sense_id + "\", \"" + scientific_name.replaceAll("\"","\"\"") + "\", \"" + language + "\");");
       }
    }


    // ajout 20/02/2018 
    public void addLexNote(String id, int cpt_entry, String type, String note, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + lex_note_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + type + "\", \"" + note.replaceAll("\"","\"\"") + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addLexNote  >>  Erreur dans la requette : insert OR IGNORE into " + lex_note_TABLE_NAME + " values(\"" + id + "\", \"" + type + "\", \"" + note.replaceAll("\"","\"\"") + "\", \"" + language + "\" AND cpt_entry = " + cpt_entry + ");");
       }
    }

    public void addUsage(String sense_id, String usage, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + usage_TABLE_NAME + " values(\"" + sense_id + "\", \"" + (usage == null?"null":usage.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addUsage  >>  Erreur dans la requette : insert OR IGNORE into " + usage_TABLE_NAME + " values(\"" + sense_id + "\", \"" + usage.replaceAll("\"","\"\"") + "\", \"" + language + "\");");
       }
    }

    public void addSenseStatment(String sense_id, String note, String note_type, String language)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + statement_TABLE_NAME + " values(\"" + sense_id + "\", \"" + (note == null?"null":note.replaceAll("\"","\"\"")) + "\", \"" + (note_type == null?"null":note_type.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addSenseStatment  >>  Erreur dans la requette : insert OR IGNORE into " + statement_TABLE_NAME + " values(\"" + sense_id + "\", \"" + (note == null?"null":note.replaceAll("\"","\"\"")) + "\", \"" + (note_type == null?"null":note_type.replaceAll("\"","\"\"")) + "\", \"" + language + "\");");
       }
    }

    public void addVariant(String id, String variant_form)
    {
       try {
           statement.executeUpdate("insert OR IGNORE into " + variant_TABLE_NAME + " values(\"" + id + "\", \"" + variant_form + "\");");
       } catch (SQLException e) {
           e.printStackTrace();
           System.out.println("addVariant  >>  Erreur dans la requette : insert OR IGNORE into " + variant_TABLE_NAME + " values(\"" + id + "\", \"" + variant_form + "\");");
       }
    }

/*
    public void addEntry(String id, int cpt_entry, String partofspeech)
    {
        try {
            statement.executeUpdate("insert into " + entry_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + partofspeech + "\");");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addEntry  >>  Erreur dans la requette : insert into " + entry_TABLE_NAME + " values(\"" + id + "\", " + cpt_entry + ", \"" + partofspeech + "\");");
        }
    }
*/

    public void updateEntryPartOfSpeech(String id, int cpt_entry, String partofspeech)
    {
        try {
            statement.executeUpdate("update " + entry_TABLE_NAME + " set partofspeech = \"" + partofspeech + "\" where id = \"" + id + "\" AND cpt_entry = " + cpt_entry + ";");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("addSenseLink  >>  Erreur dans la requette :update " + entry_TABLE_NAME + " set partofspeech = \"" + partofspeech + "\" where id = \"" + id + "\" AND cpt_entry = \"" + cpt_entry + ";");
        }
    }


    public Map<Integer, String> getEntry(String word)
    {
        Map<Integer, String> entry = new HashMap<Integer, String>();
        //ArrayList<String> partofspeech_array = new ArrayList<>();
        ResultSet resultSet = this.query("SELECT * FROM " + entry_TABLE_NAME + " WHERE id LIKE \"" + word + "\"");
        try {
            while (resultSet.next()) {
                entry.put(resultSet.getInt("cpt_entry"), resultSet.getString("partofspeech"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entry;
    }


    // @TODO faire sans resultSet
    public String getLemma_html_block(String id, int cpt_entry) {
        String result = "";
        ResultSet resultSet = this.query("SELECT DISTINCT * FROM "+lemma_html_block_TABLE_NAME+ " WHERE id= \"" + id +"\" AND cpt_entry = " + cpt_entry);
        
        try {
            while (resultSet.next()) {
                result = resultSet.getString("lemma_html_block");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }


    public Map<Integer, String> getSense(String id, int cpt_entry) {
        Map<Integer, String> result;
        result = new HashMap<>();

        ResultSet resultSet = this.query("SELECT * FROM " + sense_TABLE_NAME + " WHERE id = \"" + id +"\" AND cpt_entry = " + cpt_entry);

        try {
            while (resultSet.next()) {
                result.put(resultSet.getInt("cpt_entry"), resultSet.getString("sense_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

/*
        if (c.moveToFirst()) {
            do {
                result.put(c.getInt(c.getColumnIndex("cpt_entry")), c.getString(c.getColumnIndex("sense_id")));
            }
            while (c.moveToNext());
            c.close();
        }
*/
        return result;
    }



    public ArrayList<String> getSenseId(String id, int cpt_entry)
    {
        ArrayList<String> result = new ArrayList<>();
        ResultSet resultSet = this.query("SELECT sense_id FROM " + sense_TABLE_NAME + " WHERE id = \"" + id +"\" AND cpt_entry = " + cpt_entry);

        try {
            while (resultSet.next()) {
                result.add(resultSet.getString("sense_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public ArrayList<String> getIllustrationFilesNames() { return getIllustrationFilesNames(false);}
    public ArrayList<String> getUniqueIllustrationFilesNames() { return getIllustrationFilesNames(true);}

    public ArrayList<String> getIllustrationFilesNames(boolean unique)
    {
        ArrayList<String> illustrationFilesNames = new ArrayList<>();
        ResultSet resultSet = this.query("SELECT " + (unique?"DISTINCT ":"") + "* FROM " + illustration_TABLE_NAME);
        try {
            while (resultSet.next()) {
                illustrationFilesNames.add(resultSet.getString("fileName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return illustrationFilesNames;
    }



    public Map<Integer, String> getUniqueAudioFilesNames()
    {
        Map<Integer, String> audioFilesNames = new HashMap<>();
        //ResultSet resultSet = this.query("SELECT DISTINCT fileName, ROWID FROM " + audio_description_TABLE_NAME);
        ResultSet resultSet = this.query("SELECT fileName, MIN (ROWID) AS line FROM " + audio_description_TABLE_NAME + " group by fileName");
        try {
            while (resultSet.next()) {
                audioFilesNames.put(resultSet.getInt("line"), resultSet.getString("fileName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return audioFilesNames;
    }

    public ArrayList<String> getAudioFilesNames()
    {
        ArrayList<String> audioFilesNames = new ArrayList<>();
        ResultSet resultSet = this.query("SELECT * FROM " + audio_description_TABLE_NAME);
        try {
            while (resultSet.next()) {
                audioFilesNames.add(resultSet.getString("fileName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return audioFilesNames;
    }


    public void close() {
        try {
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
