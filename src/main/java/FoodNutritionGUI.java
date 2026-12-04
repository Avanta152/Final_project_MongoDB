import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class FoodNutritionGUI {
    public static void main(String[] args) {
        //MongoDB connection validation
        String uri = System.getenv("MONGO_URI");

        if (uri == null || uri.isBlank()) {
            JOptionPane.showMessageDialog(null,
                    "MongoDB connection string is missing.");
            return;
        }
        MongoClient client;
        try {
            client = MongoClients.create(uri);
        } catch (IllegalArgumentException | MongoException ex) {
            JOptionPane.showMessageDialog(null,
                    "Invalid MongoDB connection configuration.");
            return;
        }
        MongoDatabase database = client.getDatabase("calorie_calculator");
        MongoCollection<Document> foods = database.getCollection("foods");
        try {
            database.runCommand(new Document("ping", 1));
            System.out.println("Connected to MongoDB!");
        } catch (MongoException ex) {
            JOptionPane.showMessageDialog(null,
                    "Unable to connect to MongoDB. Please check your connection.");
            client.close();
            return;
        }
        //Graphical window
        JFrame frame = new JFrame("Food Nutrition");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Text fields
        JTextField nameField = new JTextField();
        JTextField caloriesField = new JTextField();
        JTextField proteinField = new JTextField();
        JTextField fatField = new JTextField();
        JTextField carbsField = new JTextField();

        panel.add(new JLabel("Food name:"));
        panel.add(nameField);

        panel.add(new JLabel("Calories per 100g:"));
        panel.add(caloriesField);

        panel.add(new JLabel("Protein (g):"));
        panel.add(proteinField);

        panel.add(new JLabel("Fat (g):"));
        panel.add(fatField);

        panel.add(new JLabel("Carbohydrates (g):"));
        panel.add(carbsField);

        // Buttons
        JButton addButton = new JButton("Add food");
        JButton searchButton = new JButton("Search food");
        JButton updateButton = new JButton("Update food");
        JButton deleteButton = new JButton("Delete food");
        JButton filterButton = new JButton("Filter food");
        JButton exitButton = new JButton("Exit");
        JButton resetButton = new JButton("Reset");
        
        panel.add(addButton);
        panel.add(searchButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(filterButton);
        panel.add(resetButton);
        panel.add(exitButton);

        //add food button
        addButton.addActionListener(e -> {
        try {
            String name = nameField.getText();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a food name.");
                return;
            }
            if (foods.find(new Document("name", name)).first() != null) {
                JOptionPane.showMessageDialog(frame, "Food already exists.");
                return;
            }
            double calories = Double.parseDouble(caloriesField.getText());
            double protein = Double.parseDouble(proteinField.getText());
            double fat = Double.parseDouble(fatField.getText());
            double carbs = Double.parseDouble(carbsField.getText());
            if (calories < 0 || protein < 0 || fat < 0 || carbs < 0
                || !Double.isFinite(calories)
                || !Double.isFinite(protein)
                || !Double.isFinite(fat)
                || !Double.isFinite(carbs)) {
            JOptionPane.showMessageDialog(frame,
                    "Please enter valid non-negative nutritional values.");
            return;
            }

            Document newFood = new Document("name", name)
                    .append("per100g", new Document("energyKcal", calories)
                            .append("proteinG", protein)
                            .append("fatG", fat)
                            .append("carbsG", carbs));

            foods.insertOne(newFood);

            JOptionPane.showMessageDialog(frame,"Food saved successfully!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,"Please enter valid numbers.");
        } catch (MongoException ex) {
            JOptionPane.showMessageDialog(frame,"Database error. Unable to add food.");
        }
    });
    //search button
        searchButton.addActionListener(e -> {
    try {
        String searchName = nameField.getText().trim();

        if (searchName.isEmpty()) {
            JOptionPane.showMessageDialog(frame,"Please enter a food name.");
            return;
        }

        Document result = foods.find(new Document("name", searchName)).first();

        if (result == null) {
            JOptionPane.showMessageDialog(frame, "Food not found.");
        } else {
            Document nutrition = result.get("per100g", Document.class);

            if (nutrition == null) {
                JOptionPane.showMessageDialog(frame,"Nutrition information is missing.");
                return;
            }

            caloriesField.setText(String.valueOf(nutrition.get("energyKcal")));
            proteinField.setText(String.valueOf(nutrition.get("proteinG")));
            fatField.setText(String.valueOf(nutrition.get("fatG")));
            carbsField.setText(String.valueOf(nutrition.get("carbsG")));
        }

    } catch (MongoException ex) {
        JOptionPane.showMessageDialog(frame,
                "Database error. Unable to search for food.");
    }
});
    //update button
    updateButton.addActionListener(e -> {
    try {
        String name = nameField.getText();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a food name.");
            return;
        }

        Document filter = new Document("name", name);

        if (foods.find(filter).first() == null) {
            JOptionPane.showMessageDialog(frame, "Food not found.");
            return;
        }
        
        double calories = Double.parseDouble(caloriesField.getText());
        double protein = Double.parseDouble(proteinField.getText());
        double fat = Double.parseDouble(fatField.getText());
        double carbs = Double.parseDouble(carbsField.getText());
        if (calories < 0 || protein < 0 || fat < 0 || carbs < 0
                || !Double.isFinite(calories)
                || !Double.isFinite(protein)
                || !Double.isFinite(fat)
                || !Double.isFinite(carbs)) {
            JOptionPane.showMessageDialog(frame,
                    "Please enter valid non-negative nutritional values.");
            return;
        }

        Document update = new Document("$set",
                new Document("per100g.energyKcal", calories)
                        .append("per100g.proteinG", protein)
                        .append("per100g.fatG", fat)
                        .append("per100g.carbsG", carbs));

        foods.updateOne(filter, update);

        JOptionPane.showMessageDialog(frame,"Food updated successfully!");

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(frame,"Please enter valid numbers.");
    } catch (MongoException ex) {
        JOptionPane.showMessageDialog(frame,"Database error. Unable to update food.");
    }
});
//delete button
deleteButton.addActionListener(e -> {
    try {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a food name.");
            return;
        }

        Document filter = new Document("name", name);

        if (foods.find(filter).first() == null) {
            JOptionPane.showMessageDialog(frame, "Food not found.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to delete " + name + "?",
                "Confirm deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            foods.deleteOne(filter);

            JOptionPane.showMessageDialog(frame, "Food deleted successfully!");

            nameField.setText("");
            caloriesField.setText("");
            proteinField.setText("");
            fatField.setText("");
            carbsField.setText("");
        }

    } catch (MongoException ex) {
        JOptionPane.showMessageDialog(frame,"Database error. Unable to delete food.");
    }
});
//filter button
filterButton.addActionListener(e -> {

    String[] options = {"Calories", "Protein", "Fat", "Carbohydrates"};

    String selected = (String) JOptionPane.showInputDialog(
            frame,"What would you like to filter?","Filter foods",JOptionPane.QUESTION_MESSAGE,null,options,options[0]);

    if (selected == null) {
        return;
    }

    String field = "";
    String unit = "g";
    //drop menu to filter the food by calories, protein, fat, carbohydrates
    switch (selected) {
        case "Calories":
            field = "energyKcal";
            unit = "kcal";
            break;
        case "Protein":
            field = "proteinG";
            break;
        case "Fat":
            field = "fatG";
            break;
        case "Carbohydrates":
            field = "carbsG";
            break;
    }

    String input = JOptionPane.showInputDialog(frame,"Enter maximum " + selected + " per 100g:");

    if (input == null) {
        return;
    }

    try {
        double maxValue = Double.parseDouble(input);

        if (!Double.isFinite(maxValue) || maxValue < 0) {
            JOptionPane.showMessageDialog(frame,"Please enter a valid non-negative number.");
            return;
        }

        Document filter = new Document("per100g." + field,new Document("$lte", maxValue));

        JTextArea results = new JTextArea(15, 30);
        results.setEditable(false);

        for (Document item : foods.find(filter)) {
            Document nutrition = item.get("per100g", Document.class);

            results.append(item.getString("name") + " - " + nutrition.get(field) + " " + unit + "\n");
        }

        if (results.getText().isEmpty()) {
            results.setText("No matching foods found.");
        }

        JOptionPane.showMessageDialog(frame,new JScrollPane(results),"Filter results: " + selected, JOptionPane.INFORMATION_MESSAGE);

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(frame, "Please enter a valid number.");
    } catch (MongoException ex) {
        JOptionPane.showMessageDialog(frame,"Database error. Unable to filter foods.");
    }
});
// Reset button
resetButton.addActionListener(e -> {
    nameField.setText("");
    caloriesField.setText("");
    proteinField.setText("");
    fatField.setText("");
    carbsField.setText("");

    nameField.requestFocusInWindow();
});
//exit button
exitButton.addActionListener(e -> {
    client.close();
    System.exit(0);
});
        frame.add(panel);
        frame.setVisible(true);
    }
}