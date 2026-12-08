package com.titipet.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Ô chọn ngày chỉ đọc (dd/MM/yyyy), bấm vào ô hoặc biểu tượng 📅 để mở popup lịch.
 * Hỗ trợ giới hạn ngày nhỏ nhất/lớn nhất: ngày ngoài khoảng bị vô hiệu hóa trong lịch.
 * Chỉ là component giao diện, không liên quan DB/entity.
 */
public class DatePickerField extends JPanel {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Color COLOR_PRIMARY = new Color(24, 119, 242);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(203, 213, 225);
    private static final Color COLOR_DISABLED = new Color(203, 213, 225);

    private final JTextField display = new JTextField();
    private final JLabel icon = new JLabel("📅");
    private LocalDate date;
    private LocalDate minDate;
    private LocalDate maxDate;
    private Consumer<LocalDate> onUserSelected;

    public DatePickerField(LocalDate initial) {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        setPreferredSize(new Dimension(0, 38));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        display.setEditable(false);
        display.setFocusable(false);
        display.setBorder(new EmptyBorder(0, 10, 0, 10));
        display.setBackground(Color.WHITE);
        display.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        display.setForeground(COLOR_TEXT);
        display.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        icon.setForeground(COLOR_MUTED);
        icon.setBorder(new EmptyBorder(0, 0, 0, 10));
        icon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        icon.setToolTipText("Chọn ngày trên lịch");

        add(display, BorderLayout.CENTER);
        add(icon, BorderLayout.EAST);

        MouseAdapter opener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) showCalendarPopup();
            }
        };
        display.addMouseListener(opener);
        icon.addMouseListener(opener);

        setDate(initial);
    }

    public LocalDate getDate() {
        return date;
    }

    /** Đặt ngày bằng code (không kích hoạt listener chọn ngày). */
    public void setDate(LocalDate value) {
        this.date = value;
        display.setText(value == null ? "" : value.format(DF));
    }

    public void setMinDate(LocalDate min) {
        this.minDate = min;
    }

    public void setMaxDate(LocalDate max) {
        this.maxDate = max;
    }

    /** Được gọi khi NGƯỜI DÙNG chọn một ngày trong lịch. */
    public void setOnDateSelected(Consumer<LocalDate> listener) {
        this.onUserSelected = listener;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        display.setEnabled(enabled);
        display.setDisabledTextColor(COLOR_MUTED);
        display.setBackground(enabled ? Color.WHITE : new Color(241, 245, 249));
        setBackground(enabled ? Color.WHITE : new Color(241, 245, 249));
        icon.setEnabled(enabled);
        display.setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        icon.setCursor(display.getCursor());
    }

    private boolean choPhep(LocalDate d) {
        return (minDate == null || !d.isBefore(minDate))
                && (maxDate == null || !d.isAfter(maxDate));
    }

    private void showCalendarPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        JPanel calendar = new JPanel(new BorderLayout(5, 8));
        calendar.setBackground(Color.WHITE);
        calendar.setBorder(new EmptyBorder(10, 10, 10, 10));

        LocalDate start = date != null ? date : (minDate != null && minDate.isAfter(LocalDate.now()) ? minDate : LocalDate.now());
        YearMonth[] shown = {YearMonth.from(start)};

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JButton previous = navButton("‹");
        JButton next = navButton("›");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        monthLabel.setForeground(COLOR_TEXT);
        header.add(previous, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        JPanel days = new JPanel(new GridLayout(0, 7, 3, 3));
        days.setOpaque(false);
        for (String d : new String[]{"T2", "T3", "T4", "T5", "T6", "T7", "CN"}) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 10));
            l.setForeground(COLOR_MUTED);
            days.add(l);
        }

        Runnable render = () -> {
            monthLabel.setText("Tháng " + shown[0].getMonthValue() + " / " + shown[0].getYear());
            while (days.getComponentCount() > 7) days.remove(7);
            int offset = shown[0].atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < offset; i++) days.add(new JLabel(""));
            for (int day = 1; day <= shown[0].lengthOfMonth(); day++) {
                LocalDate d = shown[0].atDay(day);
                JButton b = new JButton(String.valueOf(day));
                b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                b.setFocusPainted(false);
                b.setMargin(new Insets(5, 5, 5, 5));
                b.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
                boolean ok = choPhep(d);
                b.setEnabled(ok);
                if (d.equals(date)) {
                    b.setBackground(COLOR_PRIMARY);
                    b.setForeground(Color.WHITE);
                } else {
                    b.setBackground(ok ? Color.WHITE : new Color(248, 250, 252));
                    b.setForeground(ok ? COLOR_TEXT : COLOR_DISABLED);
                }
                b.addActionListener(e -> {
                    setDate(d);
                    popup.setVisible(false);
                    if (onUserSelected != null) onUserSelected.accept(d);
                });
                days.add(b);
            }
            days.revalidate();
            days.repaint();
        };

        previous.addActionListener(e -> { shown[0] = shown[0].minusMonths(1); render.run(); });
        next.addActionListener(e -> { shown[0] = shown[0].plusMonths(1); render.run(); });
        calendar.add(header, BorderLayout.NORTH);
        calendar.add(days, BorderLayout.CENTER);
        render.run();
        popup.add(calendar);
        popup.show(this, 0, getHeight());
    }

    private static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBackground(new Color(239, 246, 255));
        b.setForeground(COLOR_PRIMARY);
        b.setBorder(new EmptyBorder(2, 10, 2, 10));
        return b;
    }
}
