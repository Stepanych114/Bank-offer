package service.offer;

import model.Features;

import java.util.*;

public class OfferService {

    private final OfferScoringService scoring = new OfferScoringService();

    public List<String> generate(Features features,
                                 Map<String, Object> config) {

        Map<String, Integer> scores =
                scoring.score(features, config);

        List<Map<String, Object>> offers =
                (List<Map<String, Object>>) config.get("offers");

        offers.sort((a, b) ->
                Integer.compare(
                        scores.getOrDefault(b.get("id"), 0),
                        scores.getOrDefault(a.get("id"), 0)
                )
        );

        List<String> result = new ArrayList<>();

        for (int i = 0; i < Math.min(3, offers.size()); i++) {

            Map<String, Object> o = offers.get(i);

            String id = (String) o.get("id");
            Integer score = scores.getOrDefault(id, 0);

            result.add(
                    o.get("title") + "|" +
                            o.get("desc") + "|" +
                            "Релевантность: " + score + "/100"
            );
        }
        return result;
    }
}