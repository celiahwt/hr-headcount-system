/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.hr.app;

import com.hr.app.ui.LoginFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author celia_hwt
 */

public class HrApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
