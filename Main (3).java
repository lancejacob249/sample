import java.util.Scanner;

public class InventorySystem {

    static final int MAX_ITEMS = 50;
    static final int LOW_STOCK_LIMIT = 5;
    static final String LINE = "--------------------------------------------";
    static final String TABLE_LINE =
            "+------+------------------+-------+----------+--------------+";
    static final String STAFF_LINE = "+------+------------------+";
    static final int MAX_STAFF = 3;
    static final String ADMIN_PIN = "1234";

    static int[] itemId = new int[MAX_ITEMS];
    static String[] itemName = new String[MAX_ITEMS];
    static int[] itemQty = new int[MAX_ITEMS];
    static double[] itemPrice = new double[MAX_ITEMS];
    static int itemCount = 0;

    static String[] staffName = new String[MAX_STAFF];
    static String[] staffPin = new String[MAX_STAFF];
    static int staffCount = 0;

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int role;

        do {
            displayRoleMenu();
            role = readInt("  Choose an option (0-2): ");

            switch (role) {
                case 1:
                    if (adminLogin()) {
                        adminMenu();
                    }
                    break;
                case 2:
                    if (staffLogin()) {
                        staffMenu();
                    }
                    break;
                case 0:
                    System.out.println(
                            "\n  Goodbye! Thank you for using the Inventory Management System.");
                    break;
                default:
                    System.out.println(
                            "  [INVALID] Please choose a number from 0 to 2.");
            }
        } while (role != 0);

