package model;

public class Features {

    private double age;
    private String industry;
    private double industryWeight;
    private String segment;
    private String businessType;
    private String capitalTier;
    private int riskLevel;
    private double capital;

    public double getAge() { return age; }
    public void setAge(double age) { this.age = age; }

    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }

    public double getIndustryWeight() { return industryWeight; }
    public void setIndustryWeight(double industryWeight) { this.industryWeight = industryWeight; }

    public String getSegment() { return segment; }
    public void setSegment(String segment) { this.segment = segment; }

    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }

    public String getCapitalTier() { return capitalTier; }
    public void setCapitalTier(String capitalTier) { this.capitalTier = capitalTier; }

    public int getRiskLevel() { return riskLevel; }
    public void setRiskLevel(int riskLevel) { this.riskLevel = riskLevel; }

    public double getCapital() { return capital; }
    public void setCapital(double capital) { this.capital = capital; }
}