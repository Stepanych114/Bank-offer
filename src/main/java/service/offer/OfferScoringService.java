package service.offer;

import model.Features;

import java.util.*;

public class OfferScoringService {

    public Map<String, Integer> score(Features f,
                                      Map<String, Object> config) {
        Map<String, Integer> result = new HashMap<>();
        List<Map<String, Object>> offers =
                (List<Map<String, Object>>) config.get("offers");
        for (Map<String, Object> o : offers) {
            String id = (String) o.get("id");
            double score = ((Number) o.get("baseScore")).doubleValue();
            //Проверка отрасли и применение весового коэффициента
            List<String> industries =
                    (List<String>) o.get("industries");
            double industryWeight = f.getIndustryWeight();
            if (industries.contains("all")) {
                score += 10 * industryWeight;
            } else if (industries.contains(f.getIndustry())) {
                score += 30 * industryWeight;
            }
            //Дополнительный коэффициент сегмента бизнеса
            Map<String, Integer> boosts =
                    (Map<String, Integer>) o.get("segmentBoost");
            if (boosts != null) {
                score += boosts.getOrDefault(f.getSegment(), 0);
            }
            //Уменьшение оценки с учетом уровня риска
            score -= f.getRiskLevel() * 0.35;
            //Корректировка score по категории капитала
            String capitalTier = f.getCapitalTier();
            if ("low".equals(capitalTier)) {
                if ("LOAN".equals(id))
                    score -= 15;
                if ("RKO".equals(id))
                    score += 5;
            }
            if ("high".equals(capitalTier)) {
                if ("LOAN".equals(id))
                    score += 15;
                if ("DEPOSITS".equals(id))
                    score += 20;
            }
            //Ограничение значения score диапазоном 0–100
            result.put(id, clamp((int) Math.round(score)));
        }
        return result;
    }
    private int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}