        sc.close();
    }

    static boolean adminLogin() {
        printHeader("ADMIN LOGIN");

        for (int attempt = 1; attempt <= 3; attempt++) {
            String pin = readText("  Admin PIN  : ");

            if (pin.equals(ADMIN_PIN)) {
                System.out.println("  [SUCCESS] Welcome, Store Owner!");
                return true;
            }

            System.out.println(
                    "  [ERROR] Wrong PIN. Attempts left: " + (3 - attempt));
        }

        System.out.println(
                "  [ERROR] Too many wrong attempts. Access denied.");
        return false;
    }

    static boolean staffLogin() {
        printHeader("STAFF LOGIN");

        if (staffCount == 0) {
            System.out.println(
                    "  [INFO] No staff accounts yet. Ask the owner to add one.");
            return false;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            String name = readText("  Staff name : ");
            String pin = readText("  PIN        : ");
            int index = findStaffIndex(name);

            if (index != -1 && staffPin[index].equals(pin)) {
                System.out.println(
                        "  [SUCCESS] Welcome, " + staffName[index] + "!");
                return true;
            }

            System.out.println(
                    "  [ERROR] Wrong name or PIN. Attempts left: "
                            + (3 - attempt));
        }

        System.out.println(
                "  [ERROR] Too many wrong attempts. Access denied.");
        return false;
    }

    static void adminMenu() {
        int choice;

        do {
            displayAdminMenu();
            choice = readInt("  Choose an option (0-8): ");

            switch (choice) {
                case 1:
                    addItem();
                    break;
                case 2:
                    viewAllItems();
                    break;
                case 3:
                    findItem();
                    break;
                case 4:
                    editItem();
                    break;
                case 5:
                    removeItem();
                    break;
                case 6:
                    addStaff();
                    break;
                case 7:
                    viewStaff();
                    break;
                case 8:
                    removeStaff();
                    break;
                case 0:
                    System.out.println(
                            "\n  Logged out. Returning to the main screen...");
                    break;
                default:
                    System.out.println(
                            "  [INVALID] Please choose a number from 0 to 8.");
            }
        } while (choice != 0);
    }

    static void staffMenu() {
        int choice;

        do {
            displayStaffMenu();
            choice = readInt("  Choose an option (0-4): ");

            switch (choice) {
                case 1:
                    addItem();
                    break;
                case 2:
                    viewAllItems();
                    break;
                case 3:
                    findItem();
                    break;
                case 4:
                    editItem();
                    break;
                case 0:
                    System.out.println(
                            "\n  Logged out. Returning to the main screen...");
                    break;
                default:
                    System.out.println(
                            "  [INVALID] Please choose a number from 0 to 4.");
            }
        } while (choice != 0);
    }

    static void displayRoleMenu() {
        System.out.println();
        System.out.println("+==========================================+");
        System.out.println("|       INVENTORY MANAGEMENT SYSTEM        |");
        System.out.println("|        Small Store Stock Manager         |");
        System.out.println("+==========================================+");
        menuLine("Who is using the system?");
        menuLine("[1]  Store Owner (Admin)");
        menuLine("[2]  Staff");
        menuLine("[0]  Exit");
        System.out.println("+==========================================+");
    }

    static void displayAdminMenu() {
        System.out.println();
        System.out.println("+==========================================+");
        System.out.println("|       INVENTORY MANAGEMENT SYSTEM        |");
        System.out.println("|           STORE OWNER (ADMIN)            |");
        System.out.println("+==========================================+");
        menuLine("[1]  Add New Item");
        menuLine("[2]  Show All Items");
        menuLine("[3]  Find an Item");
        menuLine("[4]  Edit an Item");
        menuLine("[5]  Remove an Item");
        menuLine("[6]  Add Staff");
        menuLine("[7]  View Staff");
        menuLine("[8]  Remove Staff");
        menuLine("[0]  Log out");
        System.out.println("+==========================================+");
    }

    static void displayStaffMenu() {
        System.out.println();
        System.out.println("+==========================================+");
        System.out.println("|       INVENTORY MANAGEMENT SYSTEM        |");
        System.out.println("|                  STAFF                   |");
        System.out.println("+==========================================+");
        menuLine("[1]  Add New Item");
        menuLine("[2]  Show All Items");
        menuLine("[3]  Find an Item");
        menuLine("[4]  Edit an Item");
        menuLine("[0]  Log out");
        System.out.println("+==========================================+");
    }

    static void addStaff() {
        printHeader("ADD STAFF");

        if (staffCount == MAX_STAFF) {
            System.out.println(
                    "  [ERROR] The staff list is full (" + MAX_STAFF
                            + " staff). Remove a staff first.");
            return;
        }

        String name = readText("  Staff name : ");

        if (name.equals("admin") || findStaffIndex(name) != -1) {
            System.out.println(
                    "  [ERROR] The name " + name
                            + " is already taken. Staff not added.");
            return;
        }

        String pin = readText("  PIN        : ");

        while (pin.length() < 4) {
            System.out.println(
                    "  [INVALID] PIN must be at least 4 characters.");
            pin = readText("  PIN        : ");
        }

        staffName[staffCount] = name;
        staffPin[staffCount] = pin;
        staffCount++;

        System.out.println(
                "  [SUCCESS] Staff account created for " + name + ".");
    }

    static void viewStaff() {
        printHeader("STAFF ACCOUNTS");

        if (staffCount == 0) {
            System.out.println("  [INFO] No staff accounts yet.");
            return;
        }

        System.out.println(STAFF_LINE);
        System.out.printf("| %-4s | %-16s |%n", "No.", "Staff Name");
        System.out.println(STAFF_LINE);

        for (int i = 0; i < staffCount; i++) {
            System.out.printf(
                    "| %-4d | %-16.16s |%n", i + 1, staffName[i]);
        }

        System.out.println(STAFF_LINE);
        System.out.println("  Total staff : " + staffCount);
    }

    static void removeStaff() {
        printHeader("REMOVE STAFF");

        if (staffCount == 0) {
            System.out.println("  [INFO] No staff accounts to remove.");
            return;
        }

        String name = readText("  Staff name : ");
        int index = findStaffIndex(name);

        if (index == -1) {
            System.out.println(
                    "  [ERROR] Staff not found. Nothing was removed.");
            return;
        }

        boolean confirmed = removeItem(
                "\n  Remove " + staffName[index] + "? (Y/N) : ");

        if (confirmed) {
            for (int i = index; i < staffCount - 1; i++) {
                staffName[i] = staffName[i + 1];
                staffPin[i] = staffPin[i + 1];
            }

            staffCount--;
            System.out.println("  [SUCCESS] Staff account removed.");
        } else {
            System.out.println("  [INFO] Remove cancelled.");
        }
    }

    static int findStaffIndex(String name) {
        for (int i = 0; i < staffCount; i++) {
            if (staffName[i].equals(name)) {
                return i;
            }
        }

        return -1;
    }

    static void menuLine(String text) {
        System.out.printf("|  %-40s|%n", text);
    }

    static void printHeader(String title) {
        System.out.println("\n>> " + title);
        System.out.println(LINE);
    }

    static void addItem() {
        printHeader("ADD NEW ITEM");

        if (itemCount == MAX_ITEMS) {
            System.out.println(
                    "  [ERROR] The inventory is full (" + MAX_ITEMS
                            + " items). Remove an item first.");
            return;
        }

        int id = readIntMin("  Item ID      : ", 1);

        if (findIndexById(id) != -1) {
            System.out.println(
                    "  [ERROR] Item ID " + id
                            + " already exists. Item not added.");
            return;
        }

        String name = readText("  Item Name    : ");
        int qty = readIntMin("  Quantity     : ", 0);
        double price = readDoubleMin("  Unit Price   : ", 0.01);

        itemId[itemCount] = id;
        itemName[itemCount] = name;
        itemQty[itemCount] = qty;
        itemPrice[itemCount] = price;
        itemCount++;

        System.out.println("  [SUCCESS] Item added to the inventory.");
    }

    static void viewAllItems() {
        printHeader("ALL ITEMS");

        if (itemCount == 0) {
            System.out.println(
                    "  [INFO] No items in the inventory yet.");
            return;
        }

        double totalValue = 0;

        System.out.println(TABLE_LINE);
        System.out.printf(
                "| %-4s | %-16s | %5s | %8s | %-12s |%n",
                "ID", "Item Name", "Qty", "Price", "Status");
        System.out.println(TABLE_LINE);

        for (int i = 0; i < itemCount; i++) {
            System.out.printf(
                    "| %-4d | %-16.16s | %5d | %8.2f | %-12s |%n",
                    itemId[i],
                    itemName[i],
                    itemQty[i],
                    itemPrice[i],
                    getStatus(itemQty[i]));

            totalValue += itemQty[i] * itemPrice[i];
        }

        System.out.println(TABLE_LINE);
        System.out.println("  Total items           : " + itemCount);
        System.out.printf(
                "  Total inventory value : %.2f%n", totalValue);
    }

    static void findItem() {
        printHeader("FIND AN ITEM");

        int id = readInt("  Item ID      : ");
        int index = findIndexById(id);

        if (index == -1) {
            System.out.println("  [ERROR] Item not found.");
        } else {
            System.out.println();
            displayItem(index);
        }
    }

    static void editItem() {
        printHeader("EDIT AN ITEM");

        if (itemCount == 0) {
            System.out.println("  [INFO] No items to edit.");
            return;
        }

        int id = readInt("  Item ID      : ");
        int index = findIndexById(id);

        if (index == -1) {
            System.out.println(
                    "  [ERROR] Item not found. Nothing was changed.");
            return;
        }

        System.out.println();
        displayItem(index);

        System.out.println("\n  What would you like to edit?");
        System.out.println("    [1] Item Name");
        System.out.println("    [2] Quantity");
        System.out.println("    [3] Unit Price");
        System.out.println("    [0] Cancel");

        int option = readInt("  Choose an option (0-3): ");

        switch (option) {
            case 1:
                itemName[index] = readText("  New Item Name  : ");
                System.out.println("  [SUCCESS] Item name updated.");
                break;
            case 2:
                itemQty[index] = readIntMin(
                        "  New Quantity   : ", 0);
                System.out.println("  [SUCCESS] Quantity updated.");
                break;
            case 3:
                itemPrice[index] = readDoubleMin(
                        "  New Unit Price : ", 0.01);
                System.out.println("  [SUCCESS] Unit price updated.");
                break;
            case 0:
                System.out.println("  [INFO] Edit cancelled.");
                break;
            default:
                System.out.println(
                        "  [INVALID] Please choose a number from 0 to 3."
                                + " Nothing was changed.");
        }
    }

    static void removeItem() {
        printHeader("REMOVE AN ITEM");

        if (itemCount == 0) {
            System.out.println("  [INFO] No items to remove.");
            return;
        }

        int id = readInt("  Item ID      : ");
        int index = findIndexById(id);

        if (index == -1) {
            System.out.println(
                    "  [ERROR] Item not found. Nothing was removed.");
            return;
        }

        System.out.println();
        displayItem(index);

        boolean confirmed = removeItem(
                "\n  Remove this item? (Y/N) : ");

        if (confirmed) {
            for (int i = index; i < itemCount - 1; i++) {
                itemId[i] = itemId[i + 1];
                itemName[i] = itemName[i + 1];
                itemQty[i] = itemQty[i + 1];
                itemPrice[i] = itemPrice[i + 1];
            }

            itemCount--;
            System.out.println(
                    "  [SUCCESS] Item removed from the inventory.");
        } else {
            System.out.println("  [INFO] Remove cancelled.");
        }
    }

    static int findIndexById(int id) {
        for (int i = 0; i < itemCount; i++) {
            if (itemId[i] == id) {
                return i;
            }
        }

        return -1;
    }

    static String getStatus(int qty) {
        if (qty == 0) {
            return "OUT OF STOCK";
        } else if (qty <= LOW_STOCK_LIMIT) {
            return "LOW STOCK";
        } else {
            return "In stock";
        }
    }

    static void displayItem(int index) {
        System.out.println("  Item ID    : " + itemId[index]);
        System.out.println("  Item Name  : " + itemName[index]);
        System.out.println("  Quantity   : " + itemQty[index]);
        System.out.printf("  Unit Price : %.2f%n", itemPrice[index]);
        System.out.println(
                "  Status     : " + getStatus(itemQty[index]));
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println(
                        "  [INVALID] This field cannot be blank. Please try again.");
                continue;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "  [INVALID] Please enter a whole number.");
            }
        }
    }

    static int readIntMin(String prompt, int min) {
        int value = readInt(prompt);

        while (value < min) {
            System.out.println(
                    "  [INVALID] Value must be at least " + min + ".");
            value = readInt(prompt);
        }

        return value;
    }

    static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println(
                        "  [INVALID] This field cannot be blank. Please try again.");
                continue;
            }

            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "  [INVALID] Please enter a number.");
            }
        }
    }

    static double readDoubleMin(String prompt, double min) {
        double value = readDouble(prompt);

        while (value < min) {
            System.out.println(
                    "  [INVALID] Value must be at least " + min + ".");
            value = readDouble(prompt);
        }

        return value;
    }

    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();

            if (text.isEmpty()) {
                System.out.println(
                        "  [INVALID] This field cannot be blank. Please try again.");
            } else {
                return text;
            }
        }
    }

    static boolean removeItem(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = sc.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            } else if (answer.equalsIgnoreCase("N")) {
                return false;
            } else {
                System.out.println(
                        "  [INVALID] Please enter Y or N.");
            }
        }
    }
}