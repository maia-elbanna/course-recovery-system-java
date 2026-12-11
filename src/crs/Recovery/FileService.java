package crs.Recovery;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileService {
    public static List<String> readFile(String filename) {
        List<String> lines = null;
        try {
            String trimmedFilename = filename.trim();
            lines = Files.readAllLines(Paths.get(trimmedFilename));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error reading " + filename + ": " + ex.getMessage());
            return new ArrayList<>();
        }
        return lines;
    }

    public static void writeFile(String filename, List<String> lines) {
        try {
            Files.write(Paths.get(filename), lines);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error writing " + filename + ": " + ex.getMessage());
        }
    }
}