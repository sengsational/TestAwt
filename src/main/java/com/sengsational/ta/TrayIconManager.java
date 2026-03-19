/*
 * Created on Mar 2, 2019
 *
 */
package com.sengsational.ta;

import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.UIManager;


public class TrayIconManager implements Runnable {
    
    private static boolean runFlag = false;
    private static TrayIconManager singleton;
    private static TrayIcon trayIcon;
    private static ActionListener listener;
    private static Thread runningThread;
    private static Thread runThread;


    public static TrayIconManager getInstance() {
        if (singleton == null) {
            singleton = new TrayIconManager();
        }
        return singleton;
    }
    
    private TrayIconManager() {
        runningThread = new Thread(this, "Thread-TrayIconManager");
        runningThread.start();
        try {Thread.sleep(100);} catch (Throwable t){};
    }
    
    public synchronized boolean isRunning(){
        return runFlag;
    }
    
    public synchronized void setRunning(boolean running){
        TrayIconManager.runFlag = running;
    }

    public static void shutDown() {
        runThread.interrupt();
        try {Thread.sleep(100);} catch (Throwable t){}
    }
    
    @Override
    public void run() {
        if (isRunning()) {
            System.out.println(new Date() + " ERROR: TrayIconManager should only have one run thread.");
            return;
        } else {
            System.out.println(new Date() + " TrayIconManager run() is starting.");
            setRunning(true);
            addIcon();
        }
        TrayIconManager.runThread = Thread.currentThread();

        while (isRunning()) {
            try {
                Thread.sleep(Integer.MAX_VALUE); // Blocks until interrupted
            } catch (InterruptedException e) {
                System.out.println(new Date() + " TrayIconManager run() has been interrupted.");
                setRunning(false);
                if (removeIcon()) {
                    TrayIcon[] iconList = SystemTray.getSystemTray().getTrayIcons();
                    int trayCount = iconList.length;
                    System.out.println(new Date() + " Tray icon listener and tray icon have been removed.  There are " + trayCount + " icons reported in the system tray.");
                    for(int i = 0; i < trayCount; i++) {
                        if (iconList[i] == null) continue;
                        System.out.println(new Date() + " Tray icon remaining " + iconList[i].getActionCommand());
                    }
                } else {
                    TrayIcon[] iconList = SystemTray.getSystemTray().getTrayIcons();
                    int trayCount = iconList.length;
                    System.out.println(new Date() + " Tray icon was not removed. There are " + trayCount + " icons reported in the system tray.");
                }
            }
        } 
        System.out.println(new Date() + " TrayIconManager run() is ending.");
        setRunning(false);
    }
        
    private boolean removeIcon() {
        try {
            trayIcon.removeActionListener(listener);
            SystemTray.getSystemTray().remove(trayIcon);
            return true;
        } catch (Throwable t) {
            System.out.println(new Date() + " System Tray cw_helper remove icon Error: " + t.getMessage());
            System.out.flush();
        }
        return false;
    }

    private boolean addIcon() {
        URL iconUrl = TrayIconManager.class.getClassLoader().getResource("cw_logo16.gif");
        Image imageFromIcon = null;
        if (iconUrl != null){
            ImageIcon imageIcon = new ImageIcon();
            imageIcon = new ImageIcon(iconUrl);
            imageFromIcon = ((ImageIcon)imageIcon).getImage();
        } else {
            System.out.println("Not able to find custom icon.");
            Icon icon = UIManager.getIcon("OptionPane.informationIcon");
            int w = icon.getIconWidth();
            int h = icon.getIconHeight();
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gd = ge.getDefaultScreenDevice();
            GraphicsConfiguration gc = gd.getDefaultConfiguration();
            BufferedImage image = gc.createCompatibleImage(w, h);
            Graphics2D g = image.createGraphics();
            icon.paintIcon(null, g, 0, 0);
            g.dispose();
            imageFromIcon = image;
        }

        final String[][] menuAndActions = {{"Open Configuration Page", "configure"}, {"Shutdown", "checkedshutdown"}}; 
        
        ArrayList<MenuItem> menuItems = new ArrayList<MenuItem>();
        for(int i = 0; i < menuAndActions.length; i++) {
            final MenuItem item = new MenuItem(menuAndActions[i][0]);
            menuItems.add(item);
        }
        
        listener = new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                if (arg0.getActionCommand() == null) return; //double click

                String actionCommand = arg0.getActionCommand();

                System.out.println(new Date() + " cw_helper Tray Icon Action Command:" + actionCommand);
                System.out.flush();

                String webPage = "";
                for(int i = 0; i < menuAndActions.length; i++) {
                    if (actionCommand.equals(menuAndActions[i][0])) {
                        webPage = menuAndActions[i][1];
                        break;
                    }
                }

                if (arg0.getActionCommand().startsWith("Shutdown")) {
                	System.out.println("Action [" + arg0.getActionCommand() + "]");
                }
            }
        };

        PopupMenu popup = new PopupMenu();
        for (MenuItem menuItem : menuItems) {
            menuItem.addActionListener(listener);
            popup.add(menuItem);
        }

        trayIcon = new TrayIcon(imageFromIcon, "CW_Helper\nrunning", popup);
        trayIcon.setActionCommand("CW_Helper running " + " " + trayIcon);        
        
        trayIcon.addActionListener(listener);
        try {
            SystemTray.getSystemTray().add(trayIcon);
            return true;
        } catch (Throwable t) {
            System.out.println(new Date() + " System Tray cw_helper Icon Error: " + t.getMessage());
        }
        return false;
    }

}
