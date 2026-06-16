import java.util.Scanner;

/*CLASSE PRINCIPALE A EXECUTER AU LANCEMENT*/
public class CreerBDD {

	public static void main(String[] args) {
		String[] nomDico = new String[2];
		//nomDico[0]= "D:\\DicoToolbox_creator\\derniere_version\\res";
		//nomDico[1]= "D:\\DicoToolbox_creator\\derniere_version\\res\\test1out.db";
		Scanner sc = new Scanner(System.in);
		System.out.println(" ### Création de la base de données pour l'application Android Nengee ### ");
		System.out.println("---------------------------------------------------------------------------");
		System.out.println("Veuillez saisir la langue du dictionnaire : ");
		System.out.print("->");
		String langue = sc.nextLine().trim();
		System.out.println("Veuillez saisir le chemin vers le dossier 'res' contenant les fichiers utilisés : ");
		System.out.print("->");
		String pathRes = sc.nextLine().trim();
		System.out.println("Veuillez saisir le chemin vers la base de données SQLite (.db) : ");
		System.out.print("->");
		String pathDB = sc.nextLine().trim();
		sc.close();
		nomDico[0]= pathRes;
		nomDico[1]= pathDB;
		Main.main1(nomDico, langue);
		System.out.println("---------------------------------------------------------------------------");
		System.out.println("Traitement terminé, vous trouverez la Base de données crée ici : "+pathDB);
	}

}
