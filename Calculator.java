
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package calculator;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Calculator Application with History Feature.
 * A JavaFX calculator that performs basic arithmetic operations
 * and saves calculation history to a file.
 * 
 * @author Reem Saeed Alsersawi
 * @version 2.0
 */
public class Calculator extends Application {

    /** Logger for recording errors. */
    private static final Logger LOGGER = Logger.getLogger(Calculator.class.getName());
    
    // ==================== CONSTANTS ====================
    private static final int WINDOW_WIDTH = 500;
    private static final int WINDOW_HEIGHT = 600;
    private static final int TEXT_FIELD_WIDTH = 200;
    private static final int TEXT_FIELD_HEIGHT = 35;
    private static final int BUTTON_SIZE = 65;
    private static final int BUTTON_HEIGHT = 45;
    private static final int SPACING_SMALL = 10;
    private static final int SPACING_MEDIUM = 15;
    private static final int SPACING_LARGE = 20;
    private static final int RESULT_LABEL_WIDTH = 200;
    private static final int HISTORY_LABEL_HEIGHT = 140;
    private static final int HISTORY_LABEL_WIDTH = 350;
    private static final int BUTTON_CLEAR_WIDTH = 100;
    private static final int BUTTON_CLEAR_HEIGHT = 45;
    private static final int MAX_HISTORY_LINES = 20;
    private static final double ROUNDING_FACTOR = 10000.0;
    
    private static final String HISTORY_FILE = "history.txt";
    
    // ==================== UI COMPONENTS ====================
    private TextField firstNumberField;
    private TextField secondNumberField;
    private Label resultLabel;
    private Label historyLabel;
    
    // ==================== BUTTONS ====================
    private Button addButton;
    private Button subtractButton;
    private Button multiplyButton;
    private Button divideButton;
    private Button clearButton;
    private Button historyButton;

    /**
     * Starting point of the JavaFX application.
     * 
     * @param primaryStage the main stage for the application
     */
    @Override
    public void start(Stage primaryStage) {
        createUIComponents();
        setupEventHandlers();
        
        VBox root = buildMainLayout();
        
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setTitle("JavaFX Calculator with History");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
        
        initializeHistoryFile();
    }
    
    /**
     * Creates all UI components.
     */
    private void createUIComponents() {
        firstNumberField = new TextField();
        firstNumberField.setPromptText("0");
        firstNumberField.setPrefWidth(TEXT_FIELD_WIDTH);
        firstNumberField.setPrefHeight(TEXT_FIELD_HEIGHT);
        
        secondNumberField = new TextField();
        secondNumberField.setPromptText("0");
        secondNumberField.setPrefWidth(TEXT_FIELD_WIDTH);
        secondNumberField.setPrefHeight(TEXT_FIELD_HEIGHT);
        
        resultLabel = new Label("0");
        resultLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: normal; "
                + "-fx-background-color: #f5f5f5; -fx-padding: 8px;");
        resultLabel.setPrefWidth(RESULT_LABEL_WIDTH);
        resultLabel.setAlignment(Pos.CENTER);
        
        historyLabel = new Label("Click 'History' button to view past calculations");
        historyLabel.setStyle("-fx-font-size: 11px; -fx-background-color: #f5f5f5; "
                + "-fx-padding: 8px;");
        historyLabel.setPrefHeight(HISTORY_LABEL_HEIGHT);
        historyLabel.setPrefWidth(HISTORY_LABEL_WIDTH);
        historyLabel.setWrapText(true);
        
