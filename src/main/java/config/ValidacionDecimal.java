/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author jonat
 */
public class ValidacionDecimal extends DocumentFilter {
        @Override
    public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        StringBuilder builder = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        builder.insert(offset, string);

        if (isValidDecimal(builder.toString())) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        StringBuilder builder = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        builder.replace(offset, offset + length, text);

        if (isValidDecimal(builder.toString())) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean isValidDecimal(String text) {
        try {
            if (text.isEmpty()) {
                return true; // Permitir campo vacío
            }
            Double numero = Double.valueOf(text);
            return numero >= 0 && text.matches("^\\d*\\.?\\d*$");
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
