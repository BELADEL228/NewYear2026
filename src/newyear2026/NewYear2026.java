package newyear2026;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;

public class NewYear2026 extends JFrame {

    public NewYear2026() {
        setTitle("🎆 Happy New Year 2026 - Live Timer");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new AnimationPanel());
        setVisible(true);
    }

    class AnimationPanel extends JPanel {
        // --- LOGIQUE TEMPS RÉEL ---
        private boolean isWaiting = true;
        // Cible : 1er Janvier 2026 à Minuit
        private final LocalDateTime targetDate = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
        private String timeString = "";

        // --- ÉTATS ANIMATION ---
        private String currentTitle = "";
        private String currentQuote = "";
        private int step = 0; 
        private float globalAlpha = 0f;
        private boolean isTransitioning = true;
        private int staticCounter = 0;
        private int monthIndex = -1;

        private Image[] backgrounds;
        private final List<Particle> particles = new ArrayList<>();
        private final Random random = new Random();

        public AnimationPanel() {
            setBackground(Color.BLACK);
            loadBackgrounds();
            for (int i = 0; i < 150; i++) particles.add(new Particle());

            // Timer 60 FPS
            Timer timer = new Timer(16, this::update);
            timer.start();
        }

        private void update(ActionEvent e) {
            LocalDateTime now = LocalDateTime.now();

            if (isWaiting) {
                // Vérifier si on a atteint 2026
                if (now.isAfter(targetDate) || now.isEqual(targetDate)) {
                    isWaiting = false;
                    currentTitle = "THE 2025 SEASON";
                    playMusic("/newyear2026/sounds/music.wav");
                } else {
                    // Calcul du temps restant pour le minuteur
                    Duration d = Duration.between(now, targetDate);
                    timeString = String.format("%02dh %02dm %02ds", 
                                 d.toHours(), d.toMinutesPart(), d.toSecondsPart());
                }
            } else {
                // Logique d'animation classique après le minuteur
                updateAnimationLogic();
            }

            for (Particle p : particles) p.update();
            repaint();
        }

        private void updateAnimationLogic() {
            if (isTransitioning) {
                globalAlpha += 0.015f;
                if (globalAlpha >= 1f) {
                    globalAlpha = 1f;
                    isTransitioning = false;
                }
            } else {
                staticCounter++;
                if (staticCounter > 150) { // Environ 2.5 secondes de lecture
                    globalAlpha -= 0.015f;
                    if (globalAlpha <= 0f) {
                        globalAlpha = 0f;
                        isTransitioning = true;
                        staticCounter = 0;
                        nextStep();
                    }
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isWaiting) {
                drawMiniteur(g2);
            } else {
                drawMainAnimation(g2);
            }
        }

        private void drawMiniteur(Graphics2D g2) {
            // Dessin du fond et particules
            for (Particle p : particles) p.draw(g2);

            // Boîtier du Miniteur Miniature (En haut à droite)
            String label = "RÉVEILLON DANS : " + timeString;
            g2.setFont(new Font("Monospaced", Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(label) + 30;
            int h = 40;
            int x = getWidth() - w - 20;
            int y = 20;

            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRoundRect(x, y, w, h, 15, 15);
            g2.setColor(Color.CYAN);
            g2.drawRoundRect(x, y, w, h, 15, 15);
            g2.setColor(Color.WHITE);
            g2.drawString(label, x + 15, y + 25);

            // Message central
            g2.setFont(new Font("Arial", Font.ITALIC, 30));
            String msg = "Préparation du passage à 2026...";
            g2.drawString(msg, (getWidth() - g2.getFontMetrics().stringWidth(msg)) / 2, getHeight() / 2);
        }

        private void drawMainAnimation(Graphics2D g2) {
            // Dessin Background
            if (monthIndex >= 0 && monthIndex < 12 && backgrounds[monthIndex] != null) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(globalAlpha, 0.7f)));
                g2.drawImage(backgrounds[monthIndex], 0, 0, getWidth(), getHeight(), null);
            }
            
            g2.setComposite(AlphaComposite.SrcOver);
            for (Particle p : particles) p.draw(g2);

            // Dessin Textes
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Serif", Font.BOLD, 60));
            g2.drawString(currentTitle, (getWidth() - g2.getFontMetrics().stringWidth(currentTitle)) / 2, getHeight() / 2);

            if (!currentQuote.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.ITALIC, 22));
                g2.setColor(new Color(200, 255, 255));
                g2.drawString(currentQuote, (getWidth() - g2.getFontMetrics().stringWidth(currentQuote)) / 2, getHeight() / 2 + 80);
            }
        }

        // --- MÉTHODES UTILES ---
        private void nextStep() {
            step++;
            if (step == 1) currentTitle = "COMES TO AN END";
            else if (step == 2) currentTitle = "🎉 HAPPY NEW YEAR 2026 🎉";
            else {
                monthIndex++;
                if (monthIndex < 12) {
                    currentTitle = months[monthIndex].toUpperCase() + " 2026";
                    currentQuote = quotes[monthIndex];
                } else {
                    currentTitle = "UNE BELLE ANNÉE À VOUS !";
                    currentQuote = "Fin de la présentation.";
                    step = 100;
                }
            }
        }

        private void loadBackgrounds() {
            backgrounds = new Image[12];
            for (int i = 0; i < 12; i++) {
                java.net.URL url = getClass().getResource("/newyear2026/images/bg" + (i + 1) + ".jpeg");
                if (url != null) backgrounds[i] = new ImageIcon(url).getImage();
            }
        }

        private void playMusic(String path) {
            try {
                java.net.URL url = getClass().getResource(path);
                if (url != null) {
                    AudioInputStream ai = AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(url.openStream()));
                    Clip clip = AudioSystem.getClip();
                    clip.open(ai);
                    clip.start();
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        private final String[] months = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        private final String[] quotes = {"Le début est un plaisir.", "Aimer c'est regarder ensemble.", "La nature renaît.", "Ne te découvre pas d'un fil.", "Fais ce qu'il te plaît.", "Le temps ralentit.", "La liberté commence.", "Se ressourcer.", "Le changement est constant.", "L'automne est fleuri.", "La gratitude apporte la paix.", "Soyez heureux."};

        class Particle {
            float x, y, speed, size;
            Color color;
            Particle() { reset(); }
            void reset() {
                x = random.nextInt(1000);
                y = 600 + random.nextInt(100);
                speed = random.nextFloat() * 2 + 1;
                size = random.nextInt(4) + 2;
                color = new Color(255, 255, 150, 150);
            }
            void update() {
                y -= speed;
                if (y < -10) reset();
            }
            void draw(Graphics2D g2) {
                g2.setColor(color);
                g2.fillOval((int)x, (int)y, (int)size, (int)size);
            }
        }
    }
}
