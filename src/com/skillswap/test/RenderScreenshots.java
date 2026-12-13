package com.skillswap.test;

import com.skillswap.model.User;
import com.skillswap.ui.Dashboard;
import com.skillswap.ui.LoginForm;
import com.skillswap.ui.UserRegistrationForm;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class RenderScreenshots {

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "false");

        String outputDir = "out/screenshots";
        new File(outputDir).mkdirs();

        // 1. Capture LoginForm
        SwingUtilities.invokeAndWait(() -> {
            try {
                LoginForm loginForm = new LoginForm();
                loginForm.setVisible(false);
                loginForm.setSize(960, 590);
                loginForm.validate();
                loginForm.doLayout();

                BufferedImage img = new BufferedImage(960, 590, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = img.createGraphics();
                loginForm.getContentPane().paint(g2);
                g2.dispose();

                File out = new File(outputDir, "preview_login.png");
                ImageIO.write(img, "png", out);
                System.out.println("Saved " + out.getAbsolutePath());
                loginForm.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // 2. Capture RegistrationForm
        SwingUtilities.invokeAndWait(() -> {
            try {
                UserRegistrationForm regForm = new UserRegistrationForm();
                regForm.setVisible(false);
                regForm.setSize(900, 720);
                regForm.validate();
                regForm.doLayout();

                BufferedImage img = new BufferedImage(900, 720, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = img.createGraphics();
                regForm.getContentPane().paint(g2);
                g2.dispose();

                File out = new File(outputDir, "preview_registration.png");
                ImageIO.write(img, "png", out);
                System.out.println("Saved " + out.getAbsolutePath());
                regForm.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // 3. Capture Dashboard (Matches Tab)
        SwingUtilities.invokeAndWait(() -> {
            try {
                User sampleUser = new User(102, "Marcus Vance", "marcus@example.com", "Python & Django", "UI/UX & Figma", "pass123", "Weekends", "Online / Virtual");
                Dashboard dashboard = new Dashboard(sampleUser);
                dashboard.setVisible(false);
                dashboard.setSize(1100, 740);
                dashboard.validate();
                dashboard.doLayout();

                BufferedImage img = new BufferedImage(1100, 740, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = img.createGraphics();
                dashboard.getContentPane().paint(g2);
                g2.dispose();

                File out = new File(outputDir, "preview_dashboard_matches.png");
                ImageIO.write(img, "png", out);
                System.out.println("Saved " + out.getAbsolutePath());

                // 4. Capture Dashboard (Explore Tab)
                JTabbedPane tabs = findTabbedPane(dashboard.getContentPane());
                if (tabs != null) {
                    tabs.setSelectedIndex(1);
                    dashboard.validate();
                    dashboard.doLayout();

                    BufferedImage imgExplore = new BufferedImage(1100, 740, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g2e = imgExplore.createGraphics();
                    dashboard.getContentPane().paint(g2e);
                    g2e.dispose();

                    File outExplore = new File(outputDir, "preview_dashboard_explore.png");
                    ImageIO.write(imgExplore, "png", outExplore);
                    System.out.println("Saved " + outExplore.getAbsolutePath());

                    // 5. Capture Dashboard (Profile Tab)
                    tabs.setSelectedIndex(2);
                    dashboard.validate();
                    dashboard.doLayout();

                    BufferedImage imgProfile = new BufferedImage(1100, 740, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g2p = imgProfile.createGraphics();
                    dashboard.getContentPane().paint(g2p);
                    g2p.dispose();

                    File outProfile = new File(outputDir, "preview_dashboard_profile.png");
                    ImageIO.write(imgProfile, "png", outProfile);
                    System.out.println("Saved " + outProfile.getAbsolutePath());
                }

                dashboard.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        System.exit(0);
    }

    private static JTabbedPane findTabbedPane(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JTabbedPane) {
                return (JTabbedPane) c;
            } else if (c instanceof Container) {
                JTabbedPane found = findTabbedPane((Container) c);
                if (found != null) return found;
            }
        }
        return null;
    }
}
