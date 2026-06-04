package core;

import domain.User;
import domain.Manager;
import domain.Cashier;
import domain.Customer;
import exceptions.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;

public class CLI {
    private static SupermarketSystem system = new SupermarketSystem();
    private static User currentUser = null;
    private static Scanner scanner = new Scanner(System.in);

    // A command is a description + a handler that receives the arguments
    record Command(String usage, Consumer<String[]> handler) {}

    public static void main(String[] args) {

        // Setups a testing environment
        system.setup();
        System.out.println("Welcome to the Supermarket System.");
        runLoop(loginCommands());
        scanner.close();
    }

    // --- Generic loop ---

    private static void runLoop(Map<String, Command> commands) {
        printHelp(commands);
        while (true) {
            String[] parts = prompt();
            if (parts.length == 0) continue;
            String cmd = parts[0].toLowerCase();
            if (cmd.equals("help")) { printHelp(commands); continue; }
            Command c = commands.get(cmd);
            if (c != null) {
                c.handler().accept(parts);
                if (cmd.equals("logout") || cmd.equals("quit")) return;
            } else {
                System.out.println("Unknown command. Type help.");
            }
        }
    }

    private static void printHelp(Map<String, Command> commands) {
        System.out.println("\n--- " + "ALL AVAILABLE COMMANDS " + "---");
        commands.forEach((name, cmd) -> System.out.println("  " + cmd.usage()));
        System.out.println("------------------------------");
    }

    // --- Command maps per role ---

    private static Map<String, Command> loginCommands() {
        Map<String, Command> cmds = new LinkedHashMap<>();
        
        cmds.put("login", new Command("login <username> <password>", CLI::handleLogin));
        cmds.put("quit",  new Command("quit", p -> System.out.println("Goodbye.")));
        cmds.put("runfile", new Command("runfile <path>", CLI::handleRunFile));

        
        return cmds;
    }