        addButton = createButton("+");
        subtractButton = createButton("-");
        multiplyButton = createButton("*");
        divideButton = createButton("/");
        clearButton = createClearButton();
        historyButton = createHistoryButton();
    }
    
    /**
     * Creates a standard operation button.
     * 
     * @param buttonText the text on the button
     * @return configured Button
     */
    private Button createButton(String buttonText) {
        Button button = new Button(buttonText);
        button.setPrefSize(BUTTON_SIZE, BUTTON_HEIGHT);
        button.setStyle("-fx-font-size: 16px; -fx-font-weight: normal;");
        return button;
    }
    
    /**
     * Creates the clear button.
     * 
     * @return configured Button
     */
    private Button createClearButton() {
        Button button = new Button("Clear");
        button.setPrefSize(BUTTON_CLEAR_WIDTH, BUTTON_CLEAR_HEIGHT);
        button.setStyle("-fx-font-size: 14px; -fx-font-weight: normal;");
        return button;
    }
    
    /**
     * Creates the history button.
     * 
     * @return configured Button
     */
    private Button createHistoryButton() {
        Button button = new Button("History");
        button.setPrefSize(BUTTON_CLEAR_WIDTH, BUTTON_CLEAR_HEIGHT);
        button.setStyle("-fx-font-size: 14px; -fx-font-weight: normal;");
        return button;
    }
    
    /**
     * Sets up event handlers for all buttons.
     */
    private void setupEventHandlers() {
        addButton.setOnAction(event -> performCalculation("+"));
        subtractButton.setOnAction(event -> performCalculation("-"));
        multiplyButton.setOnAction(event -> performCalculation("*"));
        divideButton.setOnAction(event -> performCalculation("/"));
        clearButton.setOnAction(event -> clearAll());
        historyButton.setOnAction(event -> loadHistoryFromFile());
    }
    
    /**
     * Builds the complete UI layout.
     * 
     * @return VBox containing all UI components
     */
    private VBox buildMainLayout() {
        HBox firstRow = createNumberRow("First Number:", firstNumberField);
        HBox secondRow = createNumberRow("Second Number:", secondNumberField);
        HBox operationsRow = new HBox(SPACING_LARGE, addButton, subtractButton, 
                                       multiplyButton, divideButton);
        operationsRow.setAlignment(Pos.CENTER);
        operationsRow.setPadding(new Insets(SPACING_MEDIUM, 0, SPACING_MEDIUM, 0));
        
        Label resultTextLabel = new Label("Result:");
        resultTextLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: normal;");
        VBox resultBox = new VBox(5, resultTextLabel, resultLabel);
        resultBox.setAlignment(Pos.CENTER);
        resultBox.setPadding(new Insets(SPACING_SMALL, 0, SPACING_SMALL, 0));
        
        HBox clearHistoryRow = new HBox(30, clearButton, historyButton);
        clearHistoryRow.setAlignment(Pos.CENTER);
        clearHistoryRow.setPadding(new Insets(SPACING_SMALL, 0, SPACING_SMALL, 0));
        
        Label historyTextLabel = new Label("History:");
        historyTextLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: normal;");
        VBox historyBox = new VBox(5, historyTextLabel, historyLabel);
        historyBox.setAlignment(Pos.CENTER);
        
        VBox root = new VBox(SPACING_SMALL);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.TOP_CENTER);
        root.getChildren().addAll(
            firstRow, secondRow, operationsRow,
            resultBox, clearHistoryRow, historyBox
        );
        
        return root;
    }
    
    /**
     * Creates a row with label and text field.
     * 
     * @param labelText the label text
     * @param textField the text field
     * @return configured HBox
     */
    private HBox createNumberRow(String labelText, TextField textField) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 13px; -fx-font-weight: normal;");
        HBox row = new HBox(SPACING_MEDIUM, label, textField);
        row.setAlignment(Pos.CENTER);
        return row;
    }
    
    /**
     * Checks if a string is a valid number.
     * 
     * @param text the string to check
     * @return true if valid number, false otherwise
     */
    private boolean isValidNumber(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException exception) {
            LOGGER.log(Level.WARNING, "Invalid number format: {0}", text);
            return false;
        }
    }
    
    /**
     * Saves a calculation to the history file.
     * 
     * @param operation the operation symbol (+, -, *, /)
     * @param firstNumber the first operand
     * @param secondNumber the second operand
     * @param calculationResult the result
     */
    private void saveToHistoryFile(String operation, double firstNumber, 
                                   double secondNumber, double calculationResult) {
        try (FileWriter fileWriter = new FileWriter(HISTORY_FILE, true);
             PrintWriter printWriter = new PrintWriter(fileWriter)) {
            printWriter.println(firstNumber + " " + operation + " " 
                              + secondNumber + " = " + calculationResult);
        } catch (IOException ioException) {
            LOGGER.log(Level.SEVERE, "Failed to save to history: {0}", ioException.getMessage());
            resultLabel.setText("Error saving history!");
        }
    }
    
    /**
     * Loads history from file and displays it.
     */
    private void loadHistoryFromFile() {
        File historyFile = new File(HISTORY_FILE);
        
        if (!historyFile.exists()) {
            historyLabel.setText("No previous calculations found");
            return;
        }
        
        StringBuilder historyContent = new StringBuilder();
        
        try (BufferedReader fileReader = new BufferedReader(new FileReader(historyFile))) {
            String currentLine;
            int lineCount = 0;
            
            while ((currentLine = fileReader.readLine()) != null && lineCount < MAX_HISTORY_LINES) {
                historyContent.append(currentLine).append("\n");
                lineCount++;
            }
            
            if (historyContent.length() == 0) {
                historyLabel.setText("No calculations yet in this session");
            } else {
                historyLabel.setText(historyContent.toString());
            }
            
        } catch (IOException ioException) {
            LOGGER.log(Level.SEVERE, "Failed to load history: {0}", ioException.getMessage());
            historyLabel.setText("Error reading history file!");
        }
    }
    
    /**
     * Creates or clears the history file at application start.
     */
    private void initializeHistoryFile() {
        try (FileWriter fileWriter = new FileWriter(HISTORY_FILE, false)) {
            fileWriter.write("");
            LOGGER.info("History file initialized for this session.");
        } catch (IOException ioException) {
            LOGGER.log(Level.SEVERE, "Failed to initialize history file: {0}", 
                      ioException.getMessage());
        }
    }
    
    /**
     * Clears all input fields, result, and history.
     */
    private void clearAll() {
        firstNumberField.clear();
        secondNumberField.clear();
        resultLabel.setText("0");
        historyLabel.setText("Click 'History' button to view past calculations");
        
        try (FileWriter fileWriter = new FileWriter(HISTORY_FILE, false)) {
            fileWriter.write("");
        } catch (IOException ioException) {
            LOGGER.log(Level.WARNING, "Failed to clear history file: {0}", 
                      ioException.getMessage());
        }
    }
    
    /**
     * Performs the calculation based on the operation.
     * 
     * @param operation the operation to perform (+, -, *, /)
     */
    private void performCalculation(String operation) {
        String firstInput = firstNumberField.getText();
        String secondInput = secondNumberField.getText();
        
        if (firstInput.isEmpty() || secondInput.isEmpty()) {
            resultLabel.setText("Please enter both numbers!");
            return;
        }
        
        if (!isValidNumber(firstInput)) {
            resultLabel.setText("Invalid first number!");
            firstNumberField.requestFocus();
            return;
        }
        
        if (!isValidNumber(secondInput)) {
            resultLabel.setText("Invalid second number!");
            secondNumberField.requestFocus();
            return;
        }
        
        double firstValue = Double.parseDouble(firstInput);
        double secondValue = Double.parseDouble(secondInput);
        double calculationResult = 0.0;
        boolean isOperationValid = true;
        
        switch (operation) {
            case "+":
                calculationResult = firstValue + secondValue;
                break;
            case "-":
                calculationResult = firstValue - secondValue;
                break;
            case "*":
                calculationResult = firstValue * secondValue;
                break;
            case "/":
                if (secondValue == 0.0) {
                    resultLabel.setText("Error: Cannot divide by zero!");
                    isOperationValid = false;
                } else {
                    calculationResult = firstValue / secondValue;
                }
                break;
            default:
                isOperationValid = false;
                break;
        }
        
        if (isOperationValid) {
            displayFormattedResult(calculationResult);
            saveToHistoryFile(operation, firstValue, secondValue, calculationResult);
        }
    }
    
    /**
     * Displays the result with proper formatting.
     * 
     * @param result the calculation result
     */
    private void displayFormattedResult(double result) {
        if (result == (int) result) {
            resultLabel.setText(String.valueOf((int) result));
        } else {
            double roundedResult = Math.round(result * ROUNDING_FACTOR) / ROUNDING_FACTOR;
            resultLabel.setText(String.valueOf(roundedResult));
        }
    }
    
    /**
     * Main method launches the JavaFX application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}

