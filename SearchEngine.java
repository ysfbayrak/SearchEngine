import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Iterator;
import java.util.Scanner;

public class SearchEngine {

    private double LOAD_FACTOR=0.5;   // 0.5 or 0.8
    private String HASH_FUNC="PAF";   // "SSF" or "PAF"
    private String PROBING="DH";      // "LP" or "DH"
    private boolean limitArticles=false; //For SSF - true : Limit articles to 5000 / false: process all the articles.

    //Initializing required HashMaps
    HashMap<String,Article> articleMap = new HashMap<>(LOAD_FACTOR,HASH_FUNC,PROBING);
    HashMap<String,HashMap<String,Integer>> indexMap = new HashMap<>(LOAD_FACTOR,HASH_FUNC,PROBING);
    HashMap<String,Integer> stopWords = new HashMap<>(LOAD_FACTOR,HASH_FUNC,PROBING);

    public SearchEngine(){


        System.out.println("TEST: " + HASH_FUNC + " - " + PROBING + " - LF:" + LOAD_FACTOR);


        String DELIMITERS = "[-+=" +
                " " +        //space
                "\r\n " +    //carriage return line fit
                "1234567890" + //numbers
                "’'\"" +       // apostrophe
                "(){}<>\\[\\]" + // brackets
                ":" +        // colon
                "," +        // comma
                "‒–—―" +     // dashes
                "…" +        // ellipsis
                "!" +        // exclamation mark
                "." +        // full stop/period
                "«»" +       // guillemets
                "-‐" +       // hyphen
                "?" +        // question mark
                "‘’“”" +     // quotation marks
                ";" +        // semicolon
                "/" +        // slash/stroke
                "⁄" +        // solidus
                "␠" +        // space?
                "·" +        // interpunct
                "&" +        // ampersand
                "@" +        // at sign
                "*" +        // asterisk
                "\\" +       // backslash
                "•" +        // bullet
                "^" +        // caret
                "¤¢$€£¥₩₪" + // currency
                "†‡" +       // dagger
                "°" +        // degree
                "¡" +        // inverted exclamation point
                "¿" +        // inverted question mark
                "¬" +        // negation
                "#" +        // number sign (hashtag)
                "№" +        // numero sign ()
                "%‰‱" +      // percent and related signs
                "¶" +        // pilcrow
                "′" +        // prime
                "§" +        // section sign
                "~" +        // tilde/swung dash
                "¨" +        // umlaut/diaeresis
                "_" +        // underscore/understrike
                "|¦" +       // vertical/pipe/broken bar
                "⁂" +        // asterism
                "☞" +        // index/fist
                "∴" +        // therefore sign
                "‽" +        // interrobang
                "※" +          // reference mark
                "]";


        long indexingStartTime = System.nanoTime();


        try (BufferedReader br = new BufferedReader(new FileReader("stop_words_en.txt"))) {
            String line;
            while ((line = br.readLine()) != null) stopWords.add(line,1);
        } catch (IOException e) {
            e.printStackTrace();
        }


        try (BufferedReader br = new BufferedReader(new FileReader("CNN_Articels_1000.csv"))) {
            String line;
            br.readLine(); // Skip the header line
            int lineCount=0;
            while ((line = br.readLine()) != null) {

                if(HASH_FUNC.equals("SSF")&&limitArticles){
                    lineCount++;
                    if(lineCount>5000)break;
                }


                String[] parts = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");
                Article temp = new Article();

                if (parts.length > 0) temp.setID(parts[0]);
                if (parts.length > 1) temp.setAuthor(parts[1]);
                if (parts.length > 2) temp.setDatePublished(parts[2]);
                if (parts.length > 3) temp.setCategory(parts[3]);
                if (parts.length > 4) temp.setSection(parts[4]);
                if (parts.length > 5) temp.setUrl(parts[5]);
                if (parts.length > 6) temp.setHeadline(parts[6]);
                if (parts.length > 7) temp.setDescription(parts[7]);
                if (parts.length > 8) temp.setKeywords(parts[8]);
                if (parts.length > 9) temp.setSecondHeadline(parts[9]);
                if (parts.length > 10) temp.setArticleText(parts[10]);

                articleMap.add(temp.getID(),temp);

                String[] words = temp.getArticleText().toLowerCase().split(DELIMITERS+ "+");

                for (String word : words) {
                    if (stopWords.getValue(word) != null)continue;
                    HashMap<String, Integer> countMap = indexMap.getValue(word);
                    if (countMap == null) {
                        // New word: Create a new map for it and add to index
                        countMap = new HashMap<>(LOAD_FACTOR,HASH_FUNC,PROBING);
                        countMap.add(temp.getID(), 1);
                        indexMap.add(word, countMap);
                    }
                    else {
                        // Word exists: Update the count for this article ID
                        if (countMap.getValue(temp.getID()) == null) countMap.add(temp.getID(), 1);
                        else countMap.add(temp.getID(), countMap.getValue(temp.getID()) + 1);
                    }
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        long indexingFinishTime = System.nanoTime();
        long indexingElapsedNano = indexingFinishTime - indexingStartTime;
        double indexingElapsed = (double) indexingElapsedNano / 1_000_000_000.0;
        System.out.println("Indexing time : "+ indexingElapsed+" seconds");
        System.out.println("Total Collisions: "+(articleMap.getCollisionCount()+ indexMap.getCollisionCount()+stopWords.getCollisionCount()));



    }

    public double search(String text){ return searchByText(text,articleMap,stopWords,indexMap);}

    public  double searchByText(String text,HashMap<String,Article>articleMap,
                                      HashMap<String,Integer>stopWords,
                                      HashMap<String,HashMap<String,Integer>>indexMap){

        long searchStartTime = System.nanoTime();
        long searchFinishTime=0;
        double searchElapsedTime=0;

        String DELIMITERS = "[-+=" +
                " " +        //space
                "\r\n " +    //carriage return line fit
                "1234567890" + //numbers
                "’'\"" +       // apostrophe
                "(){}<>\\[\\]" + // brackets
                ":" +        // colon
                "," +        // comma
                "‒–—―" +     // dashes
                "…" +        // ellipsis
                "!" +        // exclamation mark
                "." +        // full stop/period
                "«»" +       // guillemets
                "-‐" +       // hyphen
                "?" +        // question mark
                "‘’“”" +     // quotation marks
                ";" +        // semicolon
                "/" +        // slash/stroke
                "⁄" +        // solidus
                "␠" +        // space?
                "·" +        // interpunct
                "&" +        // ampersand
                "@" +        // at sign
                "*" +        // asterisk
                "\\" +       // backslash
                "•" +        // bullet
                "^" +        // caret
                "¤¢$€£¥₩₪" + // currency
                "†‡" +       // dagger
                "°" +        // degree
                "¡" +        // inverted exclamation point
                "¿" +        // inverted question mark
                "¬" +        // negation
                "#" +        // number sign (hashtag)
                "№" +        // numero sign ()
                "%‰‱" +      // percent and related signs
                "¶" +        // pilcrow
                "′" +        // prime
                "§" +        // section sign
                "~" +        // tilde/swung dash
                "¨" +        // umlaut/diaeresis
                "_" +        // underscore/understrike
                "|¦" +       // vertical/pipe/broken bar
                "⁂" +        // asterism
                "☞" +        // index/fist
                "∴" +        // therefore sign
                "‽" +        // interrobang
                "※" +          // reference mark
                "]";

        System.out.println();
        Article target =articleMap.getValue(text);
        if(target!=null){
            //User searched an ID
            searchFinishTime = System.nanoTime();

            target.printArticleDetails();

            long searchElapsedNano = searchFinishTime - searchStartTime;
            searchElapsedTime = (double) searchElapsedNano / 1_000_000.0;
            System.out.println("Search time : "+ searchElapsedTime+" ms.");

        }
        else{
            String[]tokens=text.toLowerCase().split(DELIMITERS+ "+");
            HashMap<String,Integer> scoresMap= new HashMap<>(LOAD_FACTOR,HASH_FUNC,PROBING);

            for(String token : tokens){
                if(stopWords.getValue(token)!=null)continue;

                HashMap<String,Integer> tokensCountMap = indexMap.getValue(token) ;
                if(tokensCountMap==null) continue;

                Iterator<String> it = tokensCountMap.getKeyIterator();
                while (it.hasNext()) {
                    String ID = it.next();
                    int count = tokensCountMap.getValue(ID);
                    Integer score = scoresMap.getValue(ID);
                    if (score == null) scoresMap.add(ID, count);
                    // If the article already has a score from previous words, add the new count to it
                    else scoresMap.add(ID, score + count);
                }
            }

            java.util.ArrayList<String> sortedIDs = new java.util.ArrayList<>();
            Iterator<String> keyIterator = scoresMap.getKeyIterator();
            while (keyIterator.hasNext()) sortedIDs.add(keyIterator.next());

            sortedIDs.sort((id1, id2) -> {
                int score1 = scoresMap.getValue(id1);
                int score2 = scoresMap.getValue(id2);

                return Integer.compare(score2, score1);
            });



            searchFinishTime = System.nanoTime();
            long searchElapsedNano = searchFinishTime - searchStartTime;
            searchElapsedTime = (double) searchElapsedNano / 1_000_000.0;


            System.out.println("Query : "+text);
            if(sortedIDs.isEmpty()) System.out.println("No relevant articles found.");
            else{
                System.out.println("Top five relevant articles: ");
                int count=0;
                for (String id : sortedIDs) {
                    if (count>=5) break;
                    int score=scoresMap.getValue(id);
                    Article art=articleMap.getValue(id);
                    if (art!=null) System.out.println((count + 1)+" - "+ "ID: ("+id+") Score: ("+score+") "+art.getHeadline());
                    count++;
                }
            }
            System.out.println("Search time : "+ searchElapsedTime+" ms.");

        }
        return searchElapsedTime;
    }

}
