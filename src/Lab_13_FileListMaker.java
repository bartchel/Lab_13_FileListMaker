import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Lab_13_FileListMaker {

    private static final String FILE_EXT = ".txt";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        ArrayList<String> list = new ArrayList<>();
        boolean done = false;
        boolean needsToBeSaved = false;   // dirty flag
        String currentFileName = null;

        while (!done) {
            displayList(list);
            String cmd = SafeInput.getRegExString(in,
                    "\n[A-Add, D-Delete, I-Insert, M-Move, C-Clear, O-Open, S-Save, V-View, Q-Quit]: ",
                    "[AaDdIiMmCcOoSsVvQq]");

            try {
                switch (cmd.toUpperCase()) {

                    case "A":
                        addItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "D":
                        deleteItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "I":
                        insertItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "M":
                        moveItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "C":
                        if (!list.isEmpty())
                        {
                            if (SafeInput.getYNConfirm(in, "Clear entire list?"))
                            {
                                list.clear();
                                needsToBeSaved = true;
                            }
                        }
                        break;

                    case "O":
                        if (needsToBeSaved) {
                            if (SafeInput.getYNConfirm(in, "Current list has unsaved changes. Save before opening another?"))
                            {
                                if (currentFileName == null) currentFileName = getFileName(in);
                                saveFile(currentFileName, list);
                                needsToBeSaved = false;
                            }
                        }
                        currentFileName = getFileName(in);
                        list = loadFile(currentFileName);
                        System.out.println("File loaded successfully.");
                        break;

                    case "S":
                        if (currentFileName == null)
                        {
                            currentFileName = getFileName(in);
                        }
                        saveFile(currentFileName, list);
                        needsToBeSaved = false;
                        break;

                    case "V":
                        displayList(list);
                        break;

                    case "Q":
                        if (needsToBeSaved)
                        {
                            if (SafeInput.getYNConfirm(in, "You have unsaved changes. Save before quitting?"))
                            {
                                if (currentFileName == null) currentFileName = getFileName(in);
                                saveFile(currentFileName, list);
                            }
                        }
                        done = true;
                        break;
                }

            } catch (IOException e) {
                System.out.println("ERROR: File operation failed → " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
    }


    private static void saveFile(String fileName, ArrayList<String> list) throws IOException {
        Path file = Paths.get(fileName);
        Files.write(file, list);
        System.out.println("Saved to: " + fileName);
    }

    private static ArrayList<String> loadFile(String fileName) throws IOException {
        Path file = Paths.get(fileName);

        if (!Files.exists(file))
        {
            throw new IOException("File not found: " + fileName);
        }

        List<String> lines = Files.readAllLines(file);
        return new ArrayList<>(lines);
    }

    private static String getFileName(Scanner in) {
        String fileName = SafeInput.getNonZeroLenString(in, "Enter filename (without extension): ");
        return fileName + FILE_EXT;
    }


    private static void addItem(Scanner in, ArrayList<String> list) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to add: ");
        list.add(item);
    }

    private static void deleteItem(Scanner in, ArrayList<String> list) {
        if (list.isEmpty())
        {
            System.out.println("List is empty.");
            return;
        }

        displayList(list);
        int choice = SafeInput.getRangedInt(in, "Item number to delete: ", 1, list.size());
        list.remove(choice - 1);
    }

    private static void insertItem(Scanner in, ArrayList<String> list) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to insert: ");
        int pos = SafeInput.getRangedInt(in, "Insert at position (1-" + (list.size() + 1) + "): ",
                1, list.size() + 1);
        list.add(pos - 1, item);
    }

    private static void moveItem(Scanner in, ArrayList<String> list) {
        if (list.size() < 2)
        {
            System.out.println("Need at least two items to move.");
            return;
        }

        displayList(list);

        int from = SafeInput.getRangedInt(in, "Move FROM (1-" + list.size() + "): ",
                1, list.size());
        int to = SafeInput.getRangedInt(in, "Move TO (1-" + list.size() + "): ",
                1, list.size());

        String temp = list.remove(from - 1);
        list.add(to - 1, temp);
    }

    private static void displayList(ArrayList<String> list)
    {
        System.out.println("\n---------- FILE LIST MAKER ----------");
        if (list.isEmpty())
        {
            System.out.println("Current List: (empty)");
        }
        else
        {
            for (int i = 0; i < list.size(); i++)
            {
                System.out.printf("%3d: %s%n", i + 1, list.get(i));
            }
        }
        System.out.println("-------------------------------------");
    }
}
