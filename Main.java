import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Iterator;
import java.util.Scanner;

public class Main {


    public static void main(String[] args) {
        SearchEngine s= new SearchEngine();

        String[]searchWords = new String[1000];
        try (BufferedReader br = new BufferedReader(new FileReader("search.txt"))) {
            String line;
            for(int i=0;i<searchWords.length;i++){
                line = br.readLine();
                if(line!=null)   searchWords[i]=line;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        double totalSearchTime=0;
        for(String word:searchWords){
            if(word==null)continue;
            totalSearchTime+=s.search(word);
        }
        System.out.println("Avg. Search Time : "+ totalSearchTime/1000+" ms.");

        Scanner sc= new Scanner(System.in);
        while(true) {
            System.out.print("> Enter ID or text : ");
            String input=sc.nextLine();
            s.search(input);
        }//end while

    }





}