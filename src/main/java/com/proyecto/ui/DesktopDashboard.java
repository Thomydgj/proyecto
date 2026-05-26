package com.proyecto.ui;

import com.proyecto.model.SensorData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

public class DesktopDashboard {

    private final SensorData sensorData;
    private final String modeText;
    private final int webPort;

    private JLabel axValue;
    private JLabel ayValue;
    private JLabel azValue;
    private JLabel potValue;
    private JLabel buttonText;
    private JPanel buttonIndicator;
    private JScrollPane scrollPane;

    public DesktopDashboard(SensorData sensorData, String modeText, int webPort) {
        this.sensorData = sensorData;
        this.modeText = modeText;
        this.webPort = webPort;
    }

    public void show() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dashboard Arduino - Java Swing");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(980, 640);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout(12, 12));

            frame.add(buildTopPanel(), BorderLayout.NORTH);
            frame.add(buildCenterPanel(), BorderLayout.CENTER);
            frame.add(buildBottomPanel(), BorderLayout.SOUTH);

            frame.setVisible(true);
            startTimer();
        });
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        axValue = createDataLabel();
        ayValue = createDataLabel();
        azValue = createDataLabel();
        potValue = createDataLabel();

        panel.add(createCard("Acelerometro X", axValue));
        panel.add(createCard("Acelerometro Y", ayValue));
        panel.add(createCard("Acelerometro Z", azValue));
        panel.add(createCard("Potenciometro", potValue));

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        center.add(buildButtonCard(), BorderLayout.NORTH);
        center.add(buildScrollCard(), BorderLayout.CENTER);

        return center;
    }

    private JPanel buildButtonCard() {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel title = new JLabel("Estado del pulsador:");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        buttonIndicator = new JPanel();
        buttonIndicator.setPreferredSize(new Dimension(40, 40));
        buttonIndicator.setBackground(new Color(210, 70, 70));

        buttonText = new JLabel("NO PRESIONADO");
        buttonText.setFont(new Font("SansSerif", Font.BOLD, 15));

        card.add(title);
        card.add(buttonIndicator);
        card.add(buttonText);

        return card;
    }

    private JPanel buildScrollCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("Scroll horizontal controlado por el potenciometro");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setAlignmentX(JLabel.LEFT_ALIGNMENT);

        JPanel widePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        widePanel.setPreferredSize(new Dimension(2400, 120));
        widePanel.setBackground(new Color(250, 244, 236));

        for (int i = 1; i <= 24; i++) {
            JLabel box = new JLabel("Bloque " + i, SwingConstants.CENTER);
            box.setPreferredSize(new Dimension(86, 70));
            box.setOpaque(true);
            box.setBackground(new Color(255 - (i * 4), 210, 120 + (i * 3)));
            box.setBorder(BorderFactory.createLineBorder(new Color(180, 140, 90)));
            widePanel.add(box);
        }

        scrollPane = new JScrollPane(
                widePanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS
        );
        scrollPane.setPreferredSize(new Dimension(920, 180));

        card.add(title);
        card.add(scrollPane);

        return card;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JLabel mode = new JLabel("Modo: " + modeText);
        mode.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel web = new JLabel("Cliente web local: http://localhost:" + webPort);
        web.setFont(new Font("SansSerif", Font.PLAIN, 13));

        panel.add(mode);
        panel.add(web);
        return panel;
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createDataLabel() {
        JLabel label = new JLabel("0.00", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        return label;
    }

    private void startTimer() {
        Timer timer = new Timer(100, event -> refreshValues());
        timer.start();
    }

    private void refreshValues() {
        SensorData.Snapshot s = sensorData.snapshot();

        axValue.setText(formatDouble(s.ax));
        ayValue.setText(formatDouble(s.ay));
        azValue.setText(formatDouble(s.az));
        potValue.setText(String.valueOf(s.potentiometer));

        if (s.buttonPressed) {
            buttonIndicator.setBackground(new Color(80, 190, 90));
            buttonText.setText("PRESIONADO");
        } else {
            buttonIndicator.setBackground(new Color(210, 70, 70));
            buttonText.setText("NO PRESIONADO");
        }

        JScrollBar bar = scrollPane.getHorizontalScrollBar();
        int max = bar.getMaximum() - bar.getVisibleAmount();
        int target = (int) Math.round((s.potentiometer / 1023.0) * Math.max(max, 0));
        bar.setValue(target);
    }

    private String formatDouble(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