    private static Map<String, Command> managerCommands() {
        Map<String, Command> cmds = new LinkedHashMap<>();

        cmds.put("logout", new Command("logout", p -> { currentUser = null; System.out.println("Logged out."); }));

        // Register
        cmds.put("registercashier", new Command("registerCashier <firstName> <surName> <username> <password>", p -> {
            try {
                system.registerCashier(p[1], p[2], p[3], Integer.toString(p[4].hashCode()));
                System.out.println("Cashier registered.");
            } catch (UsernameTakenException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("registercustomer", new Command("registerCustomer <firstName> <surName> <address> <username> <password>", p -> {
            try {
                system.registerCustomer(p[1], p[2], p[3], Integer.toString(p[4].hashCode()));
                System.out.println("Customer registered.");
            } catch (UsernameTakenException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("registermanager", new Command("registerManager <firstName> <surName> <username> <password>", p -> {
            try {
                system.registerManager(p[1], p[2], p[3], Integer.toString(p[4].hashCode()));
                System.out.println("Manager registered.");
            } catch (UsernameTakenException e) {
                System.out.println(e.getMessage());
            }
        }));

        // Inventory
        cmds.put("additem", new Command("addItem <itemName> <category> <price> <weight> <initialStock>", p -> {
            try {
                system.addItem(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]));
                System.out.println("Item added.");
            } catch (CategoryNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("restock", new Command("restock <itemName> <quantity>", p -> {
            try {
                system.restock(p[1], Integer.parseInt(p[2]));
                System.out.println("Item restocked.");
            } catch (ItemNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("setthreshold", new Command("setThreshold <itemName> <threshold>", p ->{         
            try {
                system.setThreshold(p[1], Integer.parseInt(p[2]));
                System.out.println("Threshold set.");
            } catch (ItemNotFoundException e) {
                System.out.println(e.getMessage());
        }}));
        cmds.put("addcategory", new Command("addCategory <categoryName> <perishable>", p -> {
            system.addCategory(p[1], Boolean.parseBoolean(p[2]));
            System.out.println("Category added.");
        }));
        cmds.put("setcategorydiscount", new Command("setCategoryDiscount <categoryName> <discountPercent>", p -> {
            try {
                system.setCategoryDiscount(p[1], Double.parseDouble(p[2]));
                System.out.println("Category discount set.");
            } catch (CategoryNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("showalerts", new Command("showAlerts", p -> {
            System.out.println(system.getAlerts((Manager) currentUser));
        }));
        cmds.put("showalerrors", new Command("showErrors", p -> {
            System.out.println(system.getErrors((Manager) currentUser));
        }));
        cmds.put("showrevenue", new Command("showRevenue", p -> {
            double revenue = system.showRevenue();
            System.out.println("Total revenue: " + revenue);
        }));
        cmds.put("showinventory", new Command("showInventory", p -> {
            System.out.println(system.getStockLevels());
        }));

        return cmds;
    }

    // Cashier
    private static Map<String, Command> cashierCommands() {
        Map<String, Command> cmds = new LinkedHashMap<>();

        cmds.put("logout", new Command("logout", p -> { currentUser = null; System.out.println("Logged out."); }));

        cmds.put("startcheckout", new Command("startCheckout <customerUsername>", p -> {
            try {
                system.startCheckout(p[1]);
                System.out.println("Checkout started for " + p[1] + ".");
            } catch (UserNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("endcheckout", new Command("endChekout", p -> system.endCheckout() ));
        cmds.put("scanitem", new Command("scanItem <itemName> <quantity>", p -> {
            try {
                system.scanItem(p[1], Integer.parseInt(p[2]));
                System.out.println("Scanned " + p[1] + " x " + p[2]);
            } catch (ItemNotFoundException e) {
                System.out.println(e.getMessage());
            } catch (CheckoutNotStarted e){
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("removeitem", new Command("removeItem <itemName>", p->{
            try {
                system.removeItem(p[1]);
                System.out.println("Removed " + p[1]);
            } catch (ItemNotFoundException e) {
                System.out.println(e.getMessage());
            } catch (CheckoutNotStarted e){
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("getcart", new Command("getCart", p -> System.out.println(system.getCart())));
        cmds.put("computebill", new Command("computeBill", p -> {
            try {
                system.computeBill();
            } catch (ExceededWeightLimitException e) {
                System.out.println("Delivery refused: order exceeds 50kg.");
            } catch (CheckoutNotStarted e){
                System.out.println(e.getMessage());
            }
        }));
        cmds.put("pay", new Command("pay <cardNumber> <cardPin>", p -> {
            try {
                PayementResult result = system.pay(p[1], p[2]);
                switch (result) {
                    case SUCCESS            -> System.out.println("Payment successful.");
                    case INSUFFICIENT_FUNDS -> System.out.println("Insufficient funds.");
                    case INVALID_PIN        -> System.out.println("Invalid PIN.");
                    case CARD_NOT_FOUND     -> System.out.println("Card not found.");
                    case AUTH_DENIED        -> System.out.println("Payment refused by bank.");
                }
            } catch (ExceededWeightLimitException e) {
                System.out.println("Delivery refused: order exceeds 50kg.");
            } catch (UnavailableItemInStockException e) {
                System.out.println("Payment cancelled: " + e.getMessage());
            } catch (CheckoutNotStarted e){
                System.out.println(e.getMessage());
            }
        }));

        return cmds;
    }

    private static Map<String, Command> customerCommands() {
        Map<String, Command> cmds = new LinkedHashMap<>();

        cmds.put("logout", new Command("logout", p -> { currentUser = null; System.out.println("Logged out."); }));

        cmds.put("subscribetoplan", new Command("subscribeToPlan <planName> <cardNumber> <cardPin>", p -> {
                PayementResult result = system.subscribeToPlan((Customer) currentUser, p[1], p[2], p[3]);
                switch (result) {
                    case SUCCESS            -> System.out.println("Payment successful.");
                    case INSUFFICIENT_FUNDS -> System.out.println("Insufficient funds.");
                    case INVALID_PIN        -> System.out.println("Invalid PIN.");
                    case CARD_NOT_FOUND     -> System.out.println("Card not found.");
                    case AUTH_DENIED        -> System.out.println("Payment refused by bank.");
                }
        } ));
        cmds.put("requestdelivery", new Command("requestDelviery", p -> system.requestDelivery((Customer) currentUser)));
        cmds.put("setdistance", new Command("setDistance <km>", p ->
            ((Customer) currentUser).setDistance(Double.parseDouble(p[1]))
        ));
        return cmds;
    }

    // --- Handlers ---

    private static void handleLogin(String[] parts) {
        if (parts.length != 3) { System.out.println("Usage: LOGIN <username> <password>"); return; }
        try {
            String hash = Integer.toString(parts[2].hashCode());
            currentUser = system.login(parts[1], hash);
            System.out.println("Logged in as " + currentUser.getUsername() + ".");
            if (currentUser instanceof Manager) runLoop(managerCommands());
            else if (currentUser instanceof Cashier) runLoop(cashierCommands());
            else if (currentUser instanceof Customer) runLoop(customerCommands());
        } catch (UserNotFoundException e) {
            System.out.println("User not found.");
        } catch (IncorrectPasswordException e) {
            System.out.println("Incorrect password.");
        }
    }

    private static void handleRunFile(String[] parts) {
    if (parts.length != 2) { System.out.println("Usage: runfile <path>"); return; }
    try {
        java.io.InputStream chained = new java.io.SequenceInputStream(
            new java.io.FileInputStream(parts[1]), System.in
        );
        scanner = new Scanner(chained);
        System.out.println("Running file: " + parts[1]);
    } catch (java.io.FileNotFoundException e) {
        System.out.println("File not found: " + parts[1]);
    }
}

    // --- Utility ---

    private static String[] prompt() {
        System.out.print("> ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty() || line.startsWith("#")) return new String[0];
        return line.split("\\s+");
    }
}
