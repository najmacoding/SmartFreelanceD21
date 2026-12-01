/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.JTableHeader;

public class SwingTheme {
    // Palet warna sesuai Style Guide Figma
    public static final Color BG = Color.decode("#EEEEEE");
    public static final Color WHITE = Color.decode("#FFFFFF");
    public static final Color TEXT = Color.decode("#333333");
    public static final Color MUTED = Color.decode("#6E6E6E");
    public static final Color BORDER = Color.decode("#7A8AA3");
    public static final Color BTN = Color.decode("#DDE8F3");
    public static final Color BTN_BORDER = Color.decode("#6382BF");
    public static final Color SELECTION = Color.decode("#B8CFE5");
    public static final Color HEADER = Color.decode("#D7DFEB");
    public static final Color GRID = Color.decode("#C8C8C8");
    public static final Color GROUP = Color.decode("#A0A0A0");
    public static final Color PROGRESS = Color.decode("#A8C0E0");
    public static final Color LINK = Color.decode("#1A4FBF");
    public static final Color OK = Color.decode("#2E7D32");
    public static final Color WARN = Color.decode("#B26A00");
    public static final Color ERROR = Color.decode("#CC0000");

    public static final Font FONT_REGULAR = new Font("Arial", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Arial", Font.BOLD, 12);
    public static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Arial", Font.BOLD, 14);

    public static JButton createButton(String text, boolean selected) {
        JButton btn = new JButton(text);
        btn.setFont(selected ? FONT_BOLD : FONT_REGULAR);
        btn.setForeground(TEXT);
        btn.setBackground(selected ? SELECTION : BTN);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
            new LineBorder(BTN_BORDER, 1),
            new EmptyBorder(6, 14, 6, 14)
        ));
        return btn;
    }

    public static TitledBorder createGroupBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
            new LineBorder(GROUP, 1),
            " " + title + " "
        );
        tb.setTitleFont(FONT_REGULAR);
        tb.setTitleColor(TEXT);
        return tb;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(GRID);
        table.setRowHeight(26);
        table.setShowGrid(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(HEADER);
        header.setForeground(TEXT);
        header.setBorder(new LineBorder(BORDER, 1));
    }

    public static JPanel createStatusBar(String userInfo) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 4));
        bar.setBackground(BG);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, GROUP));
        JLabel lblUser = new JLabel(userInfo);
        lblUser.setFont(FONT_REGULAR);
        lblUser.setForeground(MUTED);
        JLabel lblDb = new JLabel("Database: terhubung (MySQL)");
        lblDb.setFont(FONT_REGULAR);
        lblDb.setForeground(MUTED);
        bar.add(lblUser);
        bar.add(lblDb);
        return bar;
    }
}
