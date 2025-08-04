import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static ArrayList<String> itemList = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static String currentFilename = null;

    public static void main(String[] args) {
        boolean quit = false;

        do {
            Litz();
            Menu();
            String cmd = SafeInput.getRegExString(in, "Enter your choice", "[AaDdIiMmCcVvOoSsQq]").toUpperCase();

            try {
                switch (cmd) {
                    case "A": Addmorestuff(); break;
                    case "D": Deli(); break;
                    case "I": More(); break;
                    case "M": Move(); break;
                    case "C": Clear(); break;
                    case "V": printmore(); break;
                    case "O": openList(); break;
                    case "S": saveList(); break;
                    case "Q": quit = StopNow(); break;
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }

        } while (!quit);
        System.out.println("Goodbye!");
    }

    private static void Menu() {
        System.out.println("\nMenu Options:");
        System.out.println("A = Add an item to the list");
        System.out.println("D = Delete an item from the list");
        System.out.println("I = Insert an item into the list");
        System.out.println("M = Move an item");
        System.out.println("C = Clear the list");
        System.out.println("V = View the list");
        System.out.println("O = Open list from disk");
        System.out.println("S = Save list to disk");
        System.out.println("Q = Quit the program");
    }

    private static void Litz() {
        SafeInput.prettyHeader("Current List");
        if (itemList.isEmpty()) {
            System.out.println("The list is currently empty.");
        } else {
            for (int i = 0; i < itemList.size(); i++) {
                System.out.printf("%d: %s\n", i + 1, itemList.get(i));
            }
        }
    }

    private static void Addmorestuff() {
        System.out.println("Add Item");
        String item = SafeInput.getNonZeroLengthString(in, "Enter item to add");
        itemList.add(item);
        needsToBeSaved = true;
    }

    private static void Deli() {
        System.out.println("Delete Item");
        if (itemList.isEmpty()) {
            System.out.println("List is empty. Nothing to delete.");
            return;
        }
        int index = SafeInput.getRangedInt(in, "Enter item number to delete", 1, itemList.size());
        itemList.remove(index - 1);
        System.out.println("Item deleted.");
        needsToBeSaved = true;
    }

    private static void More() {
        System.out.println("Insert Item");
        String item = SafeInput.getNonZeroLengthString(in, "Enter item to insert");
        int index = SafeInput.getRangedInt(in, "Enter position to insert at", 1, itemList.size() + 1);
        itemList.add(index - 1, item);
        System.out.println("Item inserted.");
        needsToBeSaved = true;
    }

    private static void Move() {
        System.out.println("Move Item");
        if (itemList.size() < 2) {
            System.out.println("Need at least two items to move.");
            return;
        }
        int fromIndex = SafeInput.getRangedInt(in, "Enter index of item to move", 1, itemList.size()) - 1;
        int toIndex = SafeInput.getRangedInt(in, "Enter index to move to", 1, itemList.size()) - 1;

        String item = itemList.remove(fromIndex);
        itemList.add(toIndex, item);
        System.out.println("Item moved.");
        needsToBeSaved = true;
    }

    private static void Clear() {
        System.out.println("Clear List");
        if (itemList.isEmpty()) {
            System.out.println("List is already empty.");
        } else {
            if (SafeInput.getYNConfirm(in, "Are you sure you want to clear the list?")) {
                itemList.clear();
                System.out.println("List cleared.");
                needsToBeSaved = true;
            }
        }
    }

    private static void printmore() {
        System.out.println("View List");
        Litz();
    }

    private static void openList() throws IOException {
        if (needsToBeSaved) {
            if (SafeInput.getYNConfirm(in, "You have unsaved changes. Save first?")) {
                saveList();
            }
        }
        String filename = SafeInput.getNonZeroLengthString(in, "Enter filename to open (without .txt)") + ".txt";
        Path path = Paths.get(filename);
        if (Files.exists(path)) {
            itemList = new ArrayList<>(Files.readAllLines(path));
            currentFilename = filename;
            needsToBeSaved = false;
            System.out.println("File loaded: " + filename);
        } else {
            System.out.println("File not found.");
        }
    }

    private static void saveList() throws IOException {
        if (currentFilename == null) {
            currentFilename = SafeInput.getNonZeroLengthString(in, "Enter filename to save as (without .txt)") + ".txt";
        }
        Path path = Paths.get(currentFilename);
        Files.write(path, itemList);
        needsToBeSaved = false;
        System.out.println("List saved to: " + currentFilename);
    }

    private static boolean StopNow() throws IOException {
        if (needsToBeSaved) {
            if (SafeInput.getYNConfirm(in, "You have unsaved changes. Save before quitting?")) {
                saveList();
            }
        }
        return SafeInput.getYNConfirm(in, "Are you sure you want to quit?");
    }
}