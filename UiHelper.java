package ui;

import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import service.ValidationException;

/**
 * Small helpers shared by the screens: message dialogs, number parsing and table set-up.
 * Only user-interface work lives here; business rules stay in the service package.
 */
final class UiHelper {
    static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 13);

    private UiHelper() { }

    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Converts text to a number; throws a clear message for empty or non-numeric text. */
    static double parseDouble(String text, String fieldName) throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) throw new ValidationException(fieldName + " is required.");
        try {
            double number = Double.parseDouble(value);
            if (Double.isNaN(number) || Double.isInfinite(number)) {
                throw new ValidationException(fieldName + " must be a valid number.");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a number (for example 40 or 12.5).");
        }
    }

    /** Converts text to a whole number (for example an odometer reading). */
    static int parseInt(String text, String fieldName) throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) throw new ValidationException(fieldName + " is required.");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number (for example 15000).");
        }
    }

    static String litres(double value) {
        return String.format("%.1f", value);
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(TITLE_FONT);
        return label;
    }

    /** A table model whose cells cannot be edited by the user. */
    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    static void styleTable(JTable table) {
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
    }
}
