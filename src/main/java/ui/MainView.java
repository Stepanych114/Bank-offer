package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import model.Company;
import model.Features;

import service.feature.FeatureService;
import service.offer.*;
import service.parser.EgrulParser;
import service.config.ConfigLoader;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class MainView {

    public static void show(Stage stage) {

        Button btn = new Button("Загрузить PDF");
        Button downloadBtn = new Button("Скачать письмо");

        TextArea out = new TextArea();
        out.setPrefHeight(500);

        //Таблица предложений
        TableView<String[]> table = new TableView<>();
        table.setPrefHeight(100);
        table.setPrefWidth(700);

        //Продукт
        TableColumn<String[], String> titleCol = new TableColumn<>("Продукт");
        titleCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0])
        );
        titleCol.setPrefWidth(150);

        //Описание
        TableColumn<String[], String> descCol = new TableColumn<>("Описание");
        descCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1])
        );
        descCol.setPrefWidth(700);

        //Релевантность
        TableColumn<String[], String> scoreCol = new TableColumn<>("Релевантность");
        scoreCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[2])
        );
        scoreCol.setPrefWidth(150);

        table.getColumns().addAll(titleCol, descCol, scoreCol);

        final String[] letterHolder = new String[1];

        btn.setOnAction(e -> {

            File file = new FileChooser().showOpenDialog(stage);
            if (file == null) return;

            try {
                //Парсер
                EgrulParser parser = new EgrulParser();
                Company company = parser.parsePdf(file);

                Map<String, Object> config =
                        ConfigLoader.load("config.json");

                //Признаки
                FeatureService fs = new FeatureService();
                Features features = fs.build(company, config);

                //Предложения
                OfferService os = new OfferService();
                List<String> offers =
                        os.generate(features, config);

                //Письмо
                OfferLetterService ls = new OfferLetterService();
                String result =
                        ls.generateLetter(company, offers);

                out.setText(result);
                //Таблица
                table.getItems().clear();

                for (String o : offers) {
                    String[] parts = o.split("\\|");

                    table.getItems().add(new String[] {
                            parts[0],
                            parts[1],
                            parts[2]
                    });
                }

                letterHolder[0] = result;

            } catch (Exception ex) {
                out.setText("Ошибка: " + ex.getMessage());
            }
        });

        downloadBtn.setOnAction(e -> {

            if (letterHolder[0] == null) {
                out.setText("Сначала сформируйте письмо");
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Сохранить письмо");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Text Files", "*.txt")
            );

            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try {
                    Files.writeString(file.toPath(), letterHolder[0]);
                } catch (Exception ex) {
                    out.setText("Ошибка сохранения: " + ex.getMessage());
                }
            }
        });

        VBox root = new VBox(10, btn, downloadBtn, table, out);

        stage.setScene(new Scene(root, 1280, 720));
        stage.show();
    }
}