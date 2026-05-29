package service.offer;

import model.Company;
import java.util.List;

public class OfferLetterService {

    public String generateLetter(Company c, List<String> offers) {

        String name = (c.getDirectorName() != null)
                ? c.getDirectorName()
                : "Руководитель организации";

        StringBuilder sb = new StringBuilder();

        sb.append("Уважаемый(ая) ").append(name).append("!\n\n");
        sb.append("Мы подготовили для вашей компании персональные банковские предложения ")
                .append("на основе анализа профиля бизнеса.\n\n");

        sb.append("Компания: ").append(c.getName()).append("\n");
        sb.append("ОКВЭД: ").append(c.getOkved());

        if (c.getOkvedDescription() != null
                && !c.getOkvedDescription().isBlank()) {

            sb.append(" — ")
                    .append(c.getOkvedDescription());
        }

        sb.append("\n");
        sb.append("Дата регистрации: ").append(c.getRegDate()).append("\n");
        sb.append("Уставный капитал: ").append(c.getCapital()).append("\n\n");

        sb.append("Рекомендуемые решения для вашего бизнеса:\n\n");

        for (String offer : offers) {

            String[] p = offer.split("\\|");

            sb.append("• ").append(p[0]).append("\n");
            sb.append("  ").append(p[1]).append("\n");
            sb.append("  ").append(p[2]).append("\n\n");
        }
        sb.append("Предложения сформированы автоматически на основе анализа ")
                .append("финансовых и отраслевых характеристик вашей организации.\n\n");
        sb.append("С уважением,\nВаш банк");

        return sb.toString();
    }
}