public class Article {
//ID,Author,Date published,Category,Section,Url,Headline,Description,Keywords,Second headline,Article text
    private String ID;
    private String Author;
    private String datePublished;
    private String Category;
    private String Section;
    private String url;
    private String Headline;
    private String Description;
    private String Keywords;
    private String secondHeadline;
    private String articleText;

    public Article(){

    }
    public String getID() {
        return ID;
    }

    public String getAuthor() {
        return Author;
    }

    public String getDatePublished() {
        return datePublished;
    }

    public String getCategory() {
        return Category;
    }

    public String getSection() {
        return Section;
    }

    public String getUrl() {
        return url;
    }

    public String getHeadline() {
        return Headline;
    }

    public String getDescription() {
        return Description;
    }

    public String getKeywords() {
        return Keywords;
    }

    public String getSecondHeadline() {
        return secondHeadline;
    }

    public String getArticleText() {
        return articleText;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setAuthor(String Author) {
        this.Author = Author;
    }

    public void setDatePublished(String datePublished) {
        this.datePublished = datePublished;
    }

    public void setCategory(String Category) {
        this.Category = Category;
    }

    public void setSection(String Section) {
        this.Section = Section;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setHeadline(String Headline) {
        this.Headline = Headline;
    }

    public void setDescription(String Description) {
        this.Description = Description;
    }

    public void setKeywords(String Keywords) {
        this.Keywords = Keywords;
    }

    public void setSecondHeadline(String secondHeadline) {
        this.secondHeadline = secondHeadline;
    }

    public void setArticleText(String articleText) {
        this.articleText = articleText;
    }

    public void printArticleDetails() {
        System.out.println("Article Info     ");
        System.out.println("ID              : " + getID());
        System.out.println("Author          : " + getAuthor());
        System.out.println("Date Published  : " + getDatePublished());
        System.out.println("Category        : " + getCategory());
        System.out.println("Section         : " + getSection());
        System.out.println("URL             : " + getUrl());
        System.out.println("Headline        : " + getHeadline());
        System.out.println("Description     : " + getDescription());
        System.out.println("Keywords        : " + getKeywords());
        System.out.println("Second Headline : " + getSecondHeadline());
        System.out.println("Article Text    : " + getArticleText());
        System.out.println();
    }

}
