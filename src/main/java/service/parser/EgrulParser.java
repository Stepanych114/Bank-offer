package service.parser;

import model.Company;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EgrulParser {

    public Company parsePdf(File file) {

        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            //Нормализация
            text = text.replace("\n", " ")
                    .replaceAll("\\s+", " ");
            Company c = new Company();
            //Название компании
            Matcher name = Pattern
                    .compile("\"(.*?)\"").matcher(text);
            if (name.find()) {
                c.setName(name.group(1));
            }
            //ОКВЭД(код+описание)
            Matcher okved = Pattern
                    .compile
                            (
                    "(\\d{2}\\.\\d{2})\\s+([А-Яа-яA-Za-z\\s\\-]+)"
            ).matcher(text);
            if (okved.find()) {
                c.setOkved(okved.group(1));
                c.setOkvedDescription(okved.group(2).trim());
            }
            //ОГРН
            Matcher ogrn = Pattern
                    .compile("\\b\\d{13}\\b").matcher(text);
            if (ogrn.find()) {
                c.setOgrn(ogrn.group());
            }
            //Дата регистрации
            Matcher date = Pattern
                    .compile(
                    "Дата присвоения ОГРН\\s*(\\d{2}\\.\\d{2}\\.\\d{4})"
            ).matcher(text);
            if (date.find()) {
                c.setRegDate(date.group(1));
            } else {
                Matcher date2 = Pattern
                        .compile(
                        "Дата регистрации[^0-9]*(\\d{2}\\.\\d{2}\\.\\d{4})"
                ).matcher(text);

                if (date2.find()) {
                    c.setRegDate(date2.group(1));
                }
            }
            //Уставный капитал
            Matcher cap = Pattern
                    .compile(
                    "УСТАВНЫЙ КАПИТАЛ.*?Размер \\(в рублях\\)\\s*(\\d+)",
                    Pattern.DOTALL
            ).matcher(text);
            if (cap.find()) {
                c.setCapital(Double.parseDouble(cap.group(1)));
            } else {
                c.setCapital(0);
            }
            //Руководитель(ФИО)
            Matcher director = Pattern
                    .compile(
                    "Фамилия\\s+Имя\\s+Отчество(.*?)ИНН",
                    Pattern.DOTALL
            ).matcher(text);
            if (director.find()) {

                String block = director.group(1);

                block = block.replaceAll("[^А-ЯЁа-яё\\s]", " ");
                block = block.replaceAll("\\s+", " ").trim();
                String[] words = block.split(" ");
                //Фио
                for (int i = 0; i < words.length - 2; i++) {

                    if (words[i].equals(words[i].toUpperCase()) &&
                            words[i+1]
                                    .equals(words[i+1]
                                            .toUpperCase()) &&
                            words[i+2]
                                    .equals(words[i+2]
                                            .toUpperCase())) {
                        String fio = words[i]+" "+words[i+1]+" "+words[i+2];
                        c.setDirectorName(fio);
                        break;
                    }
                }
            }
            return c;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка парсинга PDF",e);
        }
    }
}