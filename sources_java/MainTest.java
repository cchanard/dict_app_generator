import static org.junit.jupiter.api.Assertions.*;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

class MainTest {

	@Test
	void test() {
		String[] nomDico = new String[2];
		//nomDico[0]= "D:\\DicoToolbox_creator\\derniere_version\\res";
		//nomDico[1]= "D:\\DicoToolbox_creator\\derniere_version\\res\\test1out.db";
		Scanner sc = new Scanner(System.in);
		System.out.println("Veuillez saisir le chemin vers le dossier 'res' contenant les fichiers du dictionnaire et les paramètres : ");
		String pathRes = sc.nextLine().trim();
		System.out.println("Veuillez saisir le chemin vers la base de données SQLite (.db) : ");
		String pathDB = sc.nextLine().trim();
		nomDico[0]= pathRes;
		nomDico[1]= pathDB;
		Main.main1(nomDico,"Nengee");
	}

}

