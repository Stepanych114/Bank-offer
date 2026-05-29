package model;

public class Company {

    private String name;
    private String okved;
    private String okvedDescription;
    private String ogrn;
    private String regDate;
    private double capital;
    private String directorName;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getOkved() { return okved; }
    public void setOkved(String okved) { this.okved = okved; }

    public String getOkvedDescription() { return okvedDescription; }
    public void setOkvedDescription(String okvedDescription) { this.okvedDescription = okvedDescription; }

    public String getOgrn() { return ogrn; }
    public void setOgrn(String ogrn) { this.ogrn = ogrn; }

    public String getRegDate() { return regDate; }
    public void setRegDate(String regDate) { this.regDate = regDate; }

    public double getCapital() { return capital; }
    public void setCapital(double capital) { this.capital = capital; }

    public String getDirectorName() { return directorName; }
    public void setDirectorName(String directorName) { this.directorName = directorName; }
}