package service.feature;

import model.Company;
import model.Features;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

public class FeatureService {

    public Features build(Company c, Map<String, Object> config) {

        Features f = new Features();

        int age = calculateAge(c.getRegDate());

        //Определение отрасли и её веса из config
        IndustryMatch industryMatch =
                detectIndustry(c.getOkved(), config);

        f.setIndustry(industryMatch.getIndustry());
        f.setIndustryWeight(industryMatch.getWeight());

        //Определение сегмента компании
        f.setSegment(detectSegment(age));

        //Тип бизнеса
        f.setBusinessType(industryMatch.getIndustry());

        //Возраст компании
        f.setAge(age);

        //Уставный капитал
        f.setCapital(c.getCapital());

        //Категория капитала
        f.setCapitalTier(capitalTier(c.getCapital()));

        //Расчёт уровня риска
        f.setRiskLevel(calculateRisk(c, age));

        return f;
    }

    //Определение отрасли по ОКВЭД через config
    private IndustryMatch detectIndustry(String okved,
                                         Map<String, Object> config) {

        Map<String, Map<String, Object>> industries =
                (Map<String, Map<String, Object>>) config.get("industries");

        for (Map.Entry<String, Map<String, Object>> entry : industries.entrySet()) {

            String industryName = entry.getKey();
            Map<String, Object> value = entry.getValue();

            List<String> okvedList =
                    (List<String>) value.get("okved");

            for (String prefix : okvedList) {

                if (okved != null && okved.startsWith(prefix)) {

                    double weight =
                            ((Number) value.get("weight")).doubleValue();

                    return new IndustryMatch(industryName, weight);
                }
            }
        }

        return new IndustryMatch("other", 1.0);
    }

    //Расчёт возраста компании
    private int calculateAge(String regDate) {

        try {

            DateTimeFormatter fmt =
                    DateTimeFormatter.ofPattern("dd.MM.yyyy");

            LocalDate date = LocalDate.parse(regDate, fmt);

            return (int) ChronoUnit.YEARS.between(date, LocalDate.now());

        } catch (Exception e) {
            return 0;
        }
    }

    //Определение сегмента компании
    private String detectSegment(int age) {
        if (age < 3) return "startup";
        if (age < 10) return "growth";
        return "mature";
    }

    //Определение категории капитала
    private String capitalTier(double capital) {
        if (capital < 10000) return "low";
        if (capital < 50000) return "medium";
        return "high";
    }

    //Расчёт уровня риска компании
    private int calculateRisk(Company c, int age) {

        int risk = 50;

        if (age < 3) risk += 20;
        if (age > 10) risk -= 15;

        if (c.getCapital() < 10000) risk += 15;
        if (c.getCapital() > 50000) risk -= 10;

        if (c.getOkved() != null &&
                c.getOkved().startsWith("86")) {
            risk -= 10;
        }

        return Math.max(0, Math.min(100, risk));
    }

    //Вспомогательный класс для хранения отрасли и веса
    public static class IndustryMatch {

        private final String industry;
        private final double weight;

        public IndustryMatch(String industry, double weight) {

            this.industry = industry;
            this.weight = weight;
        }

        public String getIndustry() {
            return industry;
        }

        public double getWeight() {
            return weight;
        }
    }
}