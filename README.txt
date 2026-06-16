
--------------------------------------------------------------------------------------------------------------------------------------------
|		CREATION DE LA BASE DE DONNEES POUR L'APPLICATION DICTIONNAIRE ANDROID A PARTIR DU FICHIER MDF (.txt)                      |
--------------------------------------------------------------------------------------------------------------------------------------------
#
# L'application de création de la BDD pour l'appli Android des dictionnaires se trouve dans le JAR exécutable nommé "Nengee_BDD_generator.jar".
# Il peut être exécuté par une fenêtre de console avec l'instruction "java -jar [nomDuFichier.jar]". 
# Une fois lancé, l'application vous demandera 3 informations : 
# - la langue du dictionnaire
# - la localisation du fichier "res" contenant les fichiers nécessaires à la création de la BDD
# - le nom de la BDD à créer 
# (vous pouvez spécifier le nom d'une ancienne version qui sera alors écrasée, ou spécifier un nom inexistant pour créer une nouvelle BDD.)
#
# Les sources en java de l'application se trouvent dans le dossier "sources" de ce répertoire.
# Les dossier "res" nécessaire au lancement de l'application pour le dictionnaire Nengee  se trouve à la racine de ce répertoire.
#
#
#
#
# Le dossier "res" contient les répertoires où doivent se trouver les audios et images, le fichier MDF (format .txt) du dictionnaire à sa racine,
#  et le fichier de configuration "dictionnaire.txt.settings" dont voici un exemple d'origine prévu pour le dictionnaire Nengee :
#
#------------------------------------------------------------------#
|# syntaxe : [etiquette] : [type du champ] - [langue du champ]	   |
|								   |
|de : definition - fra						   |
|dn : definition - eng						   |
|ge : glossFR - fra						   |
|gn : glossEN - eng					 	   |
|ue : usage - fra						   |
|un : usage - eng						   |
|xv : context - Nengee						   |
|xe : context - fra						   |
|xn : context - eng						   |
|tr : context - fra						   |
|sc : scientific_name - fr					   |
|th : category - thesaurus - fra				   |
|comp : lex_note - comp - fra					   |
|mot : lex_note - motivation - fra				   |
|								   |
#------------------------------------------------------------------#


# /!\ Attention, chaque langue présente dans le fichier "dicionnaire.txt.settings" sera ajouté dans la BDD, n'oubliez pas de supprimer les champs
# 	dans des langues non utilisées !









______________________________________________________________________________________________________________________________________________
 							!!! PASSEZ UNE BONNE JOURNEE !!!