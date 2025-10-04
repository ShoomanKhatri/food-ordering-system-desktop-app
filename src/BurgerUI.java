import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.HashSet;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Main UI class for the Overloaded Burgers application.
 * Provides a graphical interface for searching and browsing menu items.
 */
public class BurgerUI extends JFrame {
    private final Color hoverColor = new Color(0x900471);
    private JPanel mainPanel;
    private JPanel contentPanel;
    private JPanel buttonPanel;
    private Menu menu;

    /**
     * Creates a new BurgerUI window with all components initialized.
     */
    public BurgerUI() {
        setTitle("Overloaded Burgers");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadMenuData();

        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(mainPanel);

        contentPanel = createInitialContent();
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Loads menu data from available menu files using the Menu class.
     */
    private void loadMenuData() {
        menu = new Menu();
        String[] menuPaths = {
            "src/assets/menu.txt",
            "./src/assets/menu.txt",
            "assets/menu.txt",
            "./assets/menu.txt",
            "menu.txt"
        };

        for (String filePath : menuPaths) {
            Path path = Path.of(filePath);
            if (Files.exists(path)) {
                try {
                    List<String> fileContents = Files.readAllLines(path);
                    boolean firstLine = true;
                    for (String line : fileContents) {
                        if (firstLine) {
                            firstLine = false;
                            continue;
                        }
                        String[] parts = parseCSVLine(line);
                        if (parts.length >= 14) {
                            MenuItem menuItem = createMenuItemFromData(parts);
                            menu.addItem(menuItem);
                        }
                    }
                    break;
                } catch (Exception e) {
                    System.err.println("Error reading menu file: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Parses a CSV line handling commas within brackets properly.
     * @param line The CSV line to parse
     * @return Array of parsed fields
     */
    private String[] parseCSVLine(String line) {
        List<String> result = new java.util.ArrayList<>();
        boolean inBrackets = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '[') {
                inBrackets = true;
                current.append(c);
            } else if (c == ']') {
                inBrackets = false;
                current.append(c);
            } else if (c == ',' && !inBrackets) {
                result.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        result.add(current.toString().trim());
        return result.toArray(new String[0]);
    }

    /**
     * Converts menu data cheese names to match Cheese enum display format.
     * @param menuCheese The cheese name from menu data
     * @return The formatted cheese name
     */
    private String convertCheeseToEnumFormat(String menuCheese) {
        if (menuCheese == null || menuCheese.trim().isEmpty()) {
            return menuCheese;
        }

        String cleanCheese = menuCheese.trim().toLowerCase();

        switch (cleanCheese) {
            case "cheddar":
                return "Cheddar Cheese";
            case "brie":
                return "Brie";
            case "swiss":
                return "Swiss Cheese";
            case "american cheese":
                return "American Cheese";
            case "pepper jack":
                return "Pepper Jack";
            case "blue cheese":
                return "Blue Cheese";
            case "vegan cheddar":
                return "Vegan Cheddar";
            case "provolone":
                return "Provolone Cheese";
            default:
                return capitalizeWords(menuCheese.trim());
        }
    }

    /**
     * Converts menu data sauce names to match Sauce enum display format.
     * @param menuSauce The sauce name from menu data
     * @return The formatted sauce name
     */
    private String convertSauceToEnumFormat(String menuSauce) {
        if (menuSauce == null || menuSauce.trim().isEmpty()) {
            return menuSauce;
        }

        String cleanSauce = menuSauce.trim().toLowerCase();

        switch (cleanSauce) {
            case "tomato":
                return "Tomato";
            case "garlic":
                return "Garlic";
            case "aioli":
                return "Aioli (vegan friendly)";
            case "bbq":
                return "BBQ";
            case "chilli":
                return "Chilli";
            case "ranch":
                return "Ranch";
            case "special":
                return "Special sauce";
            default:
                return capitalizeWords(menuSauce.trim());
        }
    }

    /**
     * Capitalizes the first letter of each word in a string.
     * @param str The string to capitalize
     * @return The capitalized string
     */
    private String capitalizeWords(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        String[] words = str.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            String word = words[i];
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
            }
        }

        return result.toString();
    }

    /**
     * Creates a MenuItem object from CSV data using DreamMenuItem.
     * @param menuData Array of menu data fields
     * @return The created MenuItem object
     */
    private MenuItem createMenuItemFromData(String[] menuData) {
        Map<Filter, Object> filterMap = new LinkedHashMap<>();

        if (menuData.length > 1) filterMap.put(Filter.TYPE, menuData[1]);
        if (menuData.length > 4 && !"NA".equals(menuData[4])) filterMap.put(Filter.BUN, menuData[4]);
        if (menuData.length > 5 && !"NA".equals(menuData[5])) filterMap.put(Filter.PROTEIN, menuData[5]);

        if (menuData.length > 6) filterMap.put(Filter.PICKLES, "yes".equalsIgnoreCase(menuData[6]));
        if (menuData.length > 7) filterMap.put(Filter.CUCUMBER, "yes".equalsIgnoreCase(menuData[7]));
        if (menuData.length > 8) filterMap.put(Filter.TOMATO, "yes".equalsIgnoreCase(menuData[8]));

        if (menuData.length > 9 && !"NA".equals(menuData[9])) filterMap.put(Filter.DRESSING, menuData[9]);

        if (menuData.length > 10 && !"NA".equals(menuData[10])) {
            String cheeseData = menuData[10];
            if (cheeseData.startsWith("[") && cheeseData.endsWith("]")) {
                cheeseData = cheeseData.substring(1, cheeseData.length() - 1);
                String[] cheeseArray = cheeseData.split(",");
                Set<String> cheeseSet = new HashSet<>();
                for (String cheese : cheeseArray) {
                    String cleanCheese = cheese.trim();
                    String formattedCheese = convertCheeseToEnumFormat(cleanCheese);
                    cheeseSet.add(formattedCheese);
                }
                filterMap.put(Filter.CHEESE, cheeseSet);
            } else {
                String formattedCheese = convertCheeseToEnumFormat(cheeseData);
                filterMap.put(Filter.CHEESE, formattedCheese);
            }
        }

        if (menuData.length > 11 && !"NA".equals(menuData[11])) {
            String greensData = menuData[11];
            if (greensData.startsWith("[") && greensData.endsWith("]")) {
                greensData = greensData.substring(1, greensData.length() - 1);
                String[] greensArray = greensData.split(",");
                Set<String> greensSet = new HashSet<>();
                for (String green : greensArray) {
                    greensSet.add(green.trim());
                }
                filterMap.put(Filter.LEAFY_GREENS, greensSet);
            } else {
                filterMap.put(Filter.LEAFY_GREENS, greensData);
            }
        }

        if (menuData.length > 12 && !"NA".equals(menuData[12])) {
            String sauceData = menuData[12];
            if (sauceData.startsWith("[") && sauceData.endsWith("]")) {
                sauceData = sauceData.substring(1, sauceData.length() - 1);
                String[] sauceArray = sauceData.split(",");
                Set<String> sauceSet = new HashSet<>();
                for (String sauce : sauceArray) {
                    String cleanSauce = sauce.trim();
                    String formattedSauce = convertSauceToEnumFormat(cleanSauce);
                    sauceSet.add(formattedSauce);
                }
                filterMap.put(Filter.SAUCE_S, sauceSet);
            } else {
                String formattedSauce = convertSauceToEnumFormat(sauceData);
                filterMap.put(Filter.SAUCE_S, formattedSauce);
            }
        }

        DreamMenuItem dreamMenuItem = new DreamMenuItem(filterMap);

        String id = menuData.length > 0 ? menuData[0] : "";
        String name = menuData.length > 2 ? menuData[2] : "Unknown Item";
        double price = 0.0;
        try {
            if (menuData.length > 3) price = Double.parseDouble(menuData[3]);
        } catch (NumberFormatException e) {
            price = 0.0;
        }

        String description = "";
        if (menuData.length > 13) {
            description = menuData[13];
            if (description.startsWith("[") && description.endsWith("]")) {
                description = description.substring(1, description.length() - 1);
            }
        }

        return new MenuItem(id, name, price, description, dreamMenuItem);
    }

    /**
     * Creates the initial content panel with burger image and search form.
     * @return The initial content panel
     */
    private JPanel createInitialContent() {
        JPanel content = new JPanel(new BorderLayout(10, 10));

        // LEFT: Burger Image Panel
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(300, 450));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JLabel burgerImage = new JLabel();
        burgerImage.setHorizontalAlignment(SwingConstants.CENTER);
        burgerImage.setVerticalAlignment(SwingConstants.CENTER);
        burgerImage.setBackground(Color.WHITE);
        burgerImage.setOpaque(true);
        leftPanel.add(burgerImage, BorderLayout.CENTER);
        content.add(leftPanel, BorderLayout.WEST);

        // RIGHT: Form Panel
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        content.add(rightPanel, BorderLayout.CENTER);

        // Form content
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Search Bar (Top) - Food Type dropdown
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Load dropdown options from FoodType enum
        String[] typeOptions = new String[FoodType.values().length];
        for (int i = 0; i < FoodType.values().length; i++) {
            typeOptions[i] = FoodType.values()[i].toString();
        }

        JComboBox<String> foodTypeDropdown = new JComboBox<>(typeOptions);
        foodTypeDropdown.setPreferredSize(new Dimension(0, 30));
        styleComboBox(foodTypeDropdown);
        searchPanel.add(foodTypeDropdown, BorderLayout.CENTER);
        formPanel.add(searchPanel);

        // Create dynamic form panel that will change based on food type
        JPanel dynamicFormPanel = createDynamicForm("Burger"); // Default to Burger
        formPanel.add(dynamicFormPanel);

        // Add listener to food type dropdown to switch form content
        foodTypeDropdown.addActionListener(e -> {
            String selectedType = (String) foodTypeDropdown.getSelectedItem();
            formPanel.remove(dynamicFormPanel);
            JPanel newFormPanel = createDynamicForm(selectedType);
            formPanel.add(newFormPanel);
            formPanel.revalidate();
            formPanel.repaint();
        });

        rightPanel.add(formPanel, BorderLayout.NORTH);
        loadBurgerImage(burgerImage);

        return content;
    }

    /**
     * Creates a dynamic form panel based on the selected food type.
     * @param foodType The type of food to create a form for
     * @return The dynamic form panel
     */
    private JPanel createDynamicForm(String foodType) {
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 3, 5);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        if ("Burger".equals(foodType)) {
            createBurgerForm(fieldsPanel, gbc);
        } else if ("Salad".equals(foodType)) {
            createSaladForm(fieldsPanel, gbc);
        }

        return fieldsPanel;
    }

    /**
     * Creates the burger-specific form fields.
     * @param fieldsPanel The panel to add fields to
     * @param gbc The grid bag constraints for layout
     */
    private void createBurgerForm(JPanel fieldsPanel, GridBagConstraints gbc) {
        // LEFT COLUMN - Bun type
        fieldsPanel.add(new JLabel("Preferred bun type?"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(2, 5, 8, 5);

        Set<Object> bunTypesFromMenu = menu.getAllIngredientTypes(Filter.BUN);
        String[] bunOptions = bunTypesFromMenu.toArray(new String[0]);
        JComboBox<String> bunType = new JComboBox<>(bunOptions);
        styleComboBox(bunType);
        fieldsPanel.add(bunType, gbc);

        // RIGHT COLUMN - Sauces
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(5, 5, 1, 5);
        fieldsPanel.add(new JLabel("Please choose one or more sauces"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 0, 5);
        JLabel sauceInstruction = new JLabel("(To multi-select, hold ctrl)");
        sauceInstruction.setFont(new Font("Arial", Font.ITALIC, 10));
        sauceInstruction.setForeground(Color.BLACK);
        fieldsPanel.add(sauceInstruction, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 8, 5);
        String[] sauceOptions = new String[Sauce.values().length];
        for (int i = 0; i < Sauce.values().length; i++) {
            sauceOptions[i] = Sauce.values()[i].toString();
        }

        JList<String> sauces = new JList<>(sauceOptions);
        sauces.setVisibleRowCount(6);
        sauces.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        styleJList(sauces);
        JScrollPane sauceScroll = new JScrollPane(sauces);
        sauceScroll.setPreferredSize(new Dimension(280, 120));
        sauceScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        fieldsPanel.add(sauceScroll, gbc);

        // Common fields for both burger and salad
        addCommonFields(fieldsPanel, gbc, true); // true = isBurger
    }

    /**
     * Creates the salad-specific form fields.
     * @param fieldsPanel The panel to add fields to
     * @param gbc The grid bag constraints for layout
     */
    private void createSaladForm(JPanel fieldsPanel, GridBagConstraints gbc) {
        // LEFT COLUMN - Dressing
        fieldsPanel.add(new JLabel("Preferred dressing?"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(2, 5, 8, 5);

        String[] dressingOptions = new String[Dressing.values().length];
        for (int i = 0; i < Dressing.values().length; i++) {
            dressingOptions[i] = Dressing.values()[i].toString();
        }
        JComboBox<String> dressingDropdown = new JComboBox<>(dressingOptions);
        styleComboBox(dressingDropdown);
        fieldsPanel.add(dressingDropdown, gbc);

        // RIGHT COLUMN - Leafy Greens
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(5, 5, 1, 5);
        fieldsPanel.add(new JLabel("Please choose one or more leafy greens"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 0, 5);
        JLabel greensInstruction = new JLabel("(To multi-select, hold ctrl)");
        greensInstruction.setFont(new Font("Arial", Font.ITALIC, 10));
        greensInstruction.setForeground(Color.BLACK);
        fieldsPanel.add(greensInstruction, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 8, 5);
        String[] greensOptions = new String[LeafyGreens.values().length];
        for (int i = 0; i < LeafyGreens.values().length; i++) {
            greensOptions[i] = LeafyGreens.values()[i].toString();
        }

        JList<String> leafyGreens = new JList<>(greensOptions);
        leafyGreens.setVisibleRowCount(6);
        leafyGreens.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        styleJList(leafyGreens);
        JScrollPane greensScroll = new JScrollPane(leafyGreens);
        greensScroll.setPreferredSize(new Dimension(280, 120));
        greensScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        fieldsPanel.add(greensScroll, gbc);

        // Add Cucumber checkbox for salads
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 3, 5);
        JCheckBox cucumber = new JCheckBox("Cucumber?");
        cucumber.setSelected(false);
        styleCheckBox(cucumber);
        fieldsPanel.add(cucumber, gbc);

        // Common fields for both burger and salad
        addCommonFields(fieldsPanel, gbc, false); // false = isSalad
    }

    /**
     * Adds common form fields used by both burger and salad forms.
     * @param fieldsPanel The panel to add fields to
     * @param gbc The grid bag constraints for layout
     * @param isBurger Whether this is for a burger form or salad form
     */
    private void addCommonFields(JPanel fieldsPanel, GridBagConstraints gbc, boolean isBurger) {
        // Reset to left column for common fields
        gbc.gridx = 0;
        if (isBurger) {
            gbc.gridy = 4; // Start after bun section
        } else {
            gbc.gridy += 1; // Continue after cucumber for salads
        }

        // Tomato section
        gbc.insets = new Insets(5, 5, 3, 5);
        fieldsPanel.add(new JLabel("Tomato?"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(2, 5, 8, 5);
        JPanel tomatoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ButtonGroup tomatoGroup = new ButtonGroup();
        JRadioButton yes = new JRadioButton("Yes");
        JRadioButton no = new JRadioButton("No");
        JRadioButton idm = new JRadioButton("I don't mind", true);

        styleRadioButton(yes);
        styleRadioButton(no);
        styleRadioButton(idm);

        tomatoGroup.add(yes);
        tomatoGroup.add(no);
        tomatoGroup.add(idm);
        tomatoPanel.add(yes);
        tomatoPanel.add(no);
        tomatoPanel.add(idm);
        fieldsPanel.add(tomatoPanel, gbc);

        // Pickles section
        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 3, 5);
        JCheckBox pickles = new JCheckBox("Pickles?");
        pickles.setSelected(true);
        styleCheckBox(pickles);
        fieldsPanel.add(pickles, gbc);

        // Cheese dropdown
        gbc.gridy++;
        gbc.insets = new Insets(2, 5, 8, 5);
        String[] cheeseOptions = new String[Cheese.values().length];
        for (int i = 0; i < Cheese.values().length; i++) {
            cheeseOptions[i] = Cheese.values()[i].toString();
        }

        JComboBox<String> cheeseDropdown = new JComboBox<>(cheeseOptions);
        cheeseDropdown.setPreferredSize(new Dimension(180, 25));
        styleComboBox(cheeseDropdown);
        fieldsPanel.add(cheeseDropdown, gbc);

        // Proteins (RIGHT COLUMN)
        gbc.gridx = 1;
        if (isBurger) {
            gbc.gridy = 4; // Align with tomato for burgers
        } else {
            gbc.gridy = 4; // Align properly for salads
        }
        gbc.insets = new Insets(5, 5, 1, 5);
        fieldsPanel.add(new JLabel("Protein/s"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 0, 5);
        JLabel proteinInstruction = new JLabel("(To multi-select, hold ctrl)");
        proteinInstruction.setFont(new Font("Arial", Font.ITALIC, 10));
        proteinInstruction.setForeground(Color.BLACK);
        fieldsPanel.add(proteinInstruction, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 5, 8, 5);
        Set<Object> proteinTypesFromMenu = menu.getAllIngredientTypes(Filter.PROTEIN);
        String[] proteinOptions = proteinTypesFromMenu.toArray(new String[0]);

        JList<String> proteins = new JList<>(proteinOptions);
        proteins.setVisibleRowCount(3);
        proteins.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        styleJList(proteins);
        JScrollPane proteinScroll = new JScrollPane(proteins);
        proteinScroll.setPreferredSize(new Dimension(200, 60));
        proteinScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        fieldsPanel.add(proteinScroll, gbc);

        // Price range container (spans both columns)
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        JPanel pricePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

        pricePanel.add(new JLabel("Min. price"));
        JTextField minPrice = new JTextField("0.00");
        minPrice.setPreferredSize(new Dimension(80, 25));
        styleTextField(minPrice);
        pricePanel.add(minPrice);

        pricePanel.add(new JLabel("Max. price"));
        JTextField maxPrice = new JTextField("21.0");
        maxPrice.setPreferredSize(new Dimension(80, 25));
        styleTextField(maxPrice);
        pricePanel.add(maxPrice);

        fieldsPanel.add(pricePanel, gbc);
    }

    /**
     * Creates the button panel with search functionality.
     * @return The button panel
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JButton searchBtn = new JButton("Search");
        searchBtn.setPreferredSize(new Dimension(150, 40));
        styleButton(searchBtn);

        JButton searchAgainBtn = new JButton("Search Again");
        searchAgainBtn.setPreferredSize(new Dimension(150, 40));
        searchAgainBtn.setVisible(false);
        styleButton(searchAgainBtn);

        buttonPanel.add(searchBtn);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(searchAgainBtn);

        // Add search functionality using Menu.java
        searchBtn.addActionListener(e -> {
            performSearch();
            searchBtn.setVisible(false);
            searchAgainBtn.setVisible(true);
        });

        searchAgainBtn.addActionListener(e -> {
            // Restore original content
            mainPanel.remove(contentPanel);
            contentPanel = createInitialContent();
            mainPanel.add(contentPanel, BorderLayout.CENTER);
            searchBtn.setVisible(true);
            searchAgainBtn.setVisible(false);
            mainPanel.revalidate();
            mainPanel.repaint();
        });

        return buttonPanel;
    }

    /**
     * Performs the search operation using form inputs and displays results.
     */
    private void performSearch() {
        // Create DreamMenuItem from form inputs
        DreamMenuItem searchCriteria = createDreamMenuItemFromForm();

        // Use Menu.java's findMatch method for searching
        List<MenuItem> searchResults = menu.findMatch(searchCriteria);

        // Create search results panel with MenuItem objects
        JPanel resultsPanel = createSearchResultsFromMenu(searchResults);

        // Replace content panel with search results
        mainPanel.remove(contentPanel);
        contentPanel = resultsPanel;
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Creates a DreamMenuItem object from the current form inputs.
     * @return The DreamMenuItem representing search criteria
     */
    private DreamMenuItem createDreamMenuItemFromForm() {
        Map<Filter, Object> filterMap = new LinkedHashMap<>();
        Component[] components = getAllComponents(contentPanel);

        // Extract form values
        String selectedType = null;
        String selectedBun = null;
        String selectedDressing = null;
        String selectedCheese = null;
        Set<String> selectedSauces = new HashSet<>();
        Set<String> selectedProteins = new HashSet<>();
        Set<String> selectedLeafyGreens = new HashSet<>();
        Boolean tomatoPreference = null;
        Boolean picklesSelected = null;
        Boolean cucumberSelected = null;
        double minPrice = 0.0;
        double maxPrice = 25.0;

        for (Component comp : components) {
            if (comp instanceof JComboBox) {
                JComboBox<?> combo = (JComboBox<?>) comp;
                String selection = (String) combo.getSelectedItem();

                Container parent = comp.getParent();
                if (parent != null) {
                    Component[] siblings = parent.getComponents();
                    for (int i = 0; i < siblings.length; i++) {
                        if (siblings[i] == comp && i > 0 && siblings[i-1] instanceof JLabel) {
                            JLabel label = (JLabel) siblings[i-1];
                            String labelText = label.getText().toLowerCase();

                            if (labelText.contains("bun")) {
                                selectedBun = selection;
                            } else if (labelText.contains("dressing")) {
                                selectedDressing = selection;
                            }
                            break;
                        }
                    }

                    // Check if this is the cheese dropdown
                    if (selectedCheese == null && selection != null) {
                        for (Cheese cheese : Cheese.values()) {
                            if (cheese.toString().equals(selection)) {
                                selectedCheese = selection;
                                break;
                            }
                        }
                    }

                    // Check if this is the food type dropdown
                    if (selectedType == null && combo.getItemCount() > 0 &&
                        java.util.Arrays.stream(FoodType.values())
                            .anyMatch(ft -> ft.toString().equals(selection))) {
                        selectedType = selection;
                    }
                }
            } else if (comp instanceof JList) {
                JList<?> list = (JList<?>) comp;
                int[] selectedIndices = list.getSelectedIndices();

                if (selectedIndices.length > 0) {
                    Container parent = comp.getParent();
                    if (parent instanceof JViewport) {
                        parent = parent.getParent();
                        if (parent != null) {
                            parent = parent.getParent();
                            if (parent != null) {
                                Component[] siblings = parent.getComponents();
                                boolean isSauceList = false;
                                boolean isProteinList = false;
                                boolean isLeafyGreensList = false;

                                for (Component sibling : siblings) {
                                    if (sibling instanceof JLabel) {
                                        String text = ((JLabel) sibling).getText().toLowerCase();
                                        if (text.contains("sauce")) {
                                            isSauceList = true;
                                            break;
                                        } else if (text.contains("protein")) {
                                            isProteinList = true;
                                            break;
                                        } else if (text.contains("leafy") || text.contains("greens")) {
                                            isLeafyGreensList = true;
                                            break;
                                        }
                                    }
                                }

                                for (int index : selectedIndices) {
                                    String item = (String) list.getModel().getElementAt(index);
                                    if (isSauceList) {
                                        selectedSauces.add(item);
                                    } else if (isProteinList) {
                                        selectedProteins.add(item);
                                    } else if (isLeafyGreensList) {
                                        selectedLeafyGreens.add(item);
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (comp instanceof JRadioButton) {
                JRadioButton radio = (JRadioButton) comp;
                if (radio.isSelected()) {
                    String text = radio.getText().toLowerCase();
                    if (text.contains("yes")) {
                        tomatoPreference = true;
                    } else if (text.contains("no")) {
                        tomatoPreference = false;
                    }
                }
            } else if (comp instanceof JCheckBox) {
                JCheckBox checkbox = (JCheckBox) comp;
                String text = checkbox.getText().toLowerCase();
                if (text.contains("pickles")) {
                    picklesSelected = checkbox.isSelected();
                } else if (text.contains("cucumber")) {
                    cucumberSelected = checkbox.isSelected();
                }
            } else if (comp instanceof JTextField) {
                JTextField textField = (JTextField) comp;
                Container parent = comp.getParent();
                if (parent != null) {
                    Component[] siblings = parent.getComponents();
                    for (int i = 0; i < siblings.length; i++) {
                        if (siblings[i] == comp && i > 0 && siblings[i-1] instanceof JLabel) {
                            JLabel label = (JLabel) siblings[i-1];
                            String labelText = label.getText().toLowerCase();

                            try {
                                double value = Double.parseDouble(textField.getText());
                                if (labelText.contains("min")) {
                                    minPrice = value;
                                } else if (labelText.contains("max")) {
                                    maxPrice = value;
                                }
                            } catch (NumberFormatException e) {
                                // Use default values if parsing fails
                            }
                            break;
                        }
                    }
                }
            }
        }

        // Build filter map based on selections
        if (selectedType != null && !selectedType.trim().isEmpty()) {
            filterMap.put(Filter.TYPE, selectedType.toLowerCase());
        }

        if (selectedBun != null && !selectedBun.trim().isEmpty() && !"I don't mind...".equals(selectedBun)) {
            filterMap.put(Filter.BUN, selectedBun);
        }

        if (selectedDressing != null && !selectedDressing.trim().isEmpty() && !"I don't mind...".equals(selectedDressing)) {
            filterMap.put(Filter.DRESSING, selectedDressing);
        }

        if (!selectedProteins.isEmpty()) {
            filterMap.put(Filter.PROTEIN, new HashSet<>(selectedProteins));
        }

        if (selectedCheese != null && !selectedCheese.trim().isEmpty() && !"I don't mind".equals(selectedCheese)) {
            filterMap.put(Filter.CHEESE, selectedCheese);
        }

        if (!selectedLeafyGreens.isEmpty()) {
            filterMap.put(Filter.LEAFY_GREENS, new HashSet<>(selectedLeafyGreens));
        }

        if (picklesSelected != null) {
            filterMap.put(Filter.PICKLES, picklesSelected);
        }

        if (cucumberSelected != null) {
            filterMap.put(Filter.CUCUMBER, cucumberSelected);
        }

        if (tomatoPreference != null) {
            filterMap.put(Filter.TOMATO, tomatoPreference);
        }

        if (!selectedSauces.isEmpty()) {
            filterMap.put(Filter.SAUCE_S, new HashSet<>(selectedSauces));
        }

        return new DreamMenuItem(filterMap, minPrice, maxPrice);
    }

    /**
     * Recursively gets all components from a container.
     * @param container The container to search
     * @return Array of all components found
     */
    private Component[] getAllComponents(Container container) {
        java.util.List<Component> components = new java.util.ArrayList<>();
        addComponentsRecursively(container, components);
        return components.toArray(new Component[0]);
    }

    /**
     * Helper method to recursively add components to a list.
     * @param container The container to search
     * @param components The list to add components to
     */
    private void addComponentsRecursively(Container container, java.util.List<Component> components) {
        for (Component component : container.getComponents()) {
            components.add(component);
            if (component instanceof Container) {
                addComponentsRecursively((Container) component, components);
            }
        }
    }

    /**
     * Creates a search results panel from menu search results.
     * @param searchResults The list of matching menu items
     * @return The search results panel
     */
    private JPanel createSearchResultsFromMenu(List<MenuItem> searchResults) {
        JPanel resultsContainer = new JPanel(new BorderLayout());
        resultsContainer.setBorder(BorderFactory.createTitledBorder("Search Results"));

        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(Color.WHITE);

        if (searchResults.isEmpty()) {
            JLabel noResultsLabel = new JLabel("No items found matching your criteria.");
            noResultsLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            noResultsLabel.setForeground(Color.GRAY);
            resultsPanel.add(noResultsLabel);
        } else {
            // Count burgers and salads
            int burgerCount = 0;
            int saladCount = 0;

            for (MenuItem item : searchResults) {
                String itemType = item.getDreamMenuItem().getInfo().toLowerCase();
                if (itemType.contains("menu item type: burger")) {
                    burgerCount++;
                } else if (itemType.contains("menu item type: salad")) {
                    saladCount++;
                }
            }

            // Create count display
            String countText = "Results (";
            if (burgerCount > 0 && saladCount > 0) {
                countText += burgerCount + " burger" + (burgerCount != 1 ? "s" : "") + ", " +
                           saladCount + " salad" + (saladCount != 1 ? "s" : "") + ")";
            } else if (burgerCount > 0) {
                countText += burgerCount + " burger" + (burgerCount != 1 ? "s" : "") + ")";
            } else if (saladCount > 0) {
                countText += saladCount + " salad" + (saladCount != 1 ? "s" : "") + ")";
            } else {
                countText += searchResults.size() + " item" + (searchResults.size() != 1 ? "s" : "") + ")";
            }

            JLabel countLabel = new JLabel(countText);
            countLabel.setFont(new Font("Arial", Font.BOLD, 16));
            countLabel.setForeground(new Color(0x006600));
            countLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
            resultsPanel.add(countLabel);

            JLabel titleLabel = new JLabel("The following items meet your criteria:");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
            resultsPanel.add(titleLabel);

            for (int i = 0; i < searchResults.size(); i++) {
                JPanel itemPanel = createMenuItemPanelFromMenuItem(searchResults.get(i));
                resultsPanel.add(itemPanel);

                if (i < searchResults.size() - 1) {
                    resultsPanel.add(Box.createVerticalStrut(20));
                }
            }

            resultsPanel.add(Box.createVerticalStrut(30));
        }

        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        resultsContainer.add(scrollPane, BorderLayout.CENTER);

        if (!searchResults.isEmpty()) {
            JLabel selectionPrompt = new JLabel("Please select which item you'd like to order:");
            selectionPrompt.setFont(new Font("Arial", Font.BOLD, 14));
            selectionPrompt.setForeground(new Color(0x006600));
            selectionPrompt.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));
            resultsContainer.add(selectionPrompt, BorderLayout.SOUTH);
        }

        return resultsContainer;
    }

    /**
     * Formats description text with line breaks for better display.
     * @param description The description to format
     * @return The formatted description with HTML line breaks
     */
    private String formatDescriptionWithLineBreaks(String description) {
        if (description == null || description.trim().isEmpty()) {
            return description;
        }

        StringBuilder formatted = new StringBuilder();
        String[] words = description.split("\\s+");
        int wordCount = 0;
        int lineLength = 0;

        for (String word : words) {
            if (wordCount > 0 && (wordCount % 18 == 0 || lineLength + word.length() > 100)) {
                formatted.append("<br>");
                lineLength = 0;
            }

            if (wordCount > 0 && lineLength > 0) {
                formatted.append(" ");
                lineLength++;
            }

            formatted.append(word);
            lineLength += word.length();
            wordCount++;
        }

        return formatted.toString();
    }

    /**
     * Creates a display panel for a single menu item.
     * @param menuItemObj The menu item to display
     * @return The menu item display panel
     */
    private JPanel createMenuItemPanelFromMenuItem(MenuItem menuItemObj) {
        JPanel itemPanel = new JPanel(new BorderLayout(10, 10));
        itemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setPreferredSize(new Dimension(950, 350));

        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(140, 140));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);

        String itemId = menuItemObj.getMenuItemIdentifier();
        String[] imagePaths = {
            "src/assets/images/" + itemId + ".png",
            "./src/assets/images/" + itemId + ".png",
            "assets/images/" + itemId + ".png",
            "./assets/images/" + itemId + ".png",
            "src/assets/images/" + itemId + ".jpg",
            "./src/assets/images/" + itemId + ".jpg",
            "assets/images/" + itemId + ".jpg",
            "./assets/images/" + itemId + ".jpg"
        };

        boolean imageLoaded = false;
        for (String path : imagePaths) {
            File imageFile = new File(path);
            if (imageFile.exists()) {
                ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImg));
                imageLoaded = true;
                break;
            }
        }

        if (!imageLoaded) {
            imageLabel.setText("🍔");
            imageLabel.setFont(new Font("Arial", Font.PLAIN, 60));
            imageLabel.setBackground(new Color(0xF0F0F0));
            imageLabel.setOpaque(true);
        }

        itemPanel.add(imageLabel, BorderLayout.WEST);

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel nameLabel = new JLabel(menuItemObj.getMenuItemName() + " [" + menuItemObj.getMenuItemIdentifier() + "]");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        detailsPanel.add(nameLabel);

        if (!menuItemObj.getDescription().isEmpty()) {
            String formattedDescription = formatDescriptionWithLineBreaks(menuItemObj.getDescription());
            JLabel descLabel = new JLabel("<html><div style='width: 700px;'>" + formattedDescription + "</div></html>");
            descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            descLabel.setForeground(Color.DARK_GRAY);
            descLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 12, 0));
            detailsPanel.add(descLabel);
        }

        detailsPanel.add(Box.createVerticalStrut(8));

        String dreamMenuInfo = menuItemObj.getDreamMenuItem().getInfo();
        String[] infoLines = dreamMenuInfo.split("\n");
        for (String line : infoLines) {
            if (!line.trim().isEmpty()) {
                JLabel infoLabel = new JLabel(line);
                if (line.startsWith(" --> ")) {
                    infoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
                    infoLabel.setForeground(Color.DARK_GRAY);
                } else if (line.endsWith(":")) {
                    infoLabel.setFont(new Font("Arial", Font.BOLD, 12));
                    infoLabel.setForeground(Color.BLACK);
                } else if (line.startsWith("Extras: ")) {
                    infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                    infoLabel.setForeground(Color.BLACK);
                } else {
                    infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                    infoLabel.setForeground(Color.BLACK);
                }
                detailsPanel.add(infoLabel);
            }
        }

        if (menuItemObj.getPrice() > 0) {
            JLabel priceLabel = new JLabel("Price: $" + String.format("%.2f", menuItemObj.getPrice()));
            priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
            priceLabel.setForeground(new Color(0x006600));
            priceLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            detailsPanel.add(priceLabel);
        }

        itemPanel.add(detailsPanel, BorderLayout.CENTER);

        return itemPanel;
    }

    /**
     * Applies custom styling to buttons with hover effects.
     * @param button The button to style
     */
    private void styleButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        button.setFocusPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor.darker());
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setForeground(Color.WHITE);
            }
        });
    }

    /**
     * Applies custom styling to combo boxes with hover effects.
     * @param comboBox The combo box to style
     */
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(Color.BLACK);
        comboBox.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        comboBox.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                comboBox.setBackground(hoverColor);
                comboBox.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                comboBox.setBackground(Color.WHITE);
                comboBox.setForeground(Color.BLACK);
            }
        });

        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (isSelected) {
                    setBackground(hoverColor);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }

                return this;
            }
        });
    }

    /**
     * Applies custom styling to text fields with focus effects.
     * @param textField The text field to style
     */
    private void styleTextField(JTextField textField) {
        textField.setBackground(Color.WHITE);
        textField.setForeground(Color.BLACK);
        textField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                textField.setBorder(BorderFactory.createLineBorder(hoverColor, 2));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                textField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            }
        });

        textField.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!textField.hasFocus()) {
                    textField.setBorder(BorderFactory.createLineBorder(hoverColor, 1));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!textField.hasFocus()) {
                    textField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
                }
            }
        });
    }

    /**
     * Applies custom styling to checkboxes with custom rendering.
     * @param checkBox The checkbox to style
     */
    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setForeground(Color.BLACK);
        checkBox.setOpaque(false);
        checkBox.setContentAreaFilled(false);
        checkBox.setBorderPainted(false);
        checkBox.setFocusPainted(false);

        checkBox.setUI(new javax.swing.plaf.basic.BasicCheckBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JCheckBox cb = (JCheckBox) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Rectangle iconRect = new Rectangle();
                Rectangle textRect = new Rectangle();
                Rectangle viewRect = new Rectangle(0, 0, c.getWidth(), c.getHeight());

                SwingUtilities.layoutCompoundLabel(
                        c, c.getFontMetrics(c.getFont()), cb.getText(),
                        null, cb.getVerticalAlignment(), cb.getHorizontalAlignment(),
                        cb.getVerticalTextPosition(), cb.getHorizontalTextPosition(),
                        viewRect, iconRect, textRect, cb.getIconTextGap()
                );

                int size = 16;
                iconRect.x = 0;
                iconRect.y = (c.getHeight() - size) / 2;
                iconRect.width = size;
                iconRect.height = size;

                g2.setColor(Color.GRAY);
                g2.drawRect(iconRect.x, iconRect.y, iconRect.width - 1, iconRect.height - 1);

                if (cb.isSelected()) {
                    g2.setColor(hoverColor);
                    g2.fillRect(iconRect.x + 1, iconRect.y + 1, iconRect.width - 2, iconRect.height - 2);

                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                    int x = iconRect.x + 3;
                    int y = iconRect.y + 8;
                    g2.drawLine(x, y, x + 3, y + 3);
                    g2.drawLine(x + 3, y + 3, x + 8, y - 2);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fillRect(iconRect.x + 1, iconRect.y + 1, iconRect.width - 2, iconRect.height - 2);
                }

                g2.setColor(cb.getForeground());
                FontMetrics fm = g2.getFontMetrics();
                textRect.x = iconRect.x + iconRect.width + cb.getIconTextGap();
                textRect.y = iconRect.y + ((iconRect.height - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(cb.getText(), textRect.x, textRect.y);

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize(JComponent c) {
                JCheckBox cb = (JCheckBox) c;
                FontMetrics fm = c.getFontMetrics(c.getFont());
                int textWidth = fm.stringWidth(cb.getText());
                int textHeight = fm.getHeight();
                return new Dimension(16 + cb.getIconTextGap() + textWidth, Math.max(16, textHeight));
            }
        });

        checkBox.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                checkBox.setForeground(Color.BLACK);
                checkBox.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                checkBox.setForeground(Color.BLACK);
                checkBox.repaint();
            }
        });

        checkBox.addChangeListener(e -> {
            checkBox.setForeground(Color.BLACK);
            checkBox.repaint();
        });
    }

    /**
     * Applies custom styling to radio buttons with custom rendering.
     * @param radioButton The radio button to style
     */
    private void styleRadioButton(JRadioButton radioButton) {
        radioButton.setForeground(Color.BLACK);
        radioButton.setOpaque(false);
        radioButton.setContentAreaFilled(false);
        radioButton.setBorderPainted(false);
        radioButton.setFocusPainted(false);

        radioButton.setUI(new javax.swing.plaf.basic.BasicRadioButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JRadioButton rb = (JRadioButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Rectangle iconRect = new Rectangle();
                Rectangle textRect = new Rectangle();
                Rectangle viewRect = new Rectangle(0, 0, c.getWidth(), c.getHeight());

                SwingUtilities.layoutCompoundLabel(
                        c, c.getFontMetrics(c.getFont()), rb.getText(),
                        null, rb.getVerticalAlignment(), rb.getHorizontalAlignment(),
                        rb.getVerticalTextPosition(), rb.getHorizontalTextPosition(),
                        viewRect, iconRect, textRect, rb.getIconTextGap()
                );

                int size = 16;
                iconRect.x = 0;
                iconRect.y = (c.getHeight() - size) / 2;
                iconRect.width = size;
                iconRect.height = size;

                if (rb.isSelected()) {
                    g2.setColor(hoverColor);
                } else {
                    g2.setColor(Color.GRAY);
                }
                g2.drawOval(iconRect.x, iconRect.y, iconRect.width - 1, iconRect.height - 1);

                if (rb.isSelected()) {
                    g2.setColor(hoverColor);
                    g2.fillOval(iconRect.x, iconRect.y, iconRect.width - 1, iconRect.height - 1);

                    g2.setColor(Color.WHITE);
                    int innerSize = size - 9;
                    int innerOffset = 4;
                    g2.fillOval(iconRect.x + innerOffset, iconRect.y + innerOffset, innerSize, innerSize);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fillOval(iconRect.x + 1, iconRect.y + 1, iconRect.width - 3, iconRect.height - 3);
                }

                g2.setColor(rb.getForeground());
                FontMetrics fm = g2.getFontMetrics();
                textRect.x = iconRect.x + iconRect.width + rb.getIconTextGap();
                textRect.y = iconRect.y + ((iconRect.height - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(rb.getText(), textRect.x, textRect.y);

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize(JComponent c) {
                JRadioButton rb = (JRadioButton) c;
                FontMetrics fm = c.getFontMetrics(c.getFont());
                int textWidth = fm.stringWidth(rb.getText());
                int textHeight = fm.getHeight();
                return new Dimension(16 + rb.getIconTextGap() + textWidth, Math.max(16, textHeight));
            }
        });

        radioButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                radioButton.setForeground(Color.BLACK);
                radioButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                radioButton.setForeground(Color.BLACK);
                radioButton.repaint();
            }
        });

        radioButton.addChangeListener(e -> {
            radioButton.setForeground(Color.BLACK);
            radioButton.repaint();
        });
    }

    /**
     * Applies custom styling to JList components with selection colors.
     * @param list The JList to style
     */
    private void styleJList(JList<String> list) {
        list.setBackground(Color.WHITE);
        list.setForeground(Color.BLACK);
        list.setSelectionBackground(hoverColor); // Pink color for selected items
        list.setSelectionForeground(Color.WHITE);

        list.setSelectedIndex(-1);

        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (isSelected) {
                    setBackground(hoverColor); // Pink color for selected items
                    setForeground(Color.WHITE);
                    setOpaque(true);
                } else {
                    setBackground(index % 2 == 0 ? new Color(0xF8F8F8) : Color.WHITE);
                    setForeground(Color.BLACK);
                    setOpaque(true);
                }

                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });

        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                list.repaint();
            }
        });
    }

    /**
     * Loads and displays the burger image in the specified label.
     * @param label The label to display the image in
     */
    private void loadBurgerImage(JLabel label) {
        String[] imagePaths = {
            "src/assets/overloaded_burgers_graphic.png",
            "./src/assets/overloaded_burgers_graphic.png",
            "assets/overloaded_burgers_graphic.png",
            "./assets/overloaded_burgers_graphic.png"
        };

        boolean imageLoaded = false;
        for (String path : imagePaths) {
            File imageFile = new File(path);
            if (imageFile.exists()) {
                ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(350, 400, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImg));
                imageLoaded = true;
                break;
            }
        }

        if (!imageLoaded) {
            URL imageUrl = getClass().getResource("/assets/overloaded_burgers_graphic.png");
            if (imageUrl != null) {
                ImageIcon icon = new ImageIcon(imageUrl);
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(350, 400, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImg));
            } else {
                label.setText("<html><center>🍔<br/>Burger Image<br/>Not Found</center></html>");
                label.setFont(new Font("Arial", Font.BOLD, 16));
                label.setForeground(Color.GRAY);
                label.setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY, 2, 5, 5, false));
            }
        }
    }
}
