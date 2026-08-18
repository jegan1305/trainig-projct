package GUI;

import Classes.AppTheme;
import Classes.TournamentAnalytics;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Analytics Dashboard - the "extended" version of the Tournament Management
 * and Schedule Management features.
 *
 * Where TournamentList / TournamentManagement and ScheduleMatches /
 * ScheduleEvent only let an admin add, edit, delete, and browse raw rows,
 * this screen aggregates that same tournament and schedule data into a
 * single at-a-glance view: tournament status breakdown, matches scheduled
 * per tournament, matches per department, and wins per team from recorded
 * results. It re-uses the same shared Background/Bar components and
 * AppTheme palette as every other screen so it fits the rest of the app.
 */
public class AnalyticsDashboard extends javax.swing.JFrame {

    private final TournamentAnalytics analytics = new TournamentAnalytics();

    public AnalyticsDashboard() {
        AppTheme.apply();
        analytics.load();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setSize(1150, 760);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(102, 102, 102));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // ---------------------------------------------------------------- top bar
    private JPanel buildTopBar() {
        Bar bar = new Bar();
        bar.setPreferredSize(new Dimension(100, 90));
        bar.setOpaque(false);
        bar.setLayout(new BorderLayout());

        Background backBtn = new Background();
        backBtn.setOpaque(false);
        backBtn.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 0));
        backBtn.setPreferredSize(new Dimension(190, 44));
        JLabel backLabel = new JLabel("\u2190  Back To Dashboard");
        backLabel.setFont(AppTheme.FONT_BODY.deriveFont(Font.BOLD, 14f));
        backLabel.setForeground(Color.WHITE);
        backBtn.add(backLabel);
        backBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                new AdminDashboard().setVisible(true);
                dispose();
            }
        });

        JLabel title = new JLabel("Tournament & Schedule Analytics", SwingConstants.CENTER);
        title.setFont(AppTheme.FONT_TITLE.deriveFont(24f));
        title.setForeground(Color.WHITE);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        left.setOpaque(false);
        left.add(backBtn);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
        center.setOpaque(false);
        center.add(title);

        bar.add(left, BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);
        return bar;
    }

    // ------------------------------------------------------------------ body
    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(18, 4, 4, 4));

        body.add(buildStatCards());
        body.add(Box.createVerticalStrut(18));
        body.add(buildCharts());

        return body;
    }

    private JPanel buildStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 6, 14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        row.add(new StatCard("Tournaments", String.valueOf(analytics.totalTournaments), AppTheme.ACCENT));
        row.add(new StatCard("Upcoming", String.valueOf(analytics.upcomingTournaments), AppTheme.ACCENT_WARM));
        row.add(new StatCard("Ongoing", String.valueOf(analytics.ongoingTournaments), AppTheme.SUCCESS));
        row.add(new StatCard("Completed", String.valueOf(analytics.completedTournaments), AppTheme.TEXT_MUTED));
        row.add(new StatCard("Scheduled Matches", String.valueOf(analytics.totalScheduledMatches), AppTheme.ACCENT));
        row.add(new StatCard("Recorded Results", String.valueOf(analytics.totalRecordedResults), AppTheme.SUCCESS));
        return row;
    }

    private JPanel buildCharts() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 14, 0));
        grid.setOpaque(false);

        grid.add(new BarChartPanel(
                "Matches by Tournament",
                TournamentAnalytics.topN(analytics.matchesByTournament, 6),
                AppTheme.ACCENT));

        grid.add(new BarChartPanel(
                "Wins by Team",
                TournamentAnalytics.topN(analytics.winsByTeam, 6),
                AppTheme.SUCCESS));

        grid.add(new BarChartPanel(
                "Tournaments by Sport",
                TournamentAnalytics.topN(analytics.tournamentsBySport, 6),
                AppTheme.ACCENT_WARM));

        return grid;
    }

    // ============================================================ StatCard
    private static class StatCard extends JPanel {
        StatCard(String label, String value, Color accent) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font(AppTheme.FONT_TITLE.getFamily(), Font.BOLD, 30));
            valueLabel.setForeground(Color.WHITE);

            JLabel textLabel = new JLabel(label);
            textLabel.setFont(AppTheme.FONT_BODY);
            textLabel.setForeground(accent);

            JPanel textWrap = new JPanel();
            textWrap.setOpaque(false);
            textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));
            valueLabel.setAlignmentX(LEFT_ALIGNMENT);
            textLabel.setAlignmentX(LEFT_ALIGNMENT);
            textWrap.add(valueLabel);
            textWrap.add(Box.createVerticalStrut(2));
            textWrap.add(textLabel);

            add(textWrap, BorderLayout.CENTER);
            this.accent = accent;
        }

        private final Color accent;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, AppTheme.GRADIENT_START, getWidth(), getHeight(), AppTheme.GRADIENT_END);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ========================================================= BarChartPanel
    /** Simple, dependency-free horizontal bar chart drawn with Graphics2D. */
    private static class BarChartPanel extends JPanel {
        private final String title;
        private final List<Map.Entry<String, Integer>> data;
        private final Color barColor;

        BarChartPanel(String title, List<Map.Entry<String, Integer>> data, Color barColor) {
            this.title = title;
            this.data = data;
            this.barColor = barColor;
            setOpaque(false);
            setPreferredSize(new Dimension(320, 300));
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // card background
            GradientPaint gp = new GradientPaint(0, 0, AppTheme.CARD_BG, getWidth(), getHeight(), AppTheme.CARD_BG_LIGHT);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

            Insets in = getInsets();
            int x = in.left;
            int y = in.top;
            int w = getWidth() - in.left - in.right;

            g2.setColor(Color.WHITE);
            g2.setFont(new Font(AppTheme.FONT_HEADING.getFamily(), Font.BOLD, 15));
            g2.drawString(title, x, y + 16);
            y += 34;

            if (data == null || data.isEmpty()) {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(AppTheme.FONT_BODY);
                g2.drawString("No data yet", x, y + 20);
                g2.dispose();
                return;
            }

            int max = 1;
            for (Map.Entry<String, Integer> e : data) {
                max = Math.max(max, e.getValue());
            }

            int rowHeight = 34;
            int labelWidth = 110;
            int barAreaWidth = w - labelWidth - 40;

            g2.setFont(AppTheme.FONT_BODY);
            for (Map.Entry<String, Integer> e : data) {
                String label = e.getKey();
                if (label.length() > 14) {
                    label = label.substring(0, 13) + "\u2026";
                }
                int barWidth = (int) (barAreaWidth * (e.getValue() / (double) max));
                barWidth = Math.max(barWidth, 4);

                g2.setColor(AppTheme.TEXT_MUTED);
                g2.drawString(label, x, y + 20);

                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(x + labelWidth, y + 6, barAreaWidth, 16, 8, 8);

                g2.setColor(barColor);
                g2.fillRoundRect(x + labelWidth, y + 6, barWidth, 16, 8, 8);

                g2.setColor(Color.WHITE);
                g2.drawString(String.valueOf(e.getValue()), x + labelWidth + barAreaWidth + 8, y + 19);

                y += rowHeight;
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AnalyticsDashboard().setVisible(true));
    }
}